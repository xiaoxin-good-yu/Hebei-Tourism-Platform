package com.travel.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.domain.dto.PageDTO;
import com.common.exceptions.BadRequestException;
import com.pojo.domain.CityCode;
import com.pojo.domain.Hotel;
import com.pojo.domain.HotelRoomInventory;
import com.pojo.domain.HotelRoomType;
import com.pojo.vo.HotelDetailVO;
import com.pojo.vo.HotelListVO;
import com.travel.mapper.HotelMapper;
import com.travel.service.CityCodeService;
import com.travel.service.HotelRoomInventoryService;
import com.travel.service.HotelRoomTypeService;
import com.travel.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Service实现
* @createDate 2026-01-21 12:11:21
*/
@Service
@RequiredArgsConstructor
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService{

    private final CityCodeService cityCodeService;
    private final HotelRoomTypeService hotelRoomTypeService;
    private final HotelRoomInventoryService hotelRoomInventoryService;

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
    public PageDTO<HotelListVO> hotelListQuery(String adCode, Integer pageNum, String currentLocation, String startHousingTime, String endHousingTime, Integer peopleNum,
                                               String name, Integer minPrice, Integer maxPrice, Integer characteristic, String typeCode, Integer brand, Integer sortType) {

        CityCode cityCode = cityCodeService.lambdaQuery()
                .eq(CityCode::getAdCode, adCode).one();
        if (cityCode == null) {
            return PageDTO.empty(new Page<>());
        }

        String cityAdName = cityCode.getName();
        Page<Hotel> page = new Page<>(pageNum, 5);
        Page<Hotel> hotelPage = this.lambdaQuery()
                .eq(Hotel::getAdName, cityAdName)
                .page(page);

        List<Hotel> hotelList = hotelPage.getRecords();
        List<HotelListVO> hotelListVOList = new ArrayList<>();
        for (Hotel hotel : hotelList) {
            HotelListVO hotelListVO = new HotelListVO();
            hotelListVO.setHotelId(hotel.getHotelId());
            hotelListVO.setName(hotel.getName());
            hotelListVO.setLocation(hotel.getLocation());
            hotelListVO.setAddress(hotel.getAddress());
            hotelListVO.setRating(hotel.getRating());
            hotelListVO.setMinPrice(hotel.getMinPrice());
            hotelListVO.setImageUrl(hotel.getImageUrl());
            hotelListVOList.add(hotelListVO);
        }

        return PageDTO.of(hotelPage,hotelListVOList);
    }

    @Override
    public HotelDetailVO hotelDetailQuery(String hotelId) {

        Hotel hotel = this.lambdaQuery().eq(Hotel::getHotelId, hotelId).one();
        if (hotel == null) {
            throw new BadRequestException("当前酒店暂无房型信息");
        }

        HotelDetailVO hotelDetailVO = new HotelDetailVO();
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

        Map<Long, HotelRoomInventory> hotelRoomInventoryMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(hotelRoomInventoryList)) {
            hotelRoomInventoryMap = hotelRoomInventoryList.stream()
                    .collect(Collectors.toMap(HotelRoomInventory::getRoomTypeId, r -> r));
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
                    room.setPrice(hotelRoomInventoryMap.get(hotelRoomType.getId()).getPrice());
                    room.setStock(hotelRoomInventoryMap.get(hotelRoomType.getId()).getStock());
                }
                roomList.add(room);
            }
            hotelDetailVO.setRoomList(roomList);
        }
        return hotelDetailVO;
    }
}




