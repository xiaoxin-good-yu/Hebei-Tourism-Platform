package com.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.admin.domain.po.Guide;
import com.admin.service.GuideService;
import com.admin.mapper.GuideMapper;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【guide(旅游攻略文章表)】的数据库操作Service实现
* @createDate 2026-03-28 22:15:31
*/
@Service
public class GuideServiceImpl extends ServiceImpl<GuideMapper, Guide>
    implements GuideService{

}




