package com.point.controller;

import com.common.domain.R;
import com.point.service.UserPointsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/travel/point")
@Slf4j
@RequiredArgsConstructor
@Api(tags = "积分相关接口")
public class PointController {

    private final UserPointsService userPointsService;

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

}
