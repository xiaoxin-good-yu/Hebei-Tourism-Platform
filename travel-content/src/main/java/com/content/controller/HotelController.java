package com.content.controller;

import com.common.domain.R;
import com.common.domain.dto.PageDTO;
import com.content.domain.vo.HotelDetailVO;
import com.content.domain.vo.HotelListVO;
import com.content.service.HotelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
                                                  @RequestParam(value = "startHousingTime", required = false) LocalDate startHousingTime,
                                                  @RequestParam(value = "endHousingTime", required = false) LocalDate endHousingTime,
                                                  @RequestParam(value = "peopleNum", required = false) Integer peopleNum,
                                                  @RequestParam(value = "name", required = false) String name,
                                                  @RequestParam(value = "minPrice", required = false) Integer minPrice,
                                                  @RequestParam(value = "maxPrice", required = false) Integer maxPrice,
                                                  @RequestParam(value = "typeCodeList", required = false) List<String> typeCodeList,
                                                  @RequestParam(value = "brandList", required = false) List<Integer> brandList,
                                                  @RequestParam(value = "sortType", required = false) Integer sortType) {
        return R.ok(hotelService.hotelListQuery(adCode, pageNum, currentLocation, startHousingTime, endHousingTime, peopleNum, name, minPrice, maxPrice, typeCodeList, brandList, sortType));
    }

    @ApiOperation("查询酒店详情")
    @GetMapping("/detail")
    public R<HotelDetailVO> hotelDetailQuery(@RequestParam("hotelId") String hotelId) {
        return R.ok(hotelService.hotelDetailQuery(hotelId));
    }

    @ApiOperation("查询酒店房间类型映射")
    @GetMapping("/room")
    Map<String, Long> getRoomTypeMapping(@RequestParam("id") String id) {
        return hotelService.getRoomTypeMapping(id);
    }
}