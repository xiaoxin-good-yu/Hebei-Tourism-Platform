package com.point.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 用户积分核心表
 * @TableName user_points
 */
@TableName(value ="user_points")
@Data
public class UserPoints {
    /**
     * 用户ID
     */
    @TableId(value = "user_id")
    private Integer userId;

    /**
     * 当前可用积分
     */
    @TableField(value = "points")
    private Integer points;

    /**
     * 连续签到天数
     */
    @TableField(value = "check_in_days")
    private Integer checkInDays;

    /**
     * 最后签到时间
     */
    @TableField(value = "last_check_in_time")
    private LocalDateTime lastCheckInTime;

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
        UserPoints other = (UserPoints) that;
        return (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getPoints() == null ? other.getPoints() == null : this.getPoints().equals(other.getPoints()))
            && (this.getCheckInDays() == null ? other.getCheckInDays() == null : this.getCheckInDays().equals(other.getCheckInDays()))
            && (this.getLastCheckInTime() == null ? other.getLastCheckInTime() == null : this.getLastCheckInTime().equals(other.getLastCheckInTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getPoints() == null) ? 0 : getPoints().hashCode());
        result = prime * result + ((getCheckInDays() == null) ? 0 : getCheckInDays().hashCode());
        result = prime * result + ((getLastCheckInTime() == null) ? 0 : getLastCheckInTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", userId=").append(userId);
        sb.append(", points=").append(points);
        sb.append(", checkInDays=").append(checkInDays);
        sb.append(", lastCheckInTime=").append(lastCheckInTime);
        sb.append("]");
        return sb.toString();
    }
}