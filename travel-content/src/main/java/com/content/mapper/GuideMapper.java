package com.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.content.domain.po.Guide;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GuideMapper extends BaseMapper<Guide> {
}
