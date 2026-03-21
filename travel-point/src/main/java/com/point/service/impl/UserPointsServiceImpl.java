package com.point.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.PointsRecordConstants;
import com.common.exceptions.CommonException;
import com.common.utils.CollUtils;
import com.common.utils.DateUtils;
import com.common.utils.UserContext;
import com.point.domain.PointsExchange;
import com.point.domain.PointsRecord;
import com.point.domain.UserPoints;
import com.point.mapper.UserPointsMapper;
import com.point.service.PointsExchangeService;
import com.point.service.PointsRecordService;
import com.point.service.UserPointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
* @author 86151
* @description 针对表【user_points(用户积分核心表)】的数据库操作Service实现
* @createDate 2026-03-03 14:50:58
*/
@Service
@Slf4j
@RequiredArgsConstructor
public class UserPointsServiceImpl extends ServiceImpl<UserPointsMapper, UserPoints> implements UserPointsService{

    private final PointsRecordService pointsRecordService;

    private final StringRedisTemplate redisTemplate;

    private final PointsExchangeService pointsExchangeService;

    @Override
    @Transactional
    public void sign() {
        Integer userId = UserContext.getUser();
        UserPoints userPoints = this.getById(userId);

        if (userPoints != null) {
            LocalDateTime lastCheckInTime = userPoints.getLastCheckInTime();
            if (lastCheckInTime != null) {
                LocalDate lastCheckInTimeLocalDate = lastCheckInTime.toLocalDate();
                if (lastCheckInTimeLocalDate.equals(LocalDate.now())) {
                   throw new CommonException("今天已经签到过了");
                }
            }
        }

        if (userPoints == null) {
            userPoints = new UserPoints();
            userPoints.setUserId(userId);
            userPoints.setPoints(10);
            userPoints.setCheckInDays(1);
            userPoints.setLastCheckInTime(LocalDateTime.now());
            this.save(userPoints);
            return;
        }

        Integer checkInDays = userPoints.getCheckInDays();
        if (checkInDays == 7) {
            checkInDays = 0;
        }

        LocalDateTime lastCheckInTime = userPoints.getLastCheckInTime();
        if (lastCheckInTime != null) {
            LocalDate lastCheckInTimeLocalDate = lastCheckInTime.toLocalDate();
            if (lastCheckInTimeLocalDate.plusDays(1).isBefore(LocalDate.now())) {
                checkInDays = 0;
            }
        }

        if (checkInDays != 6) {
            userPoints.setPoints(userPoints.getPoints() + 10);
        } else {
            userPoints.setPoints(userPoints.getPoints() + 50);
        }
        userPoints.setCheckInDays(checkInDays + 1);
        userPoints.setLastCheckInTime(LocalDateTime.now());
        this.updateById(userPoints);

        // 添加积分记录
        PointsRecord pointsRecord = new PointsRecord();
        pointsRecord.setUserId(userId);
        pointsRecord.setType(PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_SIGN);
        if (checkInDays != 6) {
            pointsRecord.setAmount(10);
        } else {
            pointsRecord.setAmount(50);
        }
        pointsRecord.setDescription("签到");
        pointsRecord.setOrderId(null);
        pointsRecord.setCreateTime(LocalDateTime.now());
        pointsRecordService.save(pointsRecord);
    }

    @Override
    public Boolean isSign() {
        Integer userId = UserContext.getUser();
        UserPoints userPoints = this.getById(userId);
        if (userPoints == null) {
            return false;
        }
        LocalDateTime lastCheckInTime = userPoints.getLastCheckInTime();
        if (lastCheckInTime != null) {
            return lastCheckInTime.toLocalDate().equals(LocalDate.now());
        }
        return false;
    }

    @Override
    public Integer signDays() {
        Integer userId = UserContext.getUser();
        UserPoints userPoints = this.getById(userId);
        if (userPoints != null) {

            Integer checkInDays = userPoints.getCheckInDays();
            if (checkInDays == 7) {
                LocalDateTime lastCheckInTime = userPoints.getLastCheckInTime();
                if (lastCheckInTime != null) {
                    LocalDate lastCheckInTimeLocalDate = lastCheckInTime.toLocalDate();
                    if (!lastCheckInTimeLocalDate.equals(LocalDate.now())) {
                        checkInDays = 0;
                    }
                }
            }

            LocalDateTime lastCheckInTime = userPoints.getLastCheckInTime();
            if (lastCheckInTime != null) {
                LocalDate lastCheckInTimeLocalDate = lastCheckInTime.toLocalDate();
                if (lastCheckInTimeLocalDate.plusDays(1).isBefore(LocalDate.now())) {
                    checkInDays = 0;
                }
            }
            return checkInDays;
        }
        return 0;
    }

    @Override
    public Integer getUserPoints(Integer userId) {
        UserPoints userPoints = this.getById(userId);
        if (userPoints != null) {
            return userPoints.getPoints();
        }
        return 0;
    }

