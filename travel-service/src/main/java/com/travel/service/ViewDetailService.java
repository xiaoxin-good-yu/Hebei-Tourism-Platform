package com.travel.service;

import com.pojo.domain.ViewDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pojo.vo.ViewDetailVO;

/**
* @author 86151
* @description 针对表【view_detail】的数据库操作Service
* @createDate 2026-01-21 12:02:19
*/
public interface ViewDetailService extends IService<ViewDetail> {

    ViewDetailVO viewDetailQuery(String viewId);
}
