package com.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.content.domain.po.View;
import com.content.domain.vo.ViewListVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 86151
* @description 针对表【view(游玩景点表)】的数据库操作Mapper
* @createDate 2026-03-24 20:00:58
* @Entity com.content.domain.po.View
*/
public interface ViewMapper extends BaseMapper<View> {

    void saveOrUpdateByViewId(@Param("distinctViewList") List<View> distinctViewList);

    Page<ViewListVO> queryViewList(Page<ViewListVO> page,
                                   @Param("name") String name,
                                   @Param("category") Integer category,
                                   @Param("lon") Double lon,
                                   @Param("lat") Double lat,
                                   @Param("maxDistance") Long maxDistance,
                                   @Param("sortType") Integer sortType);
}




