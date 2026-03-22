package com.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.admin.domain.po.View;
import com.admin.service.ViewService;
import com.admin.mapper.ViewMapper;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【view(游玩景点表)】的数据库操作Service实现
* @createDate 2026-03-22 21:03:59
*/
@Service
public class ViewServiceImpl extends ServiceImpl<ViewMapper, View>
    implements ViewService{

}




