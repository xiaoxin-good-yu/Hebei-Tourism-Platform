package com.admin.service.impl;

import com.admin.domain.dto.RestaurantChangeDTO;
import com.admin.domain.dto.RestaurantDTO;
import com.admin.domain.po.CityCode;
import com.admin.domain.po.Restaurant;
import com.admin.domain.vo.RestaurantDetailVO;
import com.admin.domain.vo.RestaurantPageVO;
import com.admin.mapper.RestaurantMapper;
import com.admin.service.CityCodeService;
import com.admin.service.RestaurantService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.ApiConstants;
import com.common.utils.CollUtils;
import com.common.utils.RandomUtils;
import com.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
* @author 86151
* @description 针对表【restaurant(饭店表)】的数据库操作Service实现
* @createDate 2026-03-26 17:58:21
*/
@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl extends ServiceImpl<RestaurantMapper, Restaurant> implements RestaurantService{

    private final CityCodeService cityCodeService;

    @Override
    public RestaurantPageVO queryRestaurantList(RestaurantDTO dto) {
        QueryWrapper<Restaurant> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(dto.getName())) {
            queryWrapper.lambda()
                    .like(Restaurant::getName, dto.getName());
        }
        if (dto.getCategory() != null) {
            queryWrapper.lambda()
                    .eq(Restaurant::getCategory, dto.getCategory());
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
                        .eq(Restaurant::getCityName, name);
            } else {
                String cityName = null;
                if (dto.getAdCode().equals("130104")) {
                    cityName = "石家庄市";
                }
                if (dto.getAdCode().equals("130703")) {
                    cityName = "张家口市";
                }
                queryWrapper.lambda()
                        .eq(cityName != null, Restaurant::getCityName, cityName)
                        .eq(Restaurant::getAdName, name);
            }
        }

        Page<Restaurant> page = this.page(new Page<>(dto.getPageNo(), dto.getPageSize()), queryWrapper);

        RestaurantPageVO pageVO = new RestaurantPageVO();
        pageVO.setTotal(page.getTotal());
        List<Restaurant> records = page.getRecords();
        if (CollUtils.isNotEmpty(records)) {
            List<RestaurantPageVO.RestaurantVO> list = records.stream().map(restaurant -> {
                RestaurantPageVO.RestaurantVO vo = new RestaurantPageVO.RestaurantVO();
                vo.setId(restaurant.getId());
                vo.setName(restaurant.getName());
                vo.setCityName(restaurant.getCityName());
                vo.setAdName(restaurant.getAdName());
                vo.setCost(restaurant.getCost());
                vo.setCategory(restaurant.getCategory());
                return vo;
            }).toList();
            pageVO.setList(list);
        }
        return pageVO;
    }

    @Override
    public RestaurantDetailVO queryRestaurantDetail(Integer id) {
        Restaurant restaurant = this.getById(id);
        if (restaurant != null) {
            RestaurantDetailVO detailVO = new RestaurantDetailVO();
            detailVO.setName(restaurant.getName());
            detailVO.setLocation(restaurant.getLocation());
            detailVO.setCityName(restaurant.getCityName());
            detailVO.setAdName(restaurant.getAdName());
            detailVO.setAddress(restaurant.getAddress());
            detailVO.setOpenTimeWeek(restaurant.getOpenTimeWeek());
            detailVO.setTel(restaurant.getTel());
            detailVO.setCost(restaurant.getCost());
            detailVO.setImageUrl(restaurant.getImageUrl());
            detailVO.setCategory(restaurant.getCategory());
            detailVO.setTag(restaurant.getTag());
            return detailVO;
        }
        return null;
    }

    @Override
    public void updateRestaurant(RestaurantChangeDTO dto) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(dto.getId());
        restaurant.setName(dto.getName());
        restaurant.setLocation(dto.getLocation());
        restaurant.setCityName(dto.getCityName());
        restaurant.setAdName(dto.getAdName());
        restaurant.setAddress(dto.getAddress());
        restaurant.setOpenTimeWeek(dto.getOpenTimeWeek());
        restaurant.setTel(dto.getTel());
        restaurant.setCost(dto.getCost());
        restaurant.setImageUrl(dto.getImageUrl());
        restaurant.setCategory(dto.getCategory());
        restaurant.setTag(dto.getTag());

        if (StringUtils.isNotBlank(dto.getLocation())) {
            String[] split = dto.getLocation().split(",");
            if (split.length == 2) {
                String pointSql = String.format("ST_PointFromText('POINT(%s %s)')", split[0], split[1]);
                this.lambdaUpdate()
                        .eq(Restaurant::getId, dto.getId())
                        .set(Restaurant::getName, restaurant.getName())
                        .set(Restaurant::getLocation, dto.getLocation())
                        .set(Restaurant::getCityName, restaurant.getCityName())
                        .set(Restaurant::getAdName, restaurant.getAdName())
                        .set(Restaurant::getAddress, restaurant.getAddress())
                        .set(Restaurant::getOpenTimeWeek, restaurant.getOpenTimeWeek())
                        .set(Restaurant::getTel, restaurant.getTel())
                        .set(Restaurant::getCost, restaurant.getCost())
                        .set(Restaurant::getImageUrl, restaurant.getImageUrl())
                        .set(Restaurant::getCategory, restaurant.getCategory())
                        .set(Restaurant::getTag, restaurant.getTag())
                        .set(Restaurant::getUpdateTime, LocalDateTime.now())
                        .setSql("location_point = " + pointSql)
                        .update();
                return;
            }
        }
        this.updateById(restaurant);

    }

    @Override
    public void addRestaurant(RestaurantChangeDTO dto) {
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(UUID.randomUUID().toString());
        restaurant.setName(dto.getName());
        restaurant.setLocation(dto.getLocation());
        restaurant.setCityName(dto.getCityName());
        restaurant.setAdName(dto.getAdName());
        restaurant.setAddress(dto.getAddress());
        restaurant.setOpenTimeWeek(dto.getOpenTimeWeek());
        restaurant.setTel(dto.getTel());
        restaurant.setCost(dto.getCost());
        restaurant.setImageUrl(dto.getImageUrl());
        restaurant.setTypeCode(RandomUtils.randomNumbers(7));
        restaurant.setCategory(dto.getCategory());
        restaurant.setTag(dto.getTag());
        restaurant.setCreateTime(LocalDateTime.now());
        restaurant.setUpdateTime(LocalDateTime.now());

        String pointStr = "POINT(116.404 39.915)";
        if (StringUtils.isNotBlank(dto.getLocation())) {
            String[] split = dto.getLocation().split(",");
            if (split.length == 2) {
                pointStr = String.format("POINT(%s %s)", split[0], split[1]);
            }
        }
        this.baseMapper.insertWithPoint(restaurant, pointStr);
    }

    @Override
    public void deleteRestaurant(Integer id) {
        this.removeById(id);
    }
}




