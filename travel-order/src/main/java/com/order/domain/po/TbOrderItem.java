package com.order.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 订单明细表
 * @TableName tb_order_item
 */
@TableName(value ="tb_order_item")
@Data
public class TbOrderItem {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "order_id")
    private Long orderId;

    /**
     * 商品ID (门票类型ID 或 房型ID)
     */
    @TableField(value = "sku_id")
    private Long skuId;

    /**
     * 商品名称 (如: 成人票 / 豪华大床房)
     */
    @TableField(value = "sku_name")
    private String skuName;

    /**
     * 
     */
    @TableField(value = "price")
    private BigDecimal price;

    /**
     * 使用人姓名
     */
    @TableField(value = "visitor_name")
    private String visitorName;

    /**
     * 使用人身份证
     */
    @TableField(value = "visitor_id_card")
    private String visitorIdCard;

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
        TbOrderItem other = (TbOrderItem) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getOrderId() == null ? other.getOrderId() == null : this.getOrderId().equals(other.getOrderId()))
            && (this.getSkuId() == null ? other.getSkuId() == null : this.getSkuId().equals(other.getSkuId()))
            && (this.getSkuName() == null ? other.getSkuName() == null : this.getSkuName().equals(other.getSkuName()))
            && (this.getPrice() == null ? other.getPrice() == null : this.getPrice().equals(other.getPrice()))
            && (this.getVisitorName() == null ? other.getVisitorName() == null : this.getVisitorName().equals(other.getVisitorName()))
            && (this.getVisitorIdCard() == null ? other.getVisitorIdCard() == null : this.getVisitorIdCard().equals(other.getVisitorIdCard()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getOrderId() == null) ? 0 : getOrderId().hashCode());
        result = prime * result + ((getSkuId() == null) ? 0 : getSkuId().hashCode());
        result = prime * result + ((getSkuName() == null) ? 0 : getSkuName().hashCode());
        result = prime * result + ((getPrice() == null) ? 0 : getPrice().hashCode());
        result = prime * result + ((getVisitorName() == null) ? 0 : getVisitorName().hashCode());
        result = prime * result + ((getVisitorIdCard() == null) ? 0 : getVisitorIdCard().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", orderId=").append(orderId);
        sb.append(", skuId=").append(skuId);
        sb.append(", skuName=").append(skuName);
        sb.append(", price=").append(price);
        sb.append(", visitorName=").append(visitorName);
        sb.append(", visitorIdCard=").append(visitorIdCard);
        sb.append("]");
        return sb.toString();
    }
}