package com.content.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ApiConstants;
import com.common.constants.RedisConstants;
import com.common.domain.dto.PageDTO;
import com.common.exceptions.BadRequestException;
import com.common.utils.CollUtils;
import com.common.utils.StringUtils;
import com.common.utils.UserContext;
import com.content.domain.dto.HotelCollectDTO;
import com.content.domain.dto.HotelLikeDTO;
import com.content.domain.po.*;
import com.content.domain.vo.*;
import com.content.mapper.HotelMapper;
import com.content.service.CityCodeService;
import com.content.service.HotelRoomInventoryService;
import com.content.service.HotelRoomTypeService;
import com.content.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Service实现
* @createDate 2026-01-26 11:44:00
*/
@Service
@RequiredArgsConstructor
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService{

    private static final DefaultRedisScript<Long> TOGGLE_INTERACTION_SCRIPT;

    static {
        TOGGLE_INTERACTION_SCRIPT = new DefaultRedisScript<>();
        TOGGLE_INTERACTION_SCRIPT.setLocation(new ClassPathResource("scripts/toggle_interaction.lua"));
        TOGGLE_INTERACTION_SCRIPT.setResultType(Long.class);
    }

    private final CityCodeService cityCodeService;
    private final HotelRoomTypeService hotelRoomTypeService;
    private final HotelRoomInventoryService hotelRoomInventoryService;
    private final StringRedisTemplate redisTemplate;

    @Transactional
    @Override
    public void saveOrUpdateByHotelId(List<Hotel> hotelList) {
        if (CollectionUtil.isEmpty(hotelList)) {
            return;
        }

        // 1. 去重：确保输入的hotelList中没有重复的hotelId
        Map<String, Hotel> uniqueHotelMap = hotelList.stream()
                .collect(Collectors.toMap(Hotel::getHotelId, hotel -> hotel, (oldVal, newVal) -> newVal));

        List<Hotel> distinctHotelList = new ArrayList<>(uniqueHotelMap.values());

        // 2. 查询数据库中已存在的所有数据
        List<String> hotelIds = distinctHotelList.stream().map(Hotel::getHotelId).collect(Collectors.toList());
        List<Hotel> queryHotelList = this.lambdaQuery().in(Hotel::getHotelId, hotelIds).list();
        if (CollectionUtil.isEmpty(queryHotelList)) {
            this.saveBatch(distinctHotelList);
            return;
        }
        Map<String, Hotel> dbHotelMap = queryHotelList.stream()
                .collect(Collectors.toMap(Hotel::getHotelId, hotel -> hotel));

        List<Hotel> insertHotelList = new ArrayList<>();
        List<Hotel> updateHotelList = new ArrayList<>();

        // 3. 分类：新增或更新
        for (Hotel hotel : distinctHotelList) {
            Hotel queryHotel = dbHotelMap.get(hotel.getHotelId());
            if (queryHotel == null) {
                // 只有当传入的关键数据不为空时才新增
                if (hotel.getName() != null && !hotel.getName().trim().isEmpty()) {
                    hotel.setCreateTime(LocalDateTime.now());
                    hotel.setUpdateTime(LocalDateTime.now());
                    insertHotelList.add(hotel);
                }
            } else {
                boolean needUpdate = false;
                Hotel updateHotel = new Hotel();
                updateHotel.setId(queryHotel.getId());

                // 逐个字段比对，只更新有变化且不为空的字段
                if (hotel.getName() != null && !Objects.equals(queryHotel.getName(), hotel.getName())) {
                    updateHotel.setName(hotel.getName());
                    needUpdate = true;
                }
                if (hotel.getLocation() != null && !Objects.equals(queryHotel.getLocation(), hotel.getLocation())) {
                    updateHotel.setLocation(hotel.getLocation());
                    needUpdate = true;
                }
                if (hotel.getCityName() != null && !Objects.equals(queryHotel.getCityName(), hotel.getCityName())) {
                    updateHotel.setCityName(hotel.getCityName());
                    needUpdate = true;
                }
                if (hotel.getAdName() != null && !Objects.equals(queryHotel.getAdName(), hotel.getAdName())) {
                    updateHotel.setAdName(hotel.getAdName());
                    needUpdate = true;
                }
                if (hotel.getAddress() != null && !Objects.equals(queryHotel.getAddress(), hotel.getAddress())) {
                    updateHotel.setAddress(hotel.getAddress());
                    needUpdate = true;
                }
                if (hotel.getTypecode() != null && !Objects.equals(queryHotel.getTypecode(), hotel.getTypecode())) {
                    updateHotel.setTypecode(hotel.getTypecode());
                    needUpdate = true;
                }
                if (hotel.getRating() != null && !Objects.equals(queryHotel.getRating(), hotel.getRating())) {
                    updateHotel.setRating(hotel.getRating());
                    needUpdate = true;
                }
                if (hotel.getOpentimeToday() != null && !Objects.equals(queryHotel.getOpentimeToday(), hotel.getOpentimeToday())) {
                    updateHotel.setOpentimeToday(hotel.getOpentimeToday());
                    needUpdate = true;
                }
                if (hotel.getOpentimeWeek() != null && !Objects.equals(queryHotel.getOpentimeWeek(), hotel.getOpentimeWeek())) {
                    updateHotel.setOpentimeWeek(hotel.getOpentimeWeek());
                    needUpdate = true;
                }
                if (hotel.getCost() != null && !Objects.equals(queryHotel.getCost(), hotel.getCost())) {
                    updateHotel.setCost(hotel.getCost());
                    needUpdate = true;
                }
                if (hotel.getImageUrl() != null && !Objects.equals(queryHotel.getImageUrl(), hotel.getImageUrl())) {
                    updateHotel.setImageUrl(hotel.getImageUrl());
                    needUpdate = true;
                }

                if (needUpdate) {
                    updateHotel.setUpdateTime(LocalDateTime.now());
                    updateHotelList.add(updateHotel);
                }
            }
        }

        // 4. 执行批量操作
        if (CollectionUtil.isNotEmpty(insertHotelList)) {
            this.saveBatch(insertHotelList);
        }
        if (CollectionUtil.isNotEmpty(updateHotelList)) {
            this.updateBatchById(updateHotelList);
        }
    }

    @Override
    public PageDTO<HotelListVO> hotelListQuery(String adCode, Integer pageNum, String currentLocation, LocalDate startHousingTime, LocalDate endHousingTime, Integer peopleNum,
                                               String name, Integer minPrice, Integer maxPrice, List<String> typeCodeList, List<Integer> brandList, Integer sortType) {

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

        List<HotelVO> hotelVOList;
        int total;
        if (!cityNameList.contains(cityAdName)) {
            total = this.baseMapper.getHotelListCountWithAdName(cityAdName, startHousingTime, endHousingTime, name, minPrice, maxPrice, peopleNum, typeCodeList, brandList);
            hotelVOList = this.baseMapper.getHotelListWithAdName(cityAdName, startHousingTime, endHousingTime, name, minPrice, maxPrice, peopleNum, typeCodeList, brandList, fromIndex, pageSize, userLng, userLat, sortType);
        } else {
            total = this.baseMapper.getHotelListCountWithCityName(cityAdName, startHousingTime, endHousingTime, name, minPrice, maxPrice, peopleNum, typeCodeList, brandList);
            hotelVOList = this.baseMapper.getHotelListWithCityName(cityAdName, startHousingTime, endHousingTime, name, minPrice, maxPrice, peopleNum, typeCodeList, brandList, fromIndex, pageSize, userLng, userLat, sortType);
        }

        if (CollectionUtil.isEmpty(hotelVOList)) {
            return PageDTO.empty(new Page<>());
        }

        List<HotelListVO> hotelListVOList = new ArrayList<>();
        for (HotelVO hotelVO : hotelVOList) {
            HotelListVO hotelListVO = new HotelListVO();
            hotelListVO.setHotelId(hotelVO.getHotelId());
            hotelListVO.setHotelName(hotelVO.getHotelName());
            hotelListVO.setLocation(hotelVO.getLocation());
            hotelListVO.setCityName(hotelVO.getCityName());
            hotelListVO.setAdName(hotelVO.getAdName());
            hotelListVO.setAddress(hotelVO.getAddress());
            hotelListVO.setRating(hotelVO.getRating());
            hotelListVO.setMinPrice(hotelVO.getMinPrice());
            hotelListVO.setImageUrl(hotelVO.getImageUrl());
            hotelListVO.setCharacteristic(hotelVO.getCharacteristic());
            hotelListVOList.add(hotelListVO);
        }

        return PageDTO.of(new Page<>(pageNum, pageSize, total), hotelListVOList);
    }

    @Override
    public HotelDetailVO hotelDetailQuery(String hotelId) {

        Hotel hotel = this.lambdaQuery().eq(Hotel::getHotelId, hotelId).one();
        if (hotel == null) {
            throw new BadRequestException("当前酒店暂无房型信息");
        }

        HotelDetailVO hotelDetailVO = new HotelDetailVO();
        hotelDetailVO.setId(Long.valueOf(hotel.getId()));
        hotelDetailVO.setHotelName(hotel.getName());
        hotelDetailVO.setLocation(hotel.getLocation());
        hotelDetailVO.setAddress(hotel.getAddress());
        hotelDetailVO.setRating(hotel.getRating());
        hotelDetailVO.setCharacteristic(hotel.getCharacteristic());
        hotelDetailVO.setImageUrl(hotel.getImageUrl());
        hotelDetailVO.setDescription(hotel.getDescription());

        Integer id = hotel.getId();
        List<HotelRoomType> hotelRoomTypeList = hotelRoomTypeService.lambdaQuery()
                .eq(HotelRoomType::getHotelId, id)
                .list();

        List<Long> roomTypeIdList = hotelRoomTypeList.stream().map(HotelRoomType::getId).toList();

        List<HotelRoomInventory> hotelRoomInventoryList = hotelRoomInventoryService.lambdaQuery()
                .in(HotelRoomInventory::getRoomTypeId, roomTypeIdList)
                .list();

        Map<Long, List<HotelRoomInventory>> hotelRoomInventoryMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(hotelRoomInventoryList)) {
            hotelRoomInventoryMap = hotelRoomInventoryList.stream()
                    .collect(Collectors.groupingBy(HotelRoomInventory::getRoomTypeId));
        }

        if (CollectionUtil.isNotEmpty(hotelRoomTypeList)) {
            List<HotelDetailVO.Room> roomList = new ArrayList<>();

            for (HotelRoomType hotelRoomType : hotelRoomTypeList) {
                HotelDetailVO.Room room = new HotelDetailVO.Room();
                room.setRoomName(hotelRoomType.getName());
                room.setArea(hotelRoomType.getArea());
                room.setBedType(hotelRoomType.getBedType());
                room.setIsWindow(hotelRoomType.getIsWindow() == 1 ? "是" : "否");
                room.setMaxPeople(hotelRoomType.getMaxPeople());
                room.setImageUrl(hotelRoomType.getImageUrl());
                if (CollectionUtil.isNotEmpty(hotelRoomInventoryMap) && hotelRoomInventoryMap.containsKey(hotelRoomType.getId())) {
                    /*room.setPrice(hotelRoomInventoryMap.get(hotelRoomType.getId()).getPrice());
                    room.setStock(hotelRoomInventoryMap.get(hotelRoomType.getId()).getStock());*/
                }
                roomList.add(room);
            }
            hotelDetailVO.setRoomList(roomList);
        }
        return hotelDetailVO;
    }

    @Override
    public Map<String, Long> getRoomTypeMapping(String hotelId) {
        if (StringUtils.isBlank(hotelId)) {
            throw new BadRequestException("酒店不存在");
        }

        Hotel hotel = this.lambdaQuery()
                .eq(Hotel::getHotelId, hotelId)
                .one();
        if (hotel == null) {
            throw new BadRequestException("酒店不存在");
        }

        List<HotelRoomType> list = hotelRoomTypeService.lambdaQuery()
                .eq(HotelRoomType::getHotelId, hotel.getId())
                .list();

        if (CollectionUtil.isEmpty(list)) {
            throw new BadRequestException("酒店暂无房型信息");
        }

        return list.stream()
                .collect(Collectors.toMap(HotelRoomType::getName, HotelRoomType::getId));
    }

    @Override
    public Void collectHotel(HotelCollectDTO dto) {
        if (StringUtils.isBlank(dto.getHotelId()) || dto.getIsCollect() == null) {
            throw new BadRequestException("收藏内容不能为空");
        }

        String key = RedisConstants.COLLECTION_HOTEL_KEY + UserContext.getUser();
        String countKey = RedisConstants.COLLECTION_COUNT_HOTEL_KEY;
        String itemId = dto.getHotelId();
        String operation = dto.getIsCollect() ? "1" : "0";

        redisTemplate.execute(TOGGLE_INTERACTION_SCRIPT, Arrays.asList(key, countKey), itemId, operation);
        return null;
    }

    @Override
    public Set<String> checkCollection(List<String> hotelIdList) {
        if (CollectionUtil.isEmpty(hotelIdList)) {
            return null;
        }

        String key = RedisConstants.COLLECTION_HOTEL_KEY + UserContext.getUser();
        Set<String> memberSet = redisTemplate.opsForSet().members(key);
        if (CollectionUtil.isEmpty(memberSet)) {
            return null;
        }

        Set<String> resultSet = new HashSet<>();
        for (String viewId : memberSet) {
            if (hotelIdList.contains(viewId)) {
                resultSet.add(viewId);
            }
        }
        return resultSet;
    }

    @Override
    public List<HotelHotVO> hotelHotListQuery() {
        List<HotelHotVO> hotelHotVOList = new ArrayList<>();

        Set<String> hotelSet = redisTemplate.opsForZSet()
                .reverseRange(RedisConstants.ENJOY_COUNT_HOTEL_KEY, 0, 7);

        if (CollUtils.isEmpty(hotelSet)) {
            Page<Hotel> page = this.lambdaQuery()
                    .page(new Page<>(1, 8));

            List<Hotel> hotelList = page.getRecords();
            if (CollUtils.isNotEmpty(hotelList)) {
                for (Hotel hotel : hotelList) {
                    HotelHotVO hotelHotVO = new HotelHotVO();
                    hotelHotVO.setHotelId(hotel.getHotelId());
                    hotelHotVO.setHotelName(hotel.getName());
                    String imageUrl = hotel.getImageUrl();
                    if (StringUtils.isNotBlank(imageUrl)) {
                        hotelHotVO.setImageUrl(imageUrl.split(",")[0]);
                    }
                    hotelHotVO.setCost(hotel.getCost());
                    hotelHotVOList.add(hotelHotVO);
                }
            }
            return hotelHotVOList;
        }

        if (CollUtils.isNotEmpty(hotelSet) && hotelSet.size() < 8) {
            List<Hotel> list = this.lambdaQuery().in(Hotel::getHotelId, hotelSet)
                    .list();
            if (CollUtils.isNotEmpty(list)) {
                for (Hotel hotel : list) {
                    HotelHotVO hotelHotVO = new HotelHotVO();
                    hotelHotVO.setHotelId(hotel.getHotelId());
                    hotelHotVO.setHotelName(hotel.getName());
                    String imageUrl = hotel.getImageUrl();
                    if (StringUtils.isNotBlank(imageUrl)) {
                        hotelHotVO.setImageUrl(imageUrl.split(",")[0]);
                    }
                    hotelHotVO.setCost(hotel.getCost());
                    hotelHotVOList.add(hotelHotVO);
                }
            }

            int pageSize = 8 - hotelSet.size();
            Page<Hotel> page = this.lambdaQuery()
                    .notIn(Hotel::getHotelId, hotelSet)
                    .page(new Page<>(1, pageSize));

            List<Hotel> hotelList = page.getRecords();
            if (CollUtils.isNotEmpty(hotelList)) {
                for (Hotel hotel : hotelList) {
                    HotelHotVO hotelHotVO = new HotelHotVO();
                    hotelHotVO.setHotelId(hotel.getHotelId());
                    hotelHotVO.setHotelName(hotel.getName());
                    String imageUrl = hotel.getImageUrl();
                    if (StringUtils.isNotBlank(imageUrl)) {
                        hotelHotVO.setImageUrl(imageUrl.split(",")[0]);
                    }
                    hotelHotVO.setCost(hotel.getCost());
                    hotelHotVOList.add(hotelHotVO);
                }
            }
            return hotelHotVOList;
        }

        List<Hotel> list = this.lambdaQuery().in(Hotel::getHotelId, hotelSet)
                .list();
        if (CollUtils.isNotEmpty(list)) {
            for (Hotel hotel : list) {
                HotelHotVO hotelHotVO = new HotelHotVO();
                hotelHotVO.setHotelId(hotel.getHotelId());
                hotelHotVO.setHotelName(hotel.getName());
                String imageUrl = hotel.getImageUrl();
                if (StringUtils.isNotBlank(imageUrl)) {
                    hotelHotVO.setImageUrl(imageUrl.split(",")[0]);
                }
                hotelHotVO.setCost(hotel.getCost());
                hotelHotVOList.add(hotelHotVO);
            }
        }
        return hotelHotVOList;
    }

    @Override
    public Void likeHotel(HotelLikeDTO dto) {
        if (StringUtils.isBlank(dto.getHotelId()) || dto.getIsLike() == null) {
            throw new BadRequestException("点赞内容不能为空");
        }

        String key = RedisConstants.ENJOY_HOTEL_KEY + UserContext.getUser();
        String countKey = RedisConstants.ENJOY_COUNT_HOTEL_KEY;
        String itemId = dto.getHotelId();
        String operation = dto.getIsLike() ? "1" : "0";

        redisTemplate.execute(TOGGLE_INTERACTION_SCRIPT, Arrays.asList(key, countKey), itemId, operation);
        return null;
    }

    @Override
    public Boolean checkLike(String hotelId) {
        String key = RedisConstants.ENJOY_HOTEL_KEY + UserContext.getUser();
        return redisTemplate.opsForSet().isMember(key, hotelId);
    }

    @Override
    public Map<String, String> getImageByHotelIdSet(Set<String> targetIdSet) {
        if (CollUtils.isEmpty(targetIdSet)) {
            return null;
        }

        List<Hotel> list = this.lambdaQuery().in(Hotel::getHotelId, targetIdSet)
                .list();
        if (CollUtils.isEmpty(list)) {
            return null;
        }

        Map<String, String> resultMap = new HashMap<>();
        for (Hotel hotel : list) {
            String imageUrl = hotel.getImageUrl();
            if (StringUtils.isNotBlank(imageUrl)) {
                resultMap.put(hotel.getHotelId(), imageUrl.split(",")[0]);
            }
        }
        return resultMap;
    }

    @Override
    public PageDTO<HotelListVO> queryCollectedHotels(Integer pageNum) {
        Integer userId = UserContext.getUser();
        String key = RedisConstants.COLLECTION_HOTEL_KEY + userId;
        Set<String> hotelIdSet = redisTemplate.opsForSet().members(key);

        if (CollectionUtil.isEmpty(hotelIdSet)) {
            return PageDTO.empty(new Page<>(pageNum, 10));
        }

        int total = hotelIdSet.size();
        int pageSize = 10;
        int fromIndex = (pageNum - 1) * pageSize;

        if (fromIndex >= total) {
            return PageDTO.empty(new Page<>(pageNum, pageSize));
        }

        List<String> hotelIdList = new ArrayList<>(hotelIdSet);
        Collections.sort(hotelIdList);

        int toIndex = Math.min(fromIndex + pageSize, total);
        List<String> subList = hotelIdList.subList(fromIndex, toIndex);

        List<Hotel> hotelList = this.lambdaQuery().in(Hotel::getHotelId, subList).list();
        Map<String, Hotel> hotelMap = hotelList.stream().collect(Collectors.toMap(Hotel::getHotelId, v -> v));

        List<HotelListVO> voList = new ArrayList<>();
        for (String id : subList) {
            Hotel hotel = hotelMap.get(id);
            if (hotel != null) {
                HotelListVO vo = new HotelListVO();
                vo.setHotelId(hotel.getHotelId());
                vo.setHotelName(hotel.getName());
                vo.setLocation(hotel.getLocation());
                vo.setCityName(hotel.getCityName());
                vo.setAdName(hotel.getAdName());
                vo.setAddress(hotel.getAddress());
                vo.setRating(hotel.getRating());
                vo.setMinPrice(hotel.getCost());
                vo.setImageUrl(hotel.getImageUrl() != null ? hotel.getImageUrl().split(",")[0] : null);
                vo.setCharacteristic(hotel.getCharacteristic());
                voList.add(vo);
            }
        }

        PageDTO<HotelListVO> pageDTO = new PageDTO<>();
        pageDTO.setTotal((long) total);
        pageDTO.setPages((long) ((total + pageSize - 1) / pageSize));
        pageDTO.setList(voList);

        return pageDTO;
    }
}




