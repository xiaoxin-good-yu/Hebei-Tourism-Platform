package com.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.order.domain.po.TbPayLog;
import com.order.service.TbPayLogService;
import com.order.mapper.TbPayLogMapper;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【tb_pay_log(支付日志表)】的数据库操作Service实现
* @createDate 2026-02-24 17:31:34
*/
@Service
public class TbPayLogServiceImpl extends ServiceImpl<TbPayLogMapper, TbPayLog>
    implements TbPayLogService{

}




