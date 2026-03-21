package com.content.controller;

import com.common.domain.R;
import com.common.domain.dto.PageDTO;
import com.content.domain.dto.HotelCollectDTO;
import com.content.domain.dto.HotelLikeDTO;
import com.content.domain.vo.HotelDetailVO;
import com.content.domain.vo.HotelHotVO;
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
import java.util.Set;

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
    public R<HotelDetailVO> hotelDetailQuery(@RequestParam("hotelId") String hotelId,
                                             @RequestParam(value = "startDate", required = false) LocalDate startDate,
                                             @RequestParam(value = "endDate", required = false) LocalDate endDate) {
        return R.ok(hotelService.hotelDetailQuery(hotelId, startDate, endDate));
    }

    @ApiOperation("查询酒店房间类型映射")
    @GetMapping("/room")
    Map<String, Long> getRoomTypeMapping(@RequestParam("hotelId") String hotelId) {
        return hotelService.getRoomTypeMapping(hotelId);
    }

    @ApiOperation("收藏酒店")
    @PostMapping("/collect")
    public R<Void> collectHotel(@RequestBody HotelCollectDTO dto) {
        return R.ok(hotelService.collectHotel(dto));
    }

    @ApiOperation("我的收藏")
    @GetMapping("/collect/list")
    public R<PageDTO<HotelListVO>> queryCollectedHotels(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum) {
        return R.ok(hotelService.queryCollectedHotels(pageNum));
    }

    @ApiOperation("判断自己是否对酒店进行收藏")
    @GetMapping("/collect/check")
    public R<Set<String>> checkCollection(@RequestParam("HotelIdList") List<String> HotelIdList) {
        return R.ok(hotelService.checkCollection(HotelIdList));
    }

    @ApiOperation("查询热门酒店列表")
    @GetMapping("/hot")
    public R<List<HotelHotVO>> hotelHotListQuery() {
        return R.ok(hotelService.hotelHotListQuery());
    }

    @ApiOperation("点赞酒店")
    @PostMapping("/like")
    public R<Void> likeHotel(@RequestBody HotelLikeDTO dto) {
        return R.ok(hotelService.likeHotel(dto));
    }

    @ApiOperation("判断自己是否对酒店进行点赞")
    @GetMapping("/like/check")
    public R<Boolean> checkLike(@RequestParam("HotelId") String HotelId) {
        return R.ok(hotelService.checkLike(HotelId));
    }

    @GetMapping("/image")
    Map<String, String> getImageByHotelIdSet(@RequestParam("targetIdSet") Set<String> targetIdSet) {
        return hotelService.getImageByHotelIdSet(targetIdSet);
    }
}