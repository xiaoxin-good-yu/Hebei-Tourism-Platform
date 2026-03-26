package com.admin.service.impl;

import com.admin.domain.dto.HotelChangeDTO;
import com.admin.domain.dto.HotelDTO;
import com.admin.domain.po.CityCode;
import com.admin.domain.po.Hotel;
import com.admin.domain.vo.HotelDetailVO;
import com.admin.domain.vo.HotelPageVO;
import com.admin.domain.vo.TopVO;
import com.admin.mapper.HotelMapper;
import com.admin.service.CityCodeService;
import com.admin.service.HotelService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ApiConstants;
import com.common.constants.RedisConstants;
import com.common.utils.CollUtils;
import com.common.utils.RandomUtils;
import com.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService {

    private final StringRedisTemplate redisTemplate;

    private final CityCodeService cityCodeService;

    @Override
    public List<TopVO> queryHotHotelTop() {
        Set<ZSetOperations.TypedTuple<String>> typedTuples = redisTemplate.opsForZSet()
                .reverseRangeWithScores(RedisConstants.ENJOY_COUNT_HOTEL_KEY, 0, 9);
        if (CollUtils.isEmpty(typedTuples)) {
            return null;
        }
        Set<String> hotelIdSet = typedTuples.stream()
                .map(ZSetOperations.TypedTuple::getValue).collect(Collectors.toSet());

        List<Hotel> list = this.lambdaQuery()
                .in(Hotel::getHotelId, hotelIdSet)
                .select(Hotel::getHotelId, Hotel::getName)
                .list();
        Map<String, String> hotelNameMap = list.stream()
                .collect(Collectors.toMap(Hotel::getHotelId, Hotel::getName));

        return typedTuples.stream()
                .map(tuple -> {
                    TopVO topVO = new TopVO();
                    topVO.setName(hotelNameMap.get(tuple.getValue()));
                    topVO.setValue(Objects.requireNonNull(tuple.getScore()).longValue());
                    return topVO;
                })
                .collect(Collectors.toList());
    }

    @Override
    public HotelPageVO queryHotelList(HotelDTO dto) {
        QueryWrapper<Hotel> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(dto.getName())) {
            queryWrapper.lambda()
                    .like(Hotel::getName, dto.getName());
        }
        if (dto.getBrand() != null) {
            queryWrapper.lambda()
                    .eq(Hotel::getBrand, dto.getBrand());
        }
        if (StringUtils.isNotBlank(dto.getAdCode())) {
            CityCode cityCode = cityCodeService.lambdaQuery()
                    .eq(CityCode::getAdCode, dto.getAdCode())
                    .one();
            String name = cityCode.getName();

            if (name.equals(ApiConstants.SHIJIAZHUANG) || name.equals(ApiConstants.TANGSHAN)
                    || name.equals(ApiConstants.QINHUANGDAO) || name.equals(ApiConstants.HANDAN)
                    || name.equals(ApiConstants.XINGTAI) || name.equals(ApiConstants.BAODING)
                    || name.equals(ApiConstants.ZHANGJIAKOU) || name.equals(ApiConstants.CHENGDE)
                    || name.equals(ApiConstants.CANGZHOU) || name.equals(ApiConstants.LANGFANG)
                    || name.equals(ApiConstants.HENGSHUI)) {
                queryWrapper.lambda()
                        .eq(Hotel::getCityName, name);
            } else {
                String cityName = null;
                if (dto.getAdCode().equals("130104")) {
                    cityName = "石家庄市";
                }
                if (dto.getAdCode().equals("130703")) {
                    cityName = "张家口市";
                }
                queryWrapper.lambda()
                        .eq(cityName != null, Hotel::getCityName, cityName)
                        .eq(Hotel::getAdName, name);
            }

        }
        Page<Hotel> hotelPage = this.page(new Page<>(dto.getPageNo(), dto.getPageSize()), queryWrapper);

        HotelPageVO pageVO = new HotelPageVO();
        pageVO.setTotal(hotelPage.getTotal());

        List<HotelPageVO.HotelVO> voList = new ArrayList<>();
        if (CollUtils.isNotEmpty(hotelPage.getRecords())) {
            for (Hotel hotel : hotelPage.getRecords()) {
                HotelPageVO.HotelVO vo = new HotelPageVO.HotelVO();
                vo.setId(hotel.getId());
                vo.setName(hotel.getName());
                vo.setCityName(hotel.getCityName());
                vo.setAdName(hotel.getAdName());
                vo.setMinPrice(hotel.getMinPrice());
                vo.setBrand(hotel.getBrand());
                voList.add(vo);
            }
        }
        pageVO.setList(voList);
        return pageVO;
    }

    @Override
    public HotelDetailVO queryHotelDetail(Integer id) {
        Hotel hotel = this.getById(id);
        if (hotel == null) {
            return null;
        }
        HotelDetailVO vo = new HotelDetailVO();
        vo.setId(hotel.getId());
        vo.setName(hotel.getName());
        vo.setLocation(hotel.getLocation());
        vo.setCityName(hotel.getCityName());
        vo.setAdName(hotel.getAdName());
        vo.setAddress(hotel.getAddress());
        vo.setBrand(hotel.getBrand());
        vo.setCharacteristic(hotel.getCharacteristic());
        vo.setOpentimeWeek(hotel.getOpentimeWeek());
        vo.setImageUrl(hotel.getImageUrl());
        vo.setDescription(hotel.getDescription());
        vo.setMinPrice(hotel.getMinPrice());
        return vo;
    }

    @Override
    public void updateHotel(HotelChangeDTO dto) {
        Hotel hotel = new Hotel();
        hotel.setId(dto.getId());
        hotel.setName(dto.getName());
        hotel.setLocation(dto.getLocation());
        hotel.setCityName(dto.getCityName());
        hotel.setAdName(dto.getAdName());
        hotel.setAddress(dto.getAddress());
        hotel.setBrand(dto.getBrand());
        hotel.setCharacteristic(dto.getCharacteristic());
        hotel.setOpentimeWeek(dto.getOpentimeWeek());
        hotel.setImageUrl(dto.getImageUrl());
        hotel.setDescription(dto.getDescription());
        hotel.setMinPrice(dto.getMinPrice());
        hotel.setUpdateTime(LocalDateTime.now());
        
        // 类似View的地理位置处理
        if (StringUtils.isNotBlank(dto.getLocation())) {
            String[] split = dto.getLocation().split(",");
            if (split.length == 2) {
                String pointSql = String.format("ST_PointFromText('POINT(%s %s)')", split[0], split[1]);
                this.lambdaUpdate()
                        .eq(Hotel::getId, hotel.getId())
                        .set(Hotel::getName, hotel.getName())
                        .set(Hotel::getLocation, hotel.getLocation())
                        .set(Hotel::getCityName, hotel.getCityName())
                        .set(Hotel::getAdName, hotel.getAdName())
                        .set(Hotel::getAddress, hotel.getAddress())
                        .set(Hotel::getBrand, hotel.getBrand())
                        .set(Hotel::getCharacteristic, hotel.getCharacteristic())
                        .set(Hotel::getOpentimeToday, hotel.getOpentimeToday())
                        .set(Hotel::getOpentimeWeek, hotel.getOpentimeWeek())
                        .set(Hotel::getTypecode, hotel.getTypecode())
                        .set(Hotel::getRating, hotel.getRating())
                        .set(Hotel::getCost, hotel.getCost())
                        .set(Hotel::getImageUrl, hotel.getImageUrl())
                        .set(Hotel::getDescription, hotel.getDescription())
                        .set(Hotel::getMinPrice, hotel.getMinPrice())
                        .set(Hotel::getUpdateTime, hotel.getUpdateTime())
                        .setSql("location_point = " + pointSql)
                        .update();
                return;
            }
        }
        
        this.updateById(hotel);
    }

    @Override
    public void addHotel(HotelChangeDTO dto) {
        Hotel hotel = new Hotel();
        hotel.setHotelId(UUID.randomUUID().toString());
        hotel.setName(dto.getName());
        hotel.setLocation(dto.getLocation());
        hotel.setCityName(dto.getCityName());
        hotel.setAdName(dto.getAdName());
        hotel.setAddress(dto.getAddress());
        hotel.setBrand(dto.getBrand());
        hotel.setCharacteristic(dto.getCharacteristic());
        hotel.setOpentimeWeek(dto.getOpentimeWeek());
        hotel.setImageUrl(dto.getImageUrl());
        hotel.setTypecode(RandomUtils.randomNumbers(7));
        hotel.setDescription(dto.getDescription());
        hotel.setMinPrice(dto.getMinPrice());
        hotel.setCreateTime(LocalDateTime.now());
        hotel.setUpdateTime(LocalDateTime.now());

        String pointStr = "POINT(116.404 39.915)";
        if (StringUtils.isNotBlank(dto.getLocation())) {
            String[] split = dto.getLocation().split(",");
            if (split.length == 2) {
                pointStr = String.format("POINT(%s %s)", split[0], split[1]);
            }
        }

        this.getBaseMapper().insertWithPoint(hotel, pointStr);
    }

    @Override
    public void deleteHotel(Integer id) {
        this.removeById(id);
    }
}




