package com.admin.controller;

import com.admin.domain.dto.GoodsChangeDTO;
import com.admin.domain.dto.GoodsDTO;
import com.admin.domain.dto.RemarkDTO;
import com.admin.domain.po.Comment;
import com.admin.domain.po.PointsGoods;
import com.admin.domain.vo.*;
import com.admin.service.*;
import com.common.constants.RemarkConstants;
import com.common.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Api(tags = "管理端接口")
@RestController
@RequestMapping("/travel/admin")
@RequiredArgsConstructor
public class AdministrationController {

    private final UserService userService;

    private final CommentService commentService;

    private final ViewService viewService;

    private final HotelService hotelService;

    private final PointsGoodsService pointsGoodsService;

    @GetMapping("/total/user")
    @ApiOperation("查询平台用户总量")
    public R<TotalUserVO> queryTotalUser() {
        return R.ok(userService.queryTotalUser());
    }

    @GetMapping("/total/viewCount")
    @ApiOperation("统计本周景点总访问量")
    public R<TotalVO> queryTotalViewCount() {
        return R.ok(userService.queryTotalViewCount());
    }

    @GetMapping("/total/hotelCount")
    @ApiOperation("统计本周酒店总访问量")
    public R<TotalVO> queryTotalHotelCount() {
        return R.ok(userService.queryTotalHotelCount());
    }

    @GetMapping("/total/reviewRemark")
    @ApiOperation("统计待审核评论数")
    public R<Long> queryTotalReviewRemark() {
        return R.ok(commentService.queryTotalReviewRemark());
    }

    @GetMapping("/user/growthTrend")
    @ApiOperation("统计近七日用户增长趋势")
    public R<Map<LocalDate, Long>> queryUserGrowthTrend() {
        return R.ok(userService.queryUserGrowthTrend());
    }

    @GetMapping("/hotView/proportion")
    @ApiOperation("统计热门景点访问量占比")
    public R<List<Map<String, Long>>> queryHotViewProportion() {
        return R.ok(viewService.queryHotViewProportion());
    }

    @GetMapping("/hotView/top")
    @ApiOperation("统计景点点赞量排行top10")
    public R<List<TopVO>> queryHotViewTop() {
        return R.ok(viewService.queryHotViewTop());
    }

    @GetMapping("/hotHotel/top")
    @ApiOperation("统计酒店点赞量排行top10")
    public R<List<TopVO>> queryHotHotelTop() {
        return R.ok(hotelService.queryHotHotelTop());
    }

    @PostMapping("/remark/query")
    @ApiOperation("查询用户评论")
    public R<RemarkPageVO> queryUserRemark(@RequestBody RemarkDTO dto) {
        return R.ok(commentService.queryUserRemark(dto));
    }

    @PostMapping("/remark/approve/{id}")
    @ApiOperation("审核通过用户评论")
    public R<Void> approveUserRemark(@PathVariable Long id) {
        commentService.lambdaUpdate()
                .eq(Comment::getId, id)
                .set(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS)
                .update();
        return R.ok();
    }

    @PostMapping("/remark/refuse/{id}")
    @ApiOperation("审核拒绝用户评论")
    public R<Void> refuseUserRemark(@PathVariable Long id) {
        commentService.lambdaUpdate()
                .eq(Comment::getId, id)
                .set(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_REJECT)
                .update();
        return R.ok();
    }

    @PostMapping("/goods/query")
    @ApiOperation("查询商品列表")
    public R<GoodsPageVO> queryGoods(@RequestBody GoodsDTO dto) {
        return R.ok(pointsGoodsService.queryGoods(dto));
    }

    @PostMapping("/goods/update/status/{id}")
    @ApiOperation("商品上下架")
    public R<Void> updateGoodsStatus(@PathVariable Long id, @RequestParam Integer status) {
        pointsGoodsService.lambdaUpdate()
                .eq(PointsGoods::getId, id)
                .set(PointsGoods::getStatus, status)
                .update();
        return R.ok();
    }

    @PostMapping("/goods/update")
    @ApiOperation("编辑商品信息")
    public R<Void> updateGoods(@RequestBody GoodsChangeDTO dto) {
        pointsGoodsService.updateGoods(dto);
        return R.ok();
    }

    @PostMapping("/goods/detail/{id}")
    @ApiOperation("查询商品详情信息")
    public R<GoodsChangeDTO> GoodsDetailQuery(@PathVariable Long id) {
        return R.ok(pointsGoodsService.GoodsDetailQuery(id));
    }

    @PostMapping("/goods/add")
    @ApiOperation("新增商品信息")
    public R<Void> addGoods(@RequestBody GoodsChangeDTO dto) {
        pointsGoodsService.addGoods(dto);
        return R.ok();
    }

    @PostMapping("/goods/delete/{id}")
    @ApiOperation("删除商品")
    public R<Void> deleteGoods(@PathVariable Long id) {
        pointsGoodsService.removeGoods(id);
        return R.ok();
    }

}
