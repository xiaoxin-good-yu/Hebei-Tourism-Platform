package com.admin.service.impl;

import com.admin.domain.po.User;
import com.admin.domain.vo.TotalUserVO;
import com.admin.domain.vo.TotalVO;
import com.admin.mapper.UserMapper;
import com.admin.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.RedisConstants;
import com.common.constants.RoleConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
* @author 86151
* @description 针对表【user】的数据库操作Service实现
* @createDate 2026-03-22 21:03:39
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService{

    private final StringRedisTemplate redisTemplate;

    public UserServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public TotalUserVO queryTotalUser() {
        Long total = this.lambdaQuery()
                .eq(User::getRoleId, RoleConstants.ROLE_USER)
                .count();

        LocalDate now = LocalDate.now();
        WeekFields weekFields = WeekFields.ISO; // 使用 ISO 标准，周一为一周的开始
        LocalDate thisMonday = now.with(weekFields.dayOfWeek(), 1);

        Long newTotal = this.lambdaQuery()
                .eq(User::getRoleId, RoleConstants.ROLE_USER)
                .ge(User::getCreateTime, thisMonday)
                .count();

        TotalUserVO totalUserVO = new TotalUserVO();
        totalUserVO.setTotal(total);
        totalUserVO.setNewTotal(newTotal);
        return totalUserVO;
    }

    @Override
    public TotalVO queryTotalViewCount() {
        return getTotalVO(RedisConstants.VIEW_COUNT_ATTRACTION_KEY);

    }

    @Override
    public TotalVO queryTotalHotelCount() {
        return getTotalVO(RedisConstants.HOTEL_COUNT_ATTRACTION_KEY);
    }

    private TotalVO getTotalVO(String key) {
        LocalDate now = LocalDate.now();
        WeekFields weekFields = WeekFields.ISO; // 使用 ISO 标准，周一为一周的开始
        int currentWeekBasedYear  = now.getYear();
        int currentWeekNumber  = now.get(weekFields.weekOfWeekBasedYear());
        String currentWeekKey = key + currentWeekBasedYear + "-" + currentWeekNumber;

        List<Object> thisWeekViews = redisTemplate.opsForHash().values(currentWeekKey);
        long thisWeekSum  = thisWeekViews.stream().mapToLong(v -> Long.parseLong(v.toString())).sum();

        LocalDate thisMonday = now.with(weekFields.dayOfWeek(), 1);
        LocalDate lastMonday = thisMonday.minusDays(7);
        int lastWeekBasedYear = lastMonday.get(weekFields.weekBasedYear());
        int lastWeekNumber = lastMonday.get(weekFields.weekOfWeekBasedYear());
        String lastWeekKey = key + lastWeekBasedYear + "-" + lastWeekNumber;

        List<Object> lastWeekViews = redisTemplate.opsForHash().values(lastWeekKey);
        long lastWeekSum = lastWeekViews.stream()
                .mapToLong(v -> Long.parseLong(v.toString()))
                .sum();

        double changeRate = (lastWeekSum == 0)
                ? (thisWeekSum * 100.0)
                : ((double)(thisWeekSum - lastWeekSum) / lastWeekSum * 100.0);

        TotalVO totalVO = new TotalVO();
        totalVO.setTotal(thisWeekSum);
        totalVO.setProportion(changeRate);
        return totalVO;
    }

    @Override
    public Map<LocalDate, Long> queryUserGrowthTrend() {
        LocalDate now = LocalDate.now();
        LocalDate minusDays = now.minusDays(6);

        List<User> userList = this.lambdaQuery()
                .eq(User::getRoleId, RoleConstants.ROLE_USER)
                .ge(User::getCreateTime, minusDays)
                .list();

        // 统计有数据的·日期
        Map<LocalDate, Long> actualCounts = userList.stream()
                .collect(Collectors.groupingBy(
                        user -> user.getCreateTime().toLocalDate(),
                        Collectors.counting()
                ));

        // 最近7天日期列表
        List<LocalDate> last7Days = IntStream.rangeClosed(0, 6)
                .mapToObj(i -> now.minusDays(6 - i)) // 从7天前到今天：[d-6, d-5, ..., d]
                .toList();

        // 补充缺失日期，默认为0
        Map<LocalDate, Long> fullDailyCount = new TreeMap<>();
        for (LocalDate day : last7Days) {
            fullDailyCount.put(day, actualCounts.getOrDefault(day, 0L));
        }

        return fullDailyCount;

    }
}




