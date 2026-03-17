package com.content.controller;

import com.common.domain.R;
import com.common.domain.dto.PageDTO;
import com.content.domain.vo.HotelHotVO;
import com.content.domain.vo.RestaurantDetailVO;
import com.content.domain.vo.RestaurantHotVO;
import com.content.domain.vo.RestaurantListVO;
import com.content.service.RestaurantService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/travel/food")
@Slf4j
@RequiredArgsConstructor
@Api(tags = "美食接口")
public class FoodController {

    private final RestaurantService restaurantService;

    @ApiOperation("查询美食餐厅列表")
    @GetMapping("/list")
    public R<PageDTO<RestaurantListVO>> restaurantListQuery(@RequestParam(value = "name", required = false) String name,
                                                            @RequestParam(value = "adCode") String adCode,
                                                            @RequestParam("pageNum") Integer pageNum,
                                                            @RequestParam(value = "currentLocation") String currentLocation,
                                                            @RequestParam(value = "type", required = false) Integer type) {
        return R.ok(restaurantService.restaurantListQuery(name, adCode, pageNum, currentLocation, type));
    }

    @ApiOperation("美食餐厅详细信息")
    @GetMapping("/detail")
    public R<RestaurantDetailVO> restaurantDetailQuery(@RequestParam("restaurantId") String restaurantId) {
        return R.ok(restaurantService.restaurantDetailQuery(restaurantId));
    }

    @ApiOperation("查询热门饭店列表")
    @GetMapping("/hot")
    public R<List<RestaurantHotVO>> restaurantHotListQuery() {
        return R.ok(restaurantService.restaurantHotListQuery());
    }

}