    @Override
    public Boolean checkTask(Integer userId) {

        List<PointsRecord> list = pointsRecordService.lambdaQuery()
                .eq(PointsRecord::getUserId, userId)
                .eq(PointsRecord::getType, PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_BROWSE_ATTRACTIONS)
                .ge(PointsRecord::getCreateTime, DateUtils.getDayStartTime(LocalDateTime.now()))
                .le(PointsRecord::getCreateTime, DateUtils.getDayEndTime(LocalDateTime.now()))
                .list();

        return !CollUtils.isEmpty(list);
    }

    @Override
    public Integer checkHotView() {
        Integer userId = UserContext.getUser();
        String today = DateUtils.format(new Date(), "yyyyMMdd");
        String key = "task:view:scenic:" + userId + ":" + today;

        Long size = redisTemplate.opsForSet().size(key);
        return size != null ? size.intValue() : 0;
    }

    @Override
    @Transactional
    public void claimHotViewReward() {
        Integer userId = UserContext.getUser();

        // 1. Check if already claimed
        if (checkTask(userId)) {
            throw new CommonException("今日任务已完成，请勿重复领取");
        }

        // 2. Check if requirements met
        Integer count = checkHotView();
        if (count < 3) {
            throw new CommonException("任务未完成");
        }

        // 3. Add points
        UserPoints userPoints = this.getById(userId);
        if (userPoints == null) {
            userPoints = new UserPoints();
            userPoints.setUserId(userId);
            userPoints.setPoints(20);
            userPoints.setCheckInDays(1);
            userPoints.setLastCheckInTime(LocalDateTime.now());
            this.save(userPoints);
            return;
        }

        userPoints.setPoints(userPoints.getPoints() + 20);
        this.updateById(userPoints);

        // 4. Record transaction
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setType(PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_BROWSE_ATTRACTIONS);
        record.setAmount(20);
        record.setDescription("浏览热门景点任务奖励");
        record.setCreateTime(LocalDateTime.now());
        pointsRecordService.save(record);
    }

    @Override
    @Transactional
    public void claimSignReward() {
        Integer userId = UserContext.getUser();

        List<PointsRecord> list = pointsRecordService.lambdaQuery()
                .eq(PointsRecord::getUserId, userId)
                .eq(PointsRecord::getType, PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_TASK)
                .ge(PointsRecord::getCreateTime, DateUtils.getDayStartTime(LocalDateTime.now()))
                .le(PointsRecord::getCreateTime, DateUtils.getDayEndTime(LocalDateTime.now()))
                .list();
        if (CollUtils.isNotEmpty(list)) {
            throw new CommonException("今日任务已完成，请勿重复领取");
        }

        this.lambdaUpdate()
                .eq(UserPoints::getUserId, userId)
                .setSql("points = points + 10")
                .update();

        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setType(PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_TASK);
        record.setAmount(10);
        record.setDescription("每日签到任务奖励");
        record.setCreateTime(LocalDateTime.now());
        pointsRecordService.save(record);
    }

    @Override
    @Transactional
    public void claimUserInfoReward() {
        Integer userId = UserContext.getUser();

        List<PointsRecord> list = pointsRecordService.lambdaQuery()
                .eq(PointsRecord::getUserId, userId)
                .eq(PointsRecord::getType, PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_COMPLETE_PROFILE)
                .list();
        if (CollUtils.isNotEmpty(list)) {
            throw new CommonException("该任务已完成，请勿重复领取");
        }

        this.lambdaUpdate()
                .eq(UserPoints::getUserId, userId)
                .setSql("points = points + 50")
                .update();

        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setType(PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_COMPLETE_PROFILE);
        record.setAmount(50);
        record.setDescription("完善个人信息任务奖励");
        record.setCreateTime(LocalDateTime.now());
        pointsRecordService.save(record);
    }

    @Override
    public Boolean checkSignReward() {
        Integer userId = UserContext.getUser();

        List<PointsRecord> list = pointsRecordService.lambdaQuery()
                .eq(PointsRecord::getUserId, userId)
                .eq(PointsRecord::getType, PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_TASK)
                .ge(PointsRecord::getCreateTime, DateUtils.getDayStartTime(LocalDateTime.now()))
                .le(PointsRecord::getCreateTime, DateUtils.getDayEndTime(LocalDateTime.now()))
                .list();
        return CollUtils.isNotEmpty(list);
    }

    @Override
    public Boolean checkHotViewReward() {
        Integer userId = UserContext.getUser();

        List<PointsRecord> list = pointsRecordService.lambdaQuery()
                .eq(PointsRecord::getUserId, userId)
                .eq(PointsRecord::getType, PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_BROWSE_ATTRACTIONS)
                .ge(PointsRecord::getCreateTime, DateUtils.getDayStartTime(LocalDateTime.now()))
                .le(PointsRecord::getCreateTime, DateUtils.getDayEndTime(LocalDateTime.now()))
                .list();
        return CollUtils.isNotEmpty(list);
    }

