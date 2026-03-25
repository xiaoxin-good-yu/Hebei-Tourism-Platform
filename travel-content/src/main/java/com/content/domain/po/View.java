package com.content.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 游玩景点表
 * @TableName view
 */
@TableName(value ="view")
@Data
public class View {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * poi唯一标识
     */
    @TableField(value = "view_id")
    private String viewId;

    /**
     * 景点名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 经纬度
     */
    @TableField(value = "location")
    private String location;

    /**
     * poi 对应的导航引导点坐标
     */
    @TableField(value = "navi_poiid")
    private String naviPoiid;

    /**
     * 所属城市
     */
    @TableField(value = "city_name")
    private String cityName;

    /**
     * 所属区县
     */
    @TableField(value = "ad_name")
    private String adName;

    /**
     * 详细地址
     */
    @TableField(value = "address")
    private String address;

    /**
     * 今日营业时间
     */
    @TableField(value = "open_time_today")
    private String openTimeToday;

    /**
     * 营业时间描述
     */
    @TableField(value = "open_time_week")
    private String openTimeWeek;

    /**
     * 联系电话
     */
    @TableField(value = "tel")
    private String tel;

    /**
     * 评分
     */
    @TableField(value = "rating")
    private String rating;

    /**
     * 人均消费
     */
    @TableField(value = "cost")
    private BigDecimal cost;

    /**
     * 图片
     */
    @TableField(value = "image_url")
    private String imageUrl;

    /**
     * poi类型编码
     */
    @TableField(value = "type_code")
    private String typeCode;

    /**
     * poi所属类型
     */
    @TableField(value = "type")
    private String type;

    /**
     * 景点类别，1公园乐园，2动植物园，3风景名胜，4海滩，5滑雪场，6展览馆
     */
    @TableField(value = "category")
    private Integer category;

    /**
     * 景点介绍
     */
    @TableField(value = "description")
    private String description;

    /**
     * 
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 
     */
    @TableField(value = "location_point", select = false)
    private String locationPoint;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        View other = (View) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getViewId() == null ? other.getViewId() == null : this.getViewId().equals(other.getViewId()))
            && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
            && (this.getLocation() == null ? other.getLocation() == null : this.getLocation().equals(other.getLocation()))
            && (this.getNaviPoiid() == null ? other.getNaviPoiid() == null : this.getNaviPoiid().equals(other.getNaviPoiid()))
            && (this.getCityName() == null ? other.getCityName() == null : this.getCityName().equals(other.getCityName()))
            && (this.getAdName() == null ? other.getAdName() == null : this.getAdName().equals(other.getAdName()))
            && (this.getAddress() == null ? other.getAddress() == null : this.getAddress().equals(other.getAddress()))
            && (this.getOpenTimeToday() == null ? other.getOpenTimeToday() == null : this.getOpenTimeToday().equals(other.getOpenTimeToday()))
            && (this.getOpenTimeWeek() == null ? other.getOpenTimeWeek() == null : this.getOpenTimeWeek().equals(other.getOpenTimeWeek()))
            && (this.getTel() == null ? other.getTel() == null : this.getTel().equals(other.getTel()))
            && (this.getRating() == null ? other.getRating() == null : this.getRating().equals(other.getRating()))
            && (this.getCost() == null ? other.getCost() == null : this.getCost().equals(other.getCost()))
            && (this.getImageUrl() == null ? other.getImageUrl() == null : this.getImageUrl().equals(other.getImageUrl()))
            && (this.getTypeCode() == null ? other.getTypeCode() == null : this.getTypeCode().equals(other.getTypeCode()))
            && (this.getType() == null ? other.getType() == null : this.getType().equals(other.getType()))
            && (this.getCategory() == null ? other.getCategory() == null : this.getCategory().equals(other.getCategory()))
            && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getLocationPoint() == null ? other.getLocationPoint() == null : this.getLocationPoint().equals(other.getLocationPoint()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getViewId() == null) ? 0 : getViewId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getLocation() == null) ? 0 : getLocation().hashCode());
        result = prime * result + ((getNaviPoiid() == null) ? 0 : getNaviPoiid().hashCode());
        result = prime * result + ((getCityName() == null) ? 0 : getCityName().hashCode());
        result = prime * result + ((getAdName() == null) ? 0 : getAdName().hashCode());
        result = prime * result + ((getAddress() == null) ? 0 : getAddress().hashCode());
        result = prime * result + ((getOpenTimeToday() == null) ? 0 : getOpenTimeToday().hashCode());
        result = prime * result + ((getOpenTimeWeek() == null) ? 0 : getOpenTimeWeek().hashCode());
        result = prime * result + ((getTel() == null) ? 0 : getTel().hashCode());
        result = prime * result + ((getRating() == null) ? 0 : getRating().hashCode());
        result = prime * result + ((getCost() == null) ? 0 : getCost().hashCode());
        result = prime * result + ((getImageUrl() == null) ? 0 : getImageUrl().hashCode());
        result = prime * result + ((getTypeCode() == null) ? 0 : getTypeCode().hashCode());
        result = prime * result + ((getType() == null) ? 0 : getType().hashCode());
        result = prime * result + ((getCategory() == null) ? 0 : getCategory().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getLocationPoint() == null) ? 0 : getLocationPoint().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", viewId=").append(viewId);
        sb.append(", name=").append(name);
        sb.append(", location=").append(location);
        sb.append(", naviPoiid=").append(naviPoiid);
        sb.append(", cityName=").append(cityName);
        sb.append(", adName=").append(adName);
        sb.append(", address=").append(address);
        sb.append(", openTimeToday=").append(openTimeToday);
        sb.append(", openTimeWeek=").append(openTimeWeek);
        sb.append(", tel=").append(tel);
        sb.append(", rating=").append(rating);
        sb.append(", cost=").append(cost);
        sb.append(", imageUrl=").append(imageUrl);
        sb.append(", typeCode=").append(typeCode);
        sb.append(", type=").append(type);
        sb.append(", category=").append(category);
        sb.append(", description=").append(description);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", locationPoint=").append(locationPoint);
        sb.append("]");
        return sb.toString();
    }
}