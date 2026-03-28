package com.content.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.domain.dto.PageDTO;
import com.content.domain.dto.ViewCollectDTO;
import com.content.domain.dto.ViewLikeDTO;
import com.content.domain.po.View;
import com.content.domain.vo.ViewDetailVO;
import com.content.domain.vo.ViewHotVO;
import com.content.domain.vo.ViewListVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
* @author 86151
* @description 针对表【view】的数据库操作Service
* @createDate 2026-01-22 10:39:26
*/
public interface ViewService extends IService<View> {

    void saveOrUpdateByViewId(List<View> viewList);

    PageDTO<ViewListVO> viewListQuery(String name, Integer pageNum, String currentLocation, Integer category, Integer distanceType, Integer sortType);

    ViewDetailVO viewDetailQuery(String viewId);

    List<ViewHotVO> viewHotListQuery();

    Void collectView(ViewCollectDTO dto);

    Set<String> checkCollection(List<String> viewIdList);

    Void likeView(ViewLikeDTO dto);

    Boolean checkLike(String viewId);

    Map<String, String> getImageByViewIdSet(Set<String> targetIdSet);

    PageDTO<ViewListVO> queryCollectedViews(Integer pageNum);

    Void reportView(String viewId);

    List<View> getViewList(String keyword, String cityName);
}
