package com.content.domain.vo.poi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
public class PoiResponse {

    private String status;    // 状态码：0或1
    private String info;      // 状态说明
    private String infocode;  // 信息代码
    private String count;     // POI数量
    private List<POI> pois;   // POI列表


    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class POI {
        // 基础字段
        private String name;
        private String id;
        private String location;  // 经纬度，如 "116.397428,39.90923"
        private String type;
        private String typecode;
        private String pname;     // 省份名称
        private String cityname;  // 城市名称
        private String adname;    // 区县名称
        private String address;
        private String pcode;     // 省份编码
        private String adcode;    // 区域编码
        private String citycode;  // 城市编码

        // 可选字段 - 通过show_fields设置
        private List<ChildPOI> children;
        private Business business;
        private IndoorInfo indoor;
        private NaviInfo navi;
        private List<Photo> photos;
    }

    @Data
    public static class ChildPOI {
        private String id;  //子 poi 唯一标识
        private String name;  //子 poi 名称
        private String location;  //子 poi 经纬度
        private String address;  //子 poi 详细地址
        private String subtype;  //子 poi 所属类型
        private String typecode;  //子 poi 分类编码
        private String sname;  //子 poi 分类信息
    }

    @Data
    public static class Business {
        private String business_area;      // 所属商圈
        private String opentime_today;     // 今日营业时间
        private String opentime_week;      // 周营业时间
        private String tel;               // poi 的联系电话
        private String tag;               // poi 特色内容，目前仅在美食poi下返回
        private String rating;            // poi 评分，目前仅在餐饮、酒店、景点、影院类 POI 下返回
        private String cost;              // poi 人均消费，目前仅在餐饮、酒店、景点、影院类 POI 下返回
        private String parking_type;       // 停车场类型（地下、地面、路边），目前仅在停车场类 POI 下返回
        private String alias;             // poi 的别名，无别名时不返回
        private String keytag;            // poi 标识，用于确认poi信息类型
        private String rectag;            // 用于再次确认信息类型
    }

    @Data
    public static class IndoorInfo {
        private String indoor_map;     // 是否有室内地图：0或1
        private String cpid;          // 建筑ID
        private String floor;         // 楼层索引
        private String truefloor;     // 实际楼层
    }

    @Data
    public static class NaviInfo {
        private String navi_poiid;        // 导航点ID
        private String entr_location;     // 入口经纬度
        private String exit_location;     // 出口经纬度
        private String gridcode;         // 地理格ID
    }

    @Data
    public static class Photo {
        private String title;    // 图片标题
        private String url;      // 图片URL
    }
}
