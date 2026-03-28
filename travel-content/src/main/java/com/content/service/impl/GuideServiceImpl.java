package com.content.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.content.domain.po.Guide;
import com.content.mapper.GuideMapper;
import com.content.service.GuideService;
import org.springframework.stereotype.Service;

@Service
public class GuideServiceImpl extends ServiceImpl<GuideMapper, Guide> implements GuideService {
}
