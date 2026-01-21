package com.travel.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.domain.dto.PageDTO;
import com.pojo.domain.Hotel;
import com.pojo.vo.HotelListVO;
import com.travel.mapper.HotelMapper;
import com.travel.service.HotelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
* @author 86151
* @description 针对表【hotel(酒店信息表)】的数据库操作Service实现
* @createDate 2026-01-21 12:11:21
*/
@Service
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService{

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
                if (hotel.getCityCode() != null && !Objects.equals(queryHotel.getCityCode(), hotel.getCityCode())) {
                    updateHotel.setCityCode(hotel.getCityCode());
                    needUpdate = true;
                }
                if (hotel.getAdName() != null && !Objects.equals(queryHotel.getAdName(), hotel.getAdName())) {
                    updateHotel.setAdName(hotel.getAdName());
                    needUpdate = true;
                }
                if (hotel.getAdCode() != null && !Objects.equals(queryHotel.getAdCode(), hotel.getAdCode())) {
                    updateHotel.setAdCode(hotel.getAdCode());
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
    public PageDTO<HotelListVO> hotelListQuery(String cityCode, Integer pageNum, String startHousingTime, String endHousingTime, Integer peopleNum, String name, Integer minPrice, Integer maxPrice, Integer characteristic, String typeCode, Integer brand, Integer sortType) {

        return null;
    }
}




