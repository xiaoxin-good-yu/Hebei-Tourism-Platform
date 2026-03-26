package com.admin.service;

import com.admin.domain.dto.RestaurantChangeDTO;
import com.admin.domain.dto.RestaurantDTO;
import com.admin.domain.po.Restaurant;
import com.admin.domain.vo.RestaurantDetailVO;
import com.admin.domain.vo.RestaurantPageVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 86151
* @description 针对表【restaurant(饭店表)】的数据库操作Service
* @createDate 2026-03-26 17:58:21
*/
public interface RestaurantService extends IService<Restaurant> {

    RestaurantPageVO queryRestaurantList(RestaurantDTO dto);

    RestaurantDetailVO queryRestaurantDetail(Integer id);

    void updateRestaurant(RestaurantChangeDTO dto);

    void addRestaurant(RestaurantChangeDTO dto);

    void deleteRestaurant(Integer id);
}
