package com.content.domain.vo.poi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
public class DriveRouteResponse {

    private String status;    // 状态码：0或1
    private String info;      // 状态说明
    private String infocode;  // 信息代码
    private String count;     // 路径规划方案总数
    private Route route;      // 规划方案

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Route {
        private String origin;        // 起点经纬度
        private String destination;   // 终点经纬度
        private String taxi_cost;      // 预计出租车费用
        private List<Path> paths;     // 算路方案详情

        // 可选字段 - 通过show_fields设置
        private Cost cost;           // 成本信息
        private List<Tmc> tmcs;      // 路况详情
        private Navi navi;           // 导航指令
        private List<City> cities;   // 途径城市信息
        private String polyline;     // 坐标点串
    }

    @Data
    public static class Path {
        private String distance;     // 方案距离，单位：米
        private String restriction;  // 限行信息：0或1
        private List<Step> steps;    // 路线分段
    }

    @Data
    public static class Step {
        private String instruction;     // 行驶指示
        private String orientation;     // 进入道路方向
        private String road_name;        // 分段道路名称
        private String step_distance;    // 分段距离信息
    }

    @Data
    public static class Cost {
        private String duration;        // 线路耗时，单位：秒
        private String tolls;           // 道路收费，单位：元
        private String toll_distance;    // 收费路段里程，单位：米
        private String toll_road;        // 主要收费道路
        private String traffic_lights;   // 红绿灯个数，单位：个
    }

    @Data
    public static class Tmc {
        private String tmc_status;       // 路况信息
        private String tmc_distance;     // 路况相同的距离
        private String tmc_polyline;     // 路况涉及的道路坐标点串
    }

    @Data
    public static class Navi {
        private String action;           // 导航主要动作指令
        private String assistant_action;  // 导航辅助动作指令
    }

    @Data
    public static class City {
        private String adcode;          // 区域编码
        private String citycode;        // 城市编码
        private String city;            // 城市名称
        private List<District> districts; // 途径区县信息
    }

    @Data
    public static class District {
        private String name;     // 区县名称
        private String adcode;   // 区县adcode
    }

}
