package com.content.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 
 * @TableName hotel_room_type
 */
@TableName(value ="hotel_room_type")
@Data
public class HotelRoomType {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联酒店ID
     */
    @TableField(value = "hotel_id")
    private Long hotelId;

    /**
     * 房型名称，如：豪华大床房
     */
    @TableField(value = "name")
    private String name;

    /**
     * 面积，如：25-30㎡
     */
    @TableField(value = "area")
    private String area;

    /**
     * 床型，如：1.8米大床
     */
    @TableField(value = "bed_type")
    private String bedType;

    /**
     * 是否有窗
     */
    @TableField(value = "is_window")
    private Integer isWindow;

    /**
     * 最大入住人数
     */
    @TableField(value = "max_people")
    private Integer maxPeople;

    /**
     * 基准价格
     */
    @TableField(value = "base_price")
    private BigDecimal basePrice;

    /**
     * 房型图片URL
     */
    @TableField(value = "image_url")
    private String imageUrl;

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
        HotelRoomType other = (HotelRoomType) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getHotelId() == null ? other.getHotelId() == null : this.getHotelId().equals(other.getHotelId()))
            && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
            && (this.getArea() == null ? other.getArea() == null : this.getArea().equals(other.getArea()))
            && (this.getBedType() == null ? other.getBedType() == null : this.getBedType().equals(other.getBedType()))
            && (this.getIsWindow() == null ? other.getIsWindow() == null : this.getIsWindow().equals(other.getIsWindow()))
            && (this.getMaxPeople() == null ? other.getMaxPeople() == null : this.getMaxPeople().equals(other.getMaxPeople()))
            && (this.getBasePrice() == null ? other.getBasePrice() == null : this.getBasePrice().equals(other.getBasePrice()))
            && (this.getImageUrl() == null ? other.getImageUrl() == null : this.getImageUrl().equals(other.getImageUrl()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getHotelId() == null) ? 0 : getHotelId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getArea() == null) ? 0 : getArea().hashCode());
        result = prime * result + ((getBedType() == null) ? 0 : getBedType().hashCode());
        result = prime * result + ((getIsWindow() == null) ? 0 : getIsWindow().hashCode());
        result = prime * result + ((getMaxPeople() == null) ? 0 : getMaxPeople().hashCode());
        result = prime * result + ((getBasePrice() == null) ? 0 : getBasePrice().hashCode());
        result = prime * result + ((getImageUrl() == null) ? 0 : getImageUrl().hashCode());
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
        sb.append(", area=").append(area);
        sb.append(", bedType=").append(bedType);
        sb.append(", isWindow=").append(isWindow);
        sb.append(", maxPeople=").append(maxPeople);
        sb.append(", basePrice=").append(basePrice);
        sb.append(", imageUrl=").append(imageUrl);
        sb.append("]");
        return sb.toString();
    }
}