package com.pojo.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 酒店信息表
 * @TableName hotel
 */
@TableName(value ="hotel")
@Data
public class Hotel {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * poi 唯一标识
     */
    @TableField(value = "hotel_id")
    private String hotelId;

    /**
     * 酒店名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 经纬度
     */
    @TableField(value = "location")
    private String location;

    /**
     * 所在城市 
     */
    @TableField(value = "city_name")
    private String cityName;

    /**
     * 城市编码
     */
    @TableField(value = "city_code")
    private String cityCode;

    /**
     * 所属区县 
     */
    @TableField(value = "ad_name")
    private String adName;

    /**
     * 区域编码
     */
    @TableField(value = "ad_code")
    private String adCode;

    /**
     * 详细地址
     */
    @TableField(value = "address")
    private String address;

    /**
     * 所属品牌 (如: 喜来登, 希尔顿)
     */
    @TableField(value = "brand")
    private Integer brand;

    /**
     * 酒店特色
     */
    @TableField(value = "characteristic")
    private Integer characteristic;

    /**
     * 今日营业时间
     */
    @TableField(value = "opentime_today")
    private String opentimeToday;

    /**
     * 营业时间描述
     */
    @TableField(value = "opentime_week")
    private String opentimeWeek;

    /**
     * 酒店等级/类型 
     */
    @TableField(value = "typeCode")
    private String typecode;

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
     * 封面图片URL
     */
    @TableField(value = "image_url")
    private String imageUrl;

    /**
     * 酒店简介
     */
    @TableField(value = "description")
    private String description;

    /**
     * 最低起价 (冗余字段，便于列表查询)
     */
    @TableField(value = "min_price")
    private BigDecimal minPrice;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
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
        Hotel other = (Hotel) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getHotelId() == null ? other.getHotelId() == null : this.getHotelId().equals(other.getHotelId()))
            && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
            && (this.getLocation() == null ? other.getLocation() == null : this.getLocation().equals(other.getLocation()))
            && (this.getCityName() == null ? other.getCityName() == null : this.getCityName().equals(other.getCityName()))
            && (this.getCityCode() == null ? other.getCityCode() == null : this.getCityCode().equals(other.getCityCode()))
            && (this.getAdName() == null ? other.getAdName() == null : this.getAdName().equals(other.getAdName()))
            && (this.getAdCode() == null ? other.getAdCode() == null : this.getAdCode().equals(other.getAdCode()))
            && (this.getAddress() == null ? other.getAddress() == null : this.getAddress().equals(other.getAddress()))
            && (this.getBrand() == null ? other.getBrand() == null : this.getBrand().equals(other.getBrand()))
            && (this.getCharacteristic() == null ? other.getCharacteristic() == null : this.getCharacteristic().equals(other.getCharacteristic()))
            && (this.getOpentimeToday() == null ? other.getOpentimeToday() == null : this.getOpentimeToday().equals(other.getOpentimeToday()))
            && (this.getOpentimeWeek() == null ? other.getOpentimeWeek() == null : this.getOpentimeWeek().equals(other.getOpentimeWeek()))
            && (this.getTypecode() == null ? other.getTypecode() == null : this.getTypecode().equals(other.getTypecode()))
            && (this.getRating() == null ? other.getRating() == null : this.getRating().equals(other.getRating()))
            && (this.getCost() == null ? other.getCost() == null : this.getCost().equals(other.getCost()))
            && (this.getImageUrl() == null ? other.getImageUrl() == null : this.getImageUrl().equals(other.getImageUrl()))
            && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
            && (this.getMinPrice() == null ? other.getMinPrice() == null : this.getMinPrice().equals(other.getMinPrice()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getHotelId() == null) ? 0 : getHotelId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getLocation() == null) ? 0 : getLocation().hashCode());
        result = prime * result + ((getCityName() == null) ? 0 : getCityName().hashCode());
        result = prime * result + ((getCityCode() == null) ? 0 : getCityCode().hashCode());
        result = prime * result + ((getAdName() == null) ? 0 : getAdName().hashCode());
        result = prime * result + ((getAdCode() == null) ? 0 : getAdCode().hashCode());
        result = prime * result + ((getAddress() == null) ? 0 : getAddress().hashCode());
        result = prime * result + ((getBrand() == null) ? 0 : getBrand().hashCode());
        result = prime * result + ((getCharacteristic() == null) ? 0 : getCharacteristic().hashCode());
        result = prime * result + ((getOpentimeToday() == null) ? 0 : getOpentimeToday().hashCode());
        result = prime * result + ((getOpentimeWeek() == null) ? 0 : getOpentimeWeek().hashCode());
        result = prime * result + ((getTypecode() == null) ? 0 : getTypecode().hashCode());
        result = prime * result + ((getRating() == null) ? 0 : getRating().hashCode());
        result = prime * result + ((getCost() == null) ? 0 : getCost().hashCode());
        result = prime * result + ((getImageUrl() == null) ? 0 : getImageUrl().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getMinPrice() == null) ? 0 : getMinPrice().hashCode());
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
        sb.append(", hotelId=").append(hotelId);
        sb.append(", name=").append(name);
        sb.append(", location=").append(location);
        sb.append(", cityName=").append(cityName);
        sb.append(", cityCode=").append(cityCode);
        sb.append(", adName=").append(adName);
        sb.append(", adCode=").append(adCode);
        sb.append(", address=").append(address);
        sb.append(", brand=").append(brand);
        sb.append(", characteristic=").append(characteristic);
        sb.append(", opentimeToday=").append(opentimeToday);
        sb.append(", opentimeWeek=").append(opentimeWeek);
        sb.append(", typecode=").append(typecode);
        sb.append(", rating=").append(rating);
        sb.append(", cost=").append(cost);
        sb.append(", imageUrl=").append(imageUrl);
        sb.append(", description=").append(description);
        sb.append(", minPrice=").append(minPrice);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append("]");
        return sb.toString();
    }
}