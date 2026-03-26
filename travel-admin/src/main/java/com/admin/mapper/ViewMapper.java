package com.admin.mapper;

import com.admin.domain.po.View;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;

/**
* @author 86151
* @description 针对表【view(游玩景点表)】的数据库操作Mapper
* @createDate 2026-03-24 22:09:34
* @Entity com.admin.domain.po.View
*/
public interface ViewMapper extends BaseMapper<View> {

    @Insert("INSERT INTO view (view_id, name, location, city_name, ad_name, address, open_time_week, tel, cost, image_url, type_code, category, description, create_time, update_time, location_point) " +
            "VALUES (#{view.viewId}, #{view.name}, #{view.location}, #{view.cityName}, #{view.adName}, #{view.address}, #{view.openTimeWeek}, #{view.tel}, #{view.cost}, #{view.imageUrl}, #{view.typeCode}, #{view.category}, #{view.description}, #{view.createTime}, #{view.updateTime}, ST_PointFromText(#{pointStr}))")
    void insertWithPoint(@org.apache.ibatis.annotations.Param("view") View view, @org.apache.ibatis.annotations.Param("pointStr") String pointStr);
}




