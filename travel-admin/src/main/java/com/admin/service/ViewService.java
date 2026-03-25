package com.admin.service;

import com.admin.domain.po.View;
import com.admin.domain.vo.TopVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
* @author 86151
* @description 针对表【view(游玩景点表)】的数据库操作Service
* @createDate 2026-03-24 22:09:34
*/
public interface ViewService extends IService<View> {

    List<Map<String, Long>> queryHotViewProportion();

    List<TopVO> queryHotViewTop();
}
