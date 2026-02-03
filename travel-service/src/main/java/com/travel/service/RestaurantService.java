package com.travel.service;

import com.common.domain.dto.PageDTO;
import com.pojo.vo.RestaurantDetailVO;
import com.pojo.vo.RestaurantListVO;
import com.pojo.domain.Restaurant;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author 86151
* @description 针对表【restaurant(饭店表)】的数据库操作Service
* @createDate 2026-02-02 17:40:20
*/
public interface RestaurantService extends IService<Restaurant> {

    void saveOrUpdateByRestaurantId(List<Restaurant> list);

    PageDTO<RestaurantListVO> restaurantListQuery(String name, String adCode, Integer pageNum, String currentLocation, Integer type);

    RestaurantDetailVO restaurantDetailQuery(String restaurantId);
}
