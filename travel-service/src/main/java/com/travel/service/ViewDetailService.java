package com.travel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pojo.domain.ViewDetail;
import com.pojo.vo.ViewDetailVO;

public interface ViewDetailService extends IService<ViewDetail> {

    ViewDetailVO viewDetailQuery(String viewId);
}
