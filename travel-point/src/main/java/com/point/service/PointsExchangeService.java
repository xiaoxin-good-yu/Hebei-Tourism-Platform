package com.point.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.point.domain.PointsExchange;
import com.point.domain.vo.ExchangeRecordVO;

import java.util.List;

/**
* @author 86151
* @description 针对表【points_exchange(积分兑换记录表)】的数据库操作Service
* @createDate 2026-03-17 15:30:57
*/
public interface PointsExchangeService extends IService<PointsExchange> {

    List<ExchangeRecordVO> getExchangeRecords();
}
