package com.content.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ApiConstants;
import com.common.domain.dto.PageDTO;
import com.common.utils.StringUtils;
import com.content.domain.vo.RestaurantHotVO;
import com.content.mapper.RestaurantMapper;
import com.content.domain.po.CityCode;
import com.content.domain.vo.RestaurantDetailVO;
import com.content.domain.vo.RestaurantListVO;
import com.content.domain.vo.RestaurantVO;
import com.content.domain.po.Restaurant;
import com.content.service.CityCodeService;
import com.content.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 86151
* @description 针对表【restaurant(饭店表)】的数据库操作Service实现
* @createDate 2026-02-02 17:40:20
*/
@Service
@Slf4j
@RequiredArgsConstructor
public class RestaurantServiceImpl extends ServiceImpl<RestaurantMapper, Restaurant> implements RestaurantService{

    private final CityCodeService cityCodeService;

    @Override
    public void saveOrUpdateByRestaurantId(List<Restaurant> restaurantList) {
        if (CollectionUtil.isEmpty(restaurantList)) {
            return;
        }

        // 1. 内存去重：保留重复 ID 中的第一个对象
        List<Restaurant> distinctList = new ArrayList<>(restaurantList.stream()
                .collect(Collectors.toMap(
                        Restaurant::getRestaurantId,
                        r -> r,
                        (existing, replacement) -> existing
                ))
                .values());

        // 2. 数据库原子 Upsert
        if (CollectionUtil.isNotEmpty(distinctList)) {
            baseMapper.insertOrUpdateBatch(distinctList);
        }
    }

    @Override
    public PageDTO<RestaurantListVO> restaurantListQuery(String name, String adCode, Integer pageNum, String currentLocation, Integer type) {
        CityCode cityCode = cityCodeService.lambdaQuery()
                .eq(CityCode::getAdCode, adCode).one();
        if (cityCode == null) {
            return PageDTO.empty(new Page<>());
        }

        String cityAdName = cityCode.getName();
        int pageSize = 5;
        int fromIndex = (pageNum - 1) * pageSize;

        // 解析当前位置经纬度
        Double userLng = null;
        Double userLat = null;
        if (StringUtils.isNotBlank(currentLocation) && currentLocation.contains(",")) {
            String[] split = currentLocation.split(",");
            try {
                userLat = Double.parseDouble(split[0]);
                userLng = Double.parseDouble(split[1]);
            } catch (NumberFormatException e) {
                // ignore
            }
        }

        // 定义直辖市列表
        List<String> cityNameList = List.of(
                ApiConstants.SHIJIAZHUANG,
                ApiConstants.TANGSHAN,
                ApiConstants.QINHUANGDAO,
                ApiConstants.HANDAN,
                ApiConstants.XINGTAI,
                ApiConstants.BAODING,
                ApiConstants.ZHANGJIAKOU,
                ApiConstants.CHENGDE,
                ApiConstants.CANGZHOU,
                ApiConstants.LANGFANG,
                ApiConstants.HENGSHUI
        );

        List<String> typeList = new ArrayList<>();
        List<String> diFangList = Arrays.stream(ApiConstants.API_FOOD_TYPE_DiFang.split("\\|")).toList();
        List<String> xiCanList = Arrays.stream(ApiConstants.API_FOOD_TYPE_XiCai.split("\\|")).toList();
        List<String> kuaiCanList = Arrays.stream(ApiConstants.API_FOOD_TYPE_KuaCai.split("\\|")).toList();
        if (type != null) {
            if (type == 1) {
                typeList = new ArrayList<>(diFangList);
            } else if (type == 4) {
                typeList = new ArrayList<>(xiCanList);
            } else if (type == 5) {
                typeList = new ArrayList<>(kuaiCanList);
            }
        }

        List<RestaurantVO> restaurantVOList;
        int total = 0;
        if (cityNameList.contains(cityAdName)) {
            total = baseMapper.getRestaurantCountWithCityName(name, cityAdName, type, typeList);
            restaurantVOList = baseMapper.getRestaurantListWithCityName(name, cityAdName, fromIndex, pageSize, userLat, userLng, type, typeList);
        } else {
            total = baseMapper.getRestaurantCountWithAdName(name, cityAdName, type, typeList);
            restaurantVOList = baseMapper.getRestaurantListWithAdName(name, cityAdName, fromIndex, pageSize, userLat, userLng, type, typeList);
        }

        if (CollectionUtil.isEmpty(restaurantVOList)) {
            return PageDTO.empty(new Page<>());
        }

        List<RestaurantListVO> restaurantListVOList = new ArrayList<>();
        for (RestaurantVO restaurantVO : restaurantVOList) {
            RestaurantListVO restaurantListVO = new RestaurantListVO();
            restaurantListVO.setRestaurantId(restaurantVO.getRestaurantId());
            restaurantListVO.setName(restaurantVO.getName());
            restaurantListVO.setCityName(restaurantVO.getCityName());
            restaurantListVO.setAdName(restaurantVO.getAdName());
            restaurantListVO.setAddress(restaurantVO.getAddress());
            restaurantListVO.setOpenTimeToday(restaurantVO.getOpenTimeToday());
            restaurantListVO.setOpenTimeWeek(restaurantVO.getOpenTimeWeek());
            restaurantListVO.setTel(restaurantVO.getTel());
            restaurantListVO.setRating(restaurantVO.getRating());
            restaurantListVO.setCost(restaurantVO.getCost());
            String imageUrl = restaurantVO.getImageUrl();
            if (StringUtils.isNotBlank(imageUrl)) {
                restaurantListVO.setImageUrl(imageUrl.split(",")[0]);
            }
            restaurantListVO.setTag(restaurantVO.getTag());
            restaurantListVO.setDistance(restaurantVO.getDistance());
            restaurantListVOList.add(restaurantListVO);
        }

        return PageDTO.of(new Page<>(pageNum, pageSize, total), restaurantListVOList);
    }

    @Override
    public RestaurantDetailVO restaurantDetailQuery(String restaurantId) {
        return null;
    }

    @Override
    public List<RestaurantHotVO> restaurantHotListQuery() {
        List<Restaurant> list = this.lambdaQuery()
                .orderByDesc(Restaurant::getRating)
                .last("limit 8")
                .list();
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }

        List<RestaurantHotVO> restaurantVOList = new ArrayList<>();
        for (Restaurant restaurant : list) {
            RestaurantHotVO restaurantHotVO = new RestaurantHotVO();
            restaurantHotVO.setRestaurantId(restaurant.getRestaurantId());
            restaurantHotVO.setRestaurantName(restaurant.getName());
            String imageUrl = restaurant.getImageUrl();
            if (StringUtils.isNotBlank(imageUrl)) {
                restaurantHotVO.setImageUrl(imageUrl.split(",")[0]);
            }
            restaurantHotVO.setCost(restaurant.getCost());
            restaurantVOList.add(restaurantHotVO);
        }
        return restaurantVOList;
    }
}




