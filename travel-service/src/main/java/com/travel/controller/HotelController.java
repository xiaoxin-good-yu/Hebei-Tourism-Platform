package com.travel.controller;

import com.common.domain.R;
import com.common.domain.dto.PageDTO;
import com.pojo.vo.HotelDetailVO;
import com.pojo.vo.HotelListVO;
import com.travel.service.HotelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/travel/hotel")
@Slf4j
@RequiredArgsConstructor
@Api(tags = "酒店接口")
public class HotelController {

    private final HotelService hotelService;

    @ApiOperation("查询酒店列表")
    @GetMapping("/list")
    public R<PageDTO<HotelListVO>> hotelListQuery(@RequestParam(value = "adCode") String adCode,
                                                  @RequestParam("pageNum") Integer pageNum,
                                                  @RequestParam(value = "currentLocation") String currentLocation,
                                                  @RequestParam(value = "startHousingTime", required = false) String startHousingTime,
                                                  @RequestParam(value = "endHousingTime", required = false) String endHousingTime,
                                                  @RequestParam(value = "peopleNum", required = false) Integer peopleNum,
                                                  @RequestParam(value = "name", required = false) String name,
                                                  @RequestParam(value = "minPrice", required = false) Integer minPrice,
                                                  @RequestParam(value = "maxPrice", required = false) Integer maxPrice,
                                                  @RequestParam(value = "characteristic", required = false) Integer characteristic,
                                                  @RequestParam(value = "typeCode", required = false) String typeCode,
                                                  @RequestParam(value = "brand", required = false) Integer brand,
                                                  @RequestParam(value = "sortType", required = false) Integer sortType) {
        return R.ok(hotelService.hotelListQuery(adCode, pageNum, currentLocation, startHousingTime, endHousingTime, peopleNum, name, minPrice, maxPrice, characteristic, typeCode, brand, sortType));
    }

    @ApiOperation("查询酒店详情")
    @GetMapping("/detail")
    public R<HotelDetailVO> hotelDetailQuery(@RequestParam("hotelId") String hotelId) {
        return R.ok(hotelService.hotelDetailQuery(hotelId));
    }
}
