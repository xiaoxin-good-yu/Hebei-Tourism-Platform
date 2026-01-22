package com.travel.service;

import com.common.domain.dto.PageDTO;
import com.pojo.vo.ViewDetailVO;
import com.pojo.vo.ViewListVO;
import com.pojo.domain.View;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author 86151
* @description 针对表【view】的数据库操作Service
* @createDate 2026-01-22 10:39:26
*/
public interface ViewService extends IService<View> {

    void saveOrUpdateByViewId(List<View> viewList);

    PageDTO<ViewListVO> viewListQuery(String name, Integer pageNum, String currentLocation, Integer type, Integer distanceType, Integer sortType);

    ViewDetailVO viewDetailQuery(String viewId);
}
