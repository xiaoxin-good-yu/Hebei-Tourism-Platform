package com.travel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.domain.dto.PageDTO;
import com.pojo.domain.View;
import com.pojo.vo.ViewListVO;

import java.util.List;

public interface ViewService extends IService<View> {

    PageDTO<ViewListVO> viewListQuery(String name, Integer pageNum, String currentLocation, Integer type, Integer distanceType, Integer sortType);

    void saveOrUpdateByViewId(List<View> viewList);
}
