package com.content.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.domain.dto.PageDTO;
import com.content.domain.po.Restaurant;
import com.content.domain.vo.RestaurantDetailVO;
import com.content.domain.vo.RestaurantHotVO;
import com.content.domain.vo.RestaurantListVO;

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

    List<RestaurantHotVO> restaurantHotListQuery();

    List<Restaurant> getRestaurantList(String keyword, String cityName);
}
