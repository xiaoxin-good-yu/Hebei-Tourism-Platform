package com.pojo.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 
 * @TableName view_detail
 */
@TableName(value ="view_detail")
@Data
public class ViewDetail {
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
     * 名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 详细地址
     */
    @TableField(value = "address")
    private String address;

    /**
     * 经纬度
     */
    @TableField(value = "location")
    private String location;

    /**
     * 所属城市
     */
    @TableField(value = "cityname")
    private String cityname;

    /**
     * 城市编码
     */
    @TableField(value = "citycode")
    private String citycode;

    /**
     * 所属区县
     */
    @TableField(value = "adname")
    private String adname;

    /**
     * 区域编码
     */
    @TableField(value = "adcode")
    private String adcode;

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
     * poi 对应的导航引导点坐标
     */
    @TableField(value = "navi_poiid")
    private String naviPoiid;

    /**
     * 图片信息
     */
    @TableField(value = "url")
    private String url;

    /**
     * 景点介绍
     */
    @TableField(value = "description")
    private String description;

    /**
     * poi 所属类型
     */
    @TableField(value = "type")
    private String type;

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
        ViewDetail other = (ViewDetail) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getViewId() == null ? other.getViewId() == null : this.getViewId().equals(other.getViewId()))
            && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
            && (this.getAddress() == null ? other.getAddress() == null : this.getAddress().equals(other.getAddress()))
            && (this.getLocation() == null ? other.getLocation() == null : this.getLocation().equals(other.getLocation()))
            && (this.getCityname() == null ? other.getCityname() == null : this.getCityname().equals(other.getCityname()))
            && (this.getCitycode() == null ? other.getCitycode() == null : this.getCitycode().equals(other.getCitycode()))
            && (this.getAdname() == null ? other.getAdname() == null : this.getAdname().equals(other.getAdname()))
            && (this.getAdcode() == null ? other.getAdcode() == null : this.getAdcode().equals(other.getAdcode()))
            && (this.getTel() == null ? other.getTel() == null : this.getTel().equals(other.getTel()))
            && (this.getRating() == null ? other.getRating() == null : this.getRating().equals(other.getRating()))
            && (this.getCost() == null ? other.getCost() == null : this.getCost().equals(other.getCost()))
            && (this.getNaviPoiid() == null ? other.getNaviPoiid() == null : this.getNaviPoiid().equals(other.getNaviPoiid()))
            && (this.getUrl() == null ? other.getUrl() == null : this.getUrl().equals(other.getUrl()))
            && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
            && (this.getType() == null ? other.getType() == null : this.getType().equals(other.getType()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getViewId() == null) ? 0 : getViewId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getAddress() == null) ? 0 : getAddress().hashCode());
        result = prime * result + ((getLocation() == null) ? 0 : getLocation().hashCode());
        result = prime * result + ((getCityname() == null) ? 0 : getCityname().hashCode());
        result = prime * result + ((getCitycode() == null) ? 0 : getCitycode().hashCode());
        result = prime * result + ((getAdname() == null) ? 0 : getAdname().hashCode());
        result = prime * result + ((getAdcode() == null) ? 0 : getAdcode().hashCode());
        result = prime * result + ((getTel() == null) ? 0 : getTel().hashCode());
        result = prime * result + ((getRating() == null) ? 0 : getRating().hashCode());
        result = prime * result + ((getCost() == null) ? 0 : getCost().hashCode());
        result = prime * result + ((getNaviPoiid() == null) ? 0 : getNaviPoiid().hashCode());
        result = prime * result + ((getUrl() == null) ? 0 : getUrl().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getType() == null) ? 0 : getType().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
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
        sb.append(", address=").append(address);
        sb.append(", location=").append(location);
        sb.append(", cityname=").append(cityname);
        sb.append(", citycode=").append(citycode);
        sb.append(", adname=").append(adname);
        sb.append(", adcode=").append(adcode);
        sb.append(", tel=").append(tel);
        sb.append(", rating=").append(rating);
        sb.append(", cost=").append(cost);
        sb.append(", naviPoiid=").append(naviPoiid);
        sb.append(", url=").append(url);
        sb.append(", description=").append(description);
        sb.append(", type=").append(type);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append("]");
        return sb.toString();
    }
}