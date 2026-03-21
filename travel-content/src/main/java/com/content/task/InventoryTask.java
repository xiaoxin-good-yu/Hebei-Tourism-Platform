package com.content.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.content.domain.po.Hotel;
import com.content.domain.po.HotelRoomInventory;
import com.content.domain.po.HotelRoomType;
import com.content.service.HotelRoomInventoryHistoryService;
import com.content.service.HotelRoomInventoryService;
import com.content.service.HotelRoomTypeService;
import com.content.service.HotelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 酒店库存定时任务
 * 1. 自动补充未来90天的库存数据
 * 2. 自动归档过期数据到历史表
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class InventoryTask implements ApplicationRunner {

    private final HotelRoomInventoryService inventoryService;
    private final HotelRoomInventoryHistoryService inventoryHistoryService;
    private final HotelRoomTypeService roomTypeService;
    private final HotelService hotelService;
    
    // 配置生成未来多少天的数据
    // 优化：设置为 95 天，提供 5 天的缓冲期 (Buffer)
    // 这样即使定时任务在凌晨 00:30 执行，在 00:00-00:30 期间，系统依然有足够的数据覆盖第 90 天的需求
    // 避免了临界时间点的"库存断供"问题
    private static final int DAYS_TO_GENERATE = 95;
    // 每次批量插入的大小
    private static final int BATCH_SIZE = 1000;

    /**
     * 每天凌晨 00:30 执行
     */
    @Scheduled(cron = "0 30 0 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void maintainInventory() {
        log.info("开始执行酒店库存维护任务...");
        // todo 优化定时任务房型
        LocalDate today = LocalDate.now();
        
        // 1. 归档过期数据
        archiveExpiredInventory(today);
        
        // 2. 补充未来缺失的库存
        supplementInventory(today);
        
        log.info("酒店库存维护任务执行完成");
    }

    private void archiveExpiredInventory(LocalDate today) {
        log.info("开始归档过期库存数据...");
        // 查询过期数据
        LambdaQueryWrapper<HotelRoomInventory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.lt(HotelRoomInventory::getDate, today);
        List<HotelRoomInventory> expiredList = inventoryService.list(queryWrapper);
        
        if (expiredList.isEmpty()) {
            log.info("没有需要归档的过期数据");
            return;
        }

        log.info("发现 {} 条过期数据，开始迁移...", expiredList.size());
        
        // 批量插入到历史表 (这里使用 Mapper 自定义 SQL 或 JDBC 可能会更好，但为了简化直接用 Service)
        // 注意：MyBatis-Plus Service 默认是操作主表的，操作历史表需要专门的 Mapper/Service
        // 这里演示逻辑，实际开发建议创建 HotelRoomInventoryHistoryService
        // 由于没有创建历史表的实体和 Service，这里我们使用原生 SQL 或 Mapper 方法来实现归档
        // 为了演示方便，这里我们假设已经在 Mapper 中添加了归档方法，或者直接删除过期数据
        // 实际上，生产环境应该 insert into history select * from current where date < today

        //归档历史数据
        inventoryHistoryService.archive(expiredList);
        //删除过期数据
        inventoryService.deleteExpired(today);
        log.info("过期数据归档完成");
    }

    private void supplementInventory(LocalDate today) {
        log.info("开始检查并补充未来库存...");
        LocalDate endDate = today.plusDays(DAYS_TO_GENERATE);
        
        // 获取所有房型 (连表查出酒店的 min_price，或者先查所有酒店，再把 min_price 映射给房型)
        List<Hotel> allHotels = hotelService.list();
        Map<Long, BigDecimal> hotelMinPriceMap = allHotels.stream()
                .collect(Collectors.toMap(h -> Long.valueOf(h.getId()), Hotel::getMinPrice, (v1, v2) -> v1));
        
        List<HotelRoomType> roomTypes = roomTypeService.list();
        if (roomTypes.isEmpty()) {
            log.warn("未找到房型数据，跳过库存生成");
            return;
        }
        
        // 获取现有的库存数据 (为了避免全表扫描，可以按日期范围查，或者只查日期和房型ID)
        // 优化：我们不查全量，而是直接计算需要插入的数据，利用 INSERT IGNORE 或 查漏补缺
        // 查漏补缺方案：
        // 1. 获取未来90天日期列表
        // 2. 查询这段时间内已存在的 (room_type_id, date) 组合
        // 3. 计算差集
        
        List<LocalDate> dateList = new ArrayList<>();
        for (int i = 0; i < DAYS_TO_GENERATE; i++) {
            dateList.add(today.plusDays(i));
        }
        
        // 查询现有库存的 key (room_type_id + "_" + date)
        LambdaQueryWrapper<HotelRoomInventory> query = new LambdaQueryWrapper<>();
        query.between(HotelRoomInventory::getDate, today, endDate);
        query.select(HotelRoomInventory::getRoomTypeId, HotelRoomInventory::getDate);
        List<HotelRoomInventory> existingInventories = inventoryService.list(query);
        
        Set<String> existingKeys = existingInventories.stream()
                .map(i -> i.getRoomTypeId() + "_" + i.getDate().toString())
                .collect(Collectors.toSet());
        
        List<HotelRoomInventory> toInsert = new ArrayList<>();
        
        for (HotelRoomType roomType : roomTypes) {
            Long roomTypeId = roomType.getId();
            Long hotelId = roomType.getHotelId();
            
            // 获取该酒店的基础底价，如果找不到则默认 200
            BigDecimal minPrice = hotelMinPriceMap.getOrDefault(hotelId, new BigDecimal("200"));
            
            // 房型价格在 minPrice 基础上浮动 (1.0倍 ~ 2.5倍)
            // 例如大床房可能是 1.1 倍，豪华套房可能是 2.5 倍。这里用随机数模拟不同房型的差异
            double multiplier = ThreadLocalRandom.current().nextDouble(1.0, 2.5);
            BigDecimal basePrice = minPrice.multiply(new BigDecimal(multiplier)).setScale(0, RoundingMode.HALF_UP);
            
            for (LocalDate date : dateList) {
                String key = roomTypeId + "_" + date.toString();
                if (!existingKeys.contains(key)) {
                    // 缺失数据，需要补充
                    HotelRoomInventory inventory = new HotelRoomInventory();
                    inventory.setHotelId(roomType.getHotelId()); // 冗余字段
                    inventory.setRoomTypeId(roomTypeId);
                    inventory.setDate(date);
                    
                    // 价格策略：周五周六涨价 20%
                    BigDecimal price = basePrice;
                    int dayOfWeek = date.getDayOfWeek().getValue();
                    if (dayOfWeek == 5 || dayOfWeek == 6) {
                        price = basePrice.multiply(new BigDecimal("1.2"));
                    }
                    inventory.setPrice(price);
                    
                    // 库存策略：随机 5-10
                    inventory.setStock(ThreadLocalRandom.current().nextInt(5, 11));
                    // inventory.setStatus(1); // 默认 1
                    
                    toInsert.add(inventory);
                    
                    if (toInsert.size() >= BATCH_SIZE) {
                        inventoryService.saveBatch(toInsert);
                        toInsert.clear();
                    }
                }
            }
        }
        
        if (!toInsert.isEmpty()) {
            inventoryService.saveBatch(toInsert);
        }
        
        log.info("库存补充完成");
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 在项目启动后，异步执行一次任务，不会阻塞主线程启动
        CompletableFuture.runAsync(this::maintainInventory);
    }
}