    @Override
    public Boolean checkUserInfoReward() {
        Integer userId = UserContext.getUser();

        List<PointsRecord> list = pointsRecordService.lambdaQuery()
                .eq(PointsRecord::getUserId, userId)
                .eq(PointsRecord::getType, PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_COMPLETE_PROFILE)
                .list();
        return CollUtils.isNotEmpty(list);
    }

    @Override
    public void lottery(Integer points) {
        UserPoints userPoints = this.lambdaQuery()
                .eq(UserPoints::getUserId, UserContext.getUser())
                .one();
        if (userPoints.getPoints() < points) {
            throw new CommonException("积分不足");
        }

        this.lambdaUpdate()
                .eq(UserPoints::getUserId, UserContext.getUser())
                .setSql("points = points - " + points)
                .update();

        PointsRecord record = new PointsRecord();
        record.setUserId(UserContext.getUser());
        record.setType(PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_LOTTERY_CONSUME);
        record.setAmount(-points);
        record.setDescription("抽奖消耗积分");
        record.setCreateTime(LocalDateTime.now());
        pointsRecordService.save(record);
    }

    @Override
    public void lotteryReward(Integer type) {
        if (type == null) {
            throw new CommonException("奖品不存在");
        }

        int points = 0;

        if (Objects.equals(type, PointsRecordConstants.LotteryPrizeConstants.PRIZE_POINTS_50)) {
            points = 50;
        } else if (Objects.equals(type, PointsRecordConstants.LotteryPrizeConstants.PRIZE_POINTS_200)) {
            points = 200;
        } else if (Objects.equals(type, PointsRecordConstants.LotteryPrizeConstants.PRIZE_POINTS_1000)) {
            points = 1000;
        } else if (Objects.equals(type, PointsRecordConstants.LotteryPrizeConstants.PRIZE_VOUCHER_50)) {
            PointsExchange pointsExchange = new PointsExchange();
            pointsExchange.setUserId(UserContext.getUser());
            pointsExchange.setGoodsId(29L);
            pointsExchange.setPoints(100);
            pointsExchange.setStatus(PointsRecordConstants.PointsExchangeStatus.COMPLETED);
            pointsExchange.setCreateTime(LocalDateTime.now());
            pointsExchange.setUpdateTime(LocalDateTime.now());
            pointsExchangeService.save(pointsExchange);
        } else if (Objects.equals(type, PointsRecordConstants.LotteryPrizeConstants.PRIZE_TRAVEL_FUND)) {
            PointsExchange pointsExchange = new PointsExchange();
            pointsExchange.setUserId(UserContext.getUser());
            pointsExchange.setGoodsId(36L);
            pointsExchange.setPoints(100);
            pointsExchange.setStatus(PointsRecordConstants.PointsExchangeStatus.COMPLETED);
            pointsExchange.setCreateTime(LocalDateTime.now());
            pointsExchange.setUpdateTime(LocalDateTime.now());
            pointsExchangeService.save(pointsExchange);
        }

        if (points != 0) {
            this.lambdaUpdate()
                    .eq(UserPoints::getUserId, UserContext.getUser())
                    .setSql("points = points + " + points)
                    .update();

            PointsRecord record = new PointsRecord();
            record.setUserId(UserContext.getUser());
            record.setType(PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_LOTTERY_WIN);
            record.setAmount(points);
            record.setDescription("抽奖获得积分");
            record.setCreateTime(LocalDateTime.now());
            pointsRecordService.save(record);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductPointsForOrder(Integer userId, Integer amount, Long orderId) {
        if (userId == null || amount == null || amount <= 0) {
            return;
        }
        
        UserPoints userPoints = this.getById(userId);
        if (userPoints == null || userPoints.getPoints() < amount) {
            throw new CommonException("积分不足以抵扣");
        }
        
        // 扣减积分
        this.lambdaUpdate()
                .eq(UserPoints::getUserId, userId)
                .ge(UserPoints::getPoints, amount)
                .setSql("points = points - " + amount)
                .update();

        // 记录积分流水
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setType(PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_PAYMENT_DISCOUNT);
        record.setAmount(-amount);
        record.setDescription("订单支付抵扣");
        record.setOrderId(orderId);
        record.setCreateTime(LocalDateTime.now());
        pointsRecordService.save(record);
    }

    @Override
    public void regressionPoints(Long orderId) {
        if (orderId == null) {
            return;
        }

        PointsRecord record = pointsRecordService.lambdaQuery()
                .eq(PointsRecord::getOrderId, orderId)
                .eq(PointsRecord::getType, PointsRecordConstants.PointsRecordType.POINTS_RECORD_TYPE_PAYMENT_DISCOUNT)
                .one();
        if (record == null) {
            return;
        }
        this.lambdaUpdate()
                .eq(UserPoints::getUserId, record.getUserId())
                .setSql("points = points - " + record.getAmount())
                .update();
    }
}




