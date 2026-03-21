package com.point.controller;

import com.common.domain.R;
import com.point.domain.vo.GoodsRankVO;
import com.point.domain.vo.GoodsVO;
import com.point.domain.vo.ExchangeRecordVO;
import com.point.service.PointsExchangeService;
import com.point.service.PointsGoodsService;
import com.point.service.UserPointsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/travel/point")
@Slf4j
@RequiredArgsConstructor
@Api(tags = "积分相关接口")
public class PointController {

    private final UserPointsService userPointsService;
    private final PointsGoodsService pointsGoodsService;
    private final PointsExchangeService pointsExchangeService;

    @GetMapping("/exchange/records")
    @ApiOperation("查询用户的积分兑换记录")
    public R<List<ExchangeRecordVO>> getExchangeRecords() {
        return R.ok(pointsExchangeService.getExchangeRecords());
    }

    @PostMapping("/sign")
    @ApiOperation("用户签到")
    public R<Void> sign() {
        log.info("用户签到");
        userPointsService.sign();
        return R.ok();
    }

    @GetMapping("/isSign")
    @ApiOperation("查询用户是否签到")
    public R<Boolean> isSign() {
        return R.ok(userPointsService.isSign());
    }

    @GetMapping("/check/days")
    @ApiOperation("查询用户签到天数")
    public R<Integer> signDays() {
        return R.ok(userPointsService.signDays());
    }

    @GetMapping("/getUserPoints")
    Integer getUserPoints(@RequestParam("userId") Integer userId) {
        return userPointsService.getUserPoints(userId);
    }

    @GetMapping("/checkTask")
    Boolean checkTask(@RequestParam("userId") Integer userId) {
        return userPointsService.checkTask(userId);
    }

    @GetMapping("/check/hotView")
    @ApiOperation("查询用户是否完成热门浏览任务")
    public R<Integer> checkHotView() {
        return R.ok(userPointsService.checkHotView());
    }

    @PostMapping("/claim/hotView")
    @ApiOperation("领取热门浏览任务奖励")
    public R<Void> claimHotViewReward() {
        userPointsService.claimHotViewReward();
        return R.ok();
    }

    @PostMapping("/claim/sign")
    @ApiOperation("领取每日签到任务奖励")
    public R<Void> claimSignReward() {
        userPointsService.claimSignReward();
        return R.ok();
    }

    @PostMapping("/claim/userInfo")
    @ApiOperation("领取完善个人信息任务奖励")
    public R<Void> claimUserInfoReward() {
        userPointsService.claimUserInfoReward();
        return R.ok();
    }

    @GetMapping("/check/claim/sign")
    @ApiOperation("检查每日签到任务用户是否已经领取了积分")
    public R<Boolean> checkSignReward() {
        return R.ok(userPointsService.checkSignReward());
    }

    @GetMapping("/check/claim/hotView")
    @ApiOperation("检查浏览景点任务用户是否已经领取了积分")
    public R<Boolean> checkHotViewReward() {
        return R.ok(userPointsService.checkHotViewReward());
    }

    @GetMapping("/check/claim/userInfo")
    @ApiOperation("检查完善个人信息任务用户是否已经领取了积分")
    public R<Boolean> checkUserInfoReward() {
        return R.ok(userPointsService.checkUserInfoReward());
    }

    @GetMapping("/goods/query")
    @ApiOperation("查询积分商城商品")
    public R<List<GoodsVO>> goodsQuery(@RequestParam("type") Integer type) {
        return R.ok(pointsGoodsService.goodsQuery(type));
    }

    @GetMapping("/goods/detail/{id}")
    @ApiOperation("查询积分商城商品详情")
    public R<GoodsVO> getGoodsDetail(@PathVariable("id") Long id) {
        return R.ok(pointsGoodsService.getGoodsDetail(id));
    }

    @PostMapping("/goods/exchange")
    @ApiOperation("积分商城商品兑换")
    public R<Void> exchange(@RequestParam("id") Long id, @RequestParam("points") Integer points) {
        pointsGoodsService.exchange(id, points);
        return R.ok();
    }

    @GetMapping("/goods/rank")
    @ApiOperation("查询商品兑换榜单")
    public R<List<GoodsRankVO>> getGoodsExchangeRank() {
        return R.ok(pointsGoodsService.getGoodsExchangeRank());
    }

    @PostMapping("/goods/lottery")
    @ApiOperation("积分大转盘抽奖")
    public R<Void> lottery(@RequestParam("points") Integer points) {
        userPointsService.lottery(points);
        return R.ok();
    }

    @PostMapping("/goods/lottery/reward")
    @ApiOperation("抽奖获得奖品")
    public R<Void> lotteryReward(@RequestParam("type") Integer type) {
        userPointsService.lotteryReward(type);
        return R.ok();
    }

    @PostMapping("/deduct/order")
    @ApiOperation("订单支付抵扣积分")
    public R<Void> deductPointsForOrder(@RequestParam("userId") Integer userId, @RequestParam("amount") Integer amount, @RequestParam("orderId") Long orderId) {
        userPointsService.deductPointsForOrder(userId, amount, orderId);
        return R.ok();
    }

    @PostMapping("/regression")
    @ApiOperation("订单取消时回归积分")
    void regressionPoints(@RequestParam("orderId") Long orderId) {
        userPointsService.regressionPoints(orderId);
    }

}
