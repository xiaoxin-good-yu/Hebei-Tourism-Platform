package com.content.task;

import cn.hutool.core.collection.CollectionUtil;
import com.common.constants.ApiConstants;
import com.common.enums.ViewThemeWithTypeEnum;
import com.common.utils.JsonUtils;
import com.content.domain.po.View;
import com.content.domain.vo.poi.PoiResponse;
import com.content.service.ViewService;
import com.google.common.util.concurrent.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class ViewTask {

    @Value("${travel.map.web-api-key}")
    private String webApiKey;

    private final ViewService viewService;

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .connectionPool(new okhttp3.ConnectionPool(50, 5, TimeUnit.MINUTES))
            .build();

    // 增加线程池核心线程数以提高并发度，同时使用自定义线程工厂设置有意义的名称
    private final ExecutorService executorService = Executors.newFixedThreadPool(
            Math.max(4, Runtime.getRuntime().availableProcessors()),
            r -> {
                Thread t = new Thread(r, "ViewTask-Worker-" + UUID.randomUUID().toString().substring(0, 6));
                t.setDaemon(true);
                return t;
            }
    );

    // 引入全局限流器，高德免费版 QPS 限制为 3，这里设为 2.8 留出一定安全余量
    @SuppressWarnings("UnstableApiUsage")
    private final RateLimiter rateLimiter = RateLimiter.create(2.8);

    private final String spotParkSquare = ViewThemeWithTypeEnum.SCENIC_SPOT_PARK_SQUARE.getDesc();
    private final String zooBotanicalGarden = ViewThemeWithTypeEnum.ZOO_BOTANICAL_GARDEN.getDesc();
    private final String scenicSpot = ViewThemeWithTypeEnum.SCENIC_SPOT.getDesc();
    private final String beach = ViewThemeWithTypeEnum.BEACH.getDesc();
    private final String skiResort = ViewThemeWithTypeEnum.SKI_RESORT.getDesc();
    private final String exhibitionHall = ViewThemeWithTypeEnum.EXHIBITION_HALL.getDesc();

    // 预先初始化 Set，避免在每次 convertToView 时重复创建和 split
    private final Set<String> spotParkSquareSet = Arrays.stream(spotParkSquare.split(",")).collect(Collectors.toSet());
    private final Set<String> zooBotanicalGardenSet = Arrays.stream(zooBotanicalGarden.split(",")).collect(Collectors.toSet());
    private final Set<String> scenicSpotSet = Arrays.stream(scenicSpot.split(",")).collect(Collectors.toSet());
    private final Set<String> beachSet = Arrays.stream(beach.split(",")).collect(Collectors.toSet());
    private final Set<String> skiResortSet = Arrays.stream(skiResort.split(",")).collect(Collectors.toSet());
    private final Set<String> exhibitionHallSet = Arrays.stream(exhibitionHall.split(",")).collect(Collectors.toSet());

    @Scheduled(cron = "0 0 1 1/1 * ?")
    public void viewListUpdate() {
        log.info("开始更新景点列表到数据库");

        List<String> regionList = List.of(
                ApiConstants.API_REGION_SHIJIAZHUANG,
                ApiConstants.API_REGION_TANGSHAN,
                ApiConstants.API_REGION_QINHUANGDAO,
                ApiConstants.API_REGION_HANDAN,
                ApiConstants.API_REGION_XINGTAI,
                ApiConstants.API_REGION_BAODING,
                ApiConstants.API_REGION_ZHANGJIAKOU,
                ApiConstants.API_REGION_CHENGDE,
                ApiConstants.API_REGION_CANGZHOU,
                ApiConstants.API_REGION_LANGFANG,
                ApiConstants.API_REGION_HENGSHUI
        );

        AtomicInteger totalCount = new AtomicInteger(0);
        List<CompletableFuture<Void>> futures = regionList.stream()
                .map(region -> CompletableFuture.runAsync(() -> processRegion(region, totalCount), executorService))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        log.info("所有区域景点列表更新完成, 任务数: {}, 总数据量: {}", futures.size(), totalCount.get());
    }

    private void processRegion(String region, AtomicInteger totalCount) {
        log.info("开始处理区域: {}", region);
        HttpUrl httpUrl = HttpUrl.parse(ApiConstants.API_SEARCH_URL);
        if (httpUrl == null) {
            log.error("URL解析失败");
            return;
        }

        int pageSize = 20;
        List<View> batchList = new ArrayList<>();
        int regionCount = 0;

        for (int i = 1; i <= 500; i++) {
            HttpUrl url = httpUrl.newBuilder()
                    .addQueryParameter("key", webApiKey)
                    .addQueryParameter("types", ApiConstants.API_TYPE)
                    .addQueryParameter("region", region)
                    .addQueryParameter("city_limit", String.valueOf(true))
                    .addQueryParameter("show_fields", "children,business,indoor,navi,photos")
                    .addQueryParameter("page_size", String.valueOf(pageSize))
                    .addQueryParameter("page_num", String.valueOf(i))
                    .build();

            Request newRequest = new Request.Builder()
                    .url(url)
                    .get()
                    .build();

            // 在发起真实 HTTP 请求前，从全局限流器获取令牌（阻塞等待）
            rateLimiter.acquire();

            try (Response response = CLIENT.newCall(newRequest).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.warn("请求API失败: {}, code: {}", url, response.code());
                    if (response.code() == 429 || response.code() == 403) {
                        // 触发限流，额外休眠一段时间
                        try {
                            TimeUnit.SECONDS.sleep(2);
                        } catch (InterruptedException ignored) {
                        }
                    }
                    continue;
                }

                String result = response.body().string();
                PoiResponse poiResponse = JsonUtils.fromJson(result, PoiResponse.class);

                if (poiResponse == null) {
                    continue;
                }

                List<PoiResponse.POI> poiList = poiResponse.getPois();
                if (CollectionUtil.isEmpty(poiList)) {
                    log.info("Region: {}, Page: {}, List is empty, break.", region, i);
                    break;
                }

                regionCount += poiList.size();
                totalCount.addAndGet(poiList.size());

                for (PoiResponse.POI poi : poiList) {
                    View view = convertToView(poi);
                    if (view != null) {
                        batchList.add(view);
                    }
                }

                if (batchList.size() >= 100) {
                    saveBatch(batchList);
                }

            } catch (IOException e) {
                log.error("调用高德API异常, region: {}, page: {}", region, i, e);
            } catch (Exception e) {
                log.error("处理数据异常, region: {}, page: {}", region, i, e);
            }
        }

        if (CollectionUtil.isNotEmpty(batchList)) {
            saveBatch(batchList);
        }
        log.info("区域 {} 处理完成，共获取数据: {} 条", region, regionCount);
    }

    private void saveBatch(List<View> list) {
        try {
            if (CollectionUtil.isNotEmpty(list)) {
                // todo 固定数据不需要更新
                viewService.saveOrUpdateByViewId(list);
                list.clear();
            }
        } catch (Exception e) {
            log.error("批量保存景点数据失败", e);
        }
    }

    private View convertToView(PoiResponse.POI poi) {
        try {
            View view = new View();
            view.setViewId(poi.getId());
            view.setName(poi.getName());
            view.setLocation(poi.getLocation());
            view.setAddress(poi.getAddress());
            view.setCityName(poi.getCityname());
            view.setAdName(poi.getAdname());
            view.setTypeCode(poi.getTypecode());
            view.setType(poi.getType());

            PoiResponse.Business business = poi.getBusiness();
            if (business != null) {
                view.setOpenTimeToday(business.getOpentime_today());
                view.setOpenTimeWeek(business.getOpentime_week());
                view.setRating(business.getRating());
                view.setTel(business.getTel());
                String cost = business.getCost();
                if (cost != null && !cost.trim().isEmpty()) {
                    try {
                        view.setCost(new BigDecimal(cost));
                    } catch (NumberFormatException e) {
                        log.warn("费用数据格式错误，无法转换为BigDecimal: {}", cost);
                        view.setCost(null);
                    }
                }
            }

            PoiResponse.NaviInfo navi = poi.getNavi();
            if (navi != null) {
                view.setNaviPoiid(navi.getNavi_poiid());
            }

            List<PoiResponse.Photo> photos = poi.getPhotos();
            if (CollectionUtil.isNotEmpty(photos)) {
                StringBuilder imageUrlBuilder = new StringBuilder();
                for (int i = 0; i < photos.size(); i++) {
                    if (i > 0) imageUrlBuilder.append(",");
                    imageUrlBuilder.append(photos.get(i).getUrl());
                }
                view.setImageUrl(imageUrlBuilder.toString());
            }

            String typeCode = Arrays.stream(poi.getTypecode()
                    .split("\\|")).toList().get(0);

            if (spotParkSquareSet.contains(typeCode)) {
                view.setCategory(ViewThemeWithTypeEnum.SCENIC_SPOT_PARK_SQUARE.getValue());
            } else if (zooBotanicalGardenSet.contains(typeCode)) {
                view.setCategory(ViewThemeWithTypeEnum.ZOO_BOTANICAL_GARDEN.getValue());
            } else if (scenicSpotSet.contains(typeCode)) {
                view.setCategory(ViewThemeWithTypeEnum.SCENIC_SPOT.getValue());
            } else if (beachSet.contains(typeCode)) {
                view.setCategory(ViewThemeWithTypeEnum.BEACH.getValue());
            } else if (skiResortSet.contains(typeCode)) {
                view.setCategory(ViewThemeWithTypeEnum.SKI_RESORT.getValue());
            } else if (exhibitionHallSet.contains(typeCode)) {
                view.setCategory(ViewThemeWithTypeEnum.EXHIBITION_HALL.getValue());
            }

            view.setDescription(generateDescription(view));
            view.setCreateTime(LocalDateTime.now());
            view.setUpdateTime(LocalDateTime.now());

            // 高效设置 location_point
            String location = view.getLocation();
            if (location != null && !location.isEmpty()) {
                String[] split = location.split(",");
                if (split.length == 2) {
                    view.setLocationPoint("POINT(" + split[0] + " " + split[1] + ")");
                }
            }

            return view;
        } catch (Exception e) {
            log.error("数据转换异常: {}", poi.getId(), e);
            return null;
        }
    }

    private String generateDescription(View view) {
        String name = view.getName() != null ? view.getName() : "该景点";
        String city = view.getCityName() != null ? view.getCityName() : "";
        String adName = view.getAdName() != null ? view.getAdName() : "";
        Integer category = view.getCategory();

        String locationPrefix = (!city.isEmpty() ? city : "") + (!adName.isEmpty() ? adName : "");
        if (!locationPrefix.isEmpty()) {
            locationPrefix = "位于" + locationPrefix + "的";
        }

        if (category == null) {
            return locationPrefix + name + "，是一处值得一游的旅游胜地，欢迎广大游客前来打卡体验，感受独特的风土人情。";
        }

        // 根据不同类别生成不同的基础描述模板，加入随机性避免千篇一律
        int randomTemplate = (int) (Math.random() * 3); // 0, 1, 2
        String desc = "";

        switch (category) {
            case 1: // 公园乐园
                if (randomTemplate == 0) {
                    desc = locationPrefix + name + "，是市民休闲娱乐的好去处，园内绿树成荫，设施完善，非常适合周末家庭亲子游玩。";
                } else if (randomTemplate == 1) {
                    desc = "作为一处受欢迎的公园乐园，" + name + "拥有优美的自然景观和丰富的游乐项目，让您在繁忙的都市生活中找到一片宁静与欢乐。";
                } else {
                    desc = name + "集自然风光与现代游乐设施于一体，在这里您可以尽情放松身心，享受美好的闲暇时光。";
                }
                break;
            case 2: // 动植物园
                if (randomTemplate == 0) {
                    desc = locationPrefix + name + "，园内汇聚了丰富的动植物资源，是探索自然奥秘、进行科普教育的理想场所。";
                } else if (randomTemplate == 1) {
                    desc = "走进" + name + "，仿佛置身于生机勃勃的自然世界。这里不仅有珍稀可爱的动物，还有繁花似锦的植物，是亲近自然的不二之选。";
                } else {
                    desc = name + "致力于动植物的保护与展览，漫步其中，您可以近距离观察各种生物的奇妙姿态，感受大自然的魅力。";
                }
                break;
            case 3: // 风景名胜
                if (randomTemplate == 0) {
                    desc = locationPrefix + name + "，风景秀丽，底蕴深厚，吸引了无数游客前来观光，是当地不可错过的标志性名胜。";
                } else if (randomTemplate == 1) {
                    desc = name + "以其独特的自然风光和人文景观闻名遐迩。漫步于此，您可以饱览壮丽的景色，感受历史的沉淀。";
                } else {
                    desc = "作为著名的风景名胜，" + name + "将大自然的鬼斧神工与人文的精雕细琢完美结合，是一处令人流连忘返的旅游胜地。";
                }
                break;
            case 4: // 海滩
                if (randomTemplate == 0) {
                    desc = locationPrefix + name + "，拥有柔软的沙滩和清澈的海水，是您享受阳光、海浪和沙滩浴的绝佳度假天堂。";
                } else if (randomTemplate == 1) {
                    desc = "在" + name + "，您可以倾听海浪的拍打声，漫步在绵延的海岸线上，尽情享受迷人的海滨风光。";
                } else {
                    desc = name + "水清沙白，风景宜人。无论是海上运动还是沙滩漫步，这里都能为您带来无比惬意的海滨体验。";
                }
                break;
            case 5: // 滑雪场
                if (randomTemplate == 0) {
                    desc = locationPrefix + name + "，雪质优良，雪道丰富，为广大滑雪爱好者提供了一个尽情驰骋的冰雪世界。";
                } else if (randomTemplate == 1) {
                    desc = "冬季来到" + name + "，您将体验到速度与激情的完美碰撞。这里设施专业，服务周到，是冬季冰雪运动的胜地。";
                } else {
                    desc = name + "不仅拥有适合各级别滑雪者的优质雪道，还有美丽的雪景相伴，让您的冰雪之旅充满乐趣与挑战。";
                }
                break;
            case 6: // 展览馆
                if (randomTemplate == 0) {
                    desc = locationPrefix + name + "，馆内藏品丰富，展陈精美，是了解历史文化、拓宽知识视野的重要文化阵地。";
                } else if (randomTemplate == 1) {
                    desc = "走进" + name + "，犹如穿越时空的走廊。这里通过多样的展览形式，为您生动呈现了深厚的文化底蕴与艺术魅力。";
                } else {
                    desc = name + "致力于文化艺术的传承与展示，在这里您可以静心欣赏各种珍贵展品，感受文化的熏陶与洗礼。";
                }
                break;
            default:
                desc = locationPrefix + name + "，是一处独具特色的景点，环境优美，设施齐全，欢迎广大游客前来参观游览。";
        }

        return desc;
    }
}
