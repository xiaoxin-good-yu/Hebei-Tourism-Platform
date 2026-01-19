package com.common.constants;

public interface ApiConstants {

    //关键字搜索基础 url
    String API_SEARCH_URL = "https://restapi.amap.com/v5/place/text?";
    //高级ip定位基础 url
    String API_IP_URL = "https://restapi.amap.com/v5/ip/location?";
    //驾车路径规划2.0 基础 url
    String API_DRIVE_URL = "https://restapi.amap.com/v5/direction/driving?";
    //地理编码 基础 url
    String API_GEO_URL = "https://restapi.amap.com/v3/geocode/geo?";
    //天气查询 基础 url
    String API_WEATHER_URL = "https://restapi.amap.com/v3/weather/weatherInfo?";
    //id搜索 基础 url
    String API_ID_URL = "https://restapi.amap.com/v5/place/detail?";

    //指定搜索区域
    String API_REGION = "130000"; // 河北

    //指定地点类型
    String API_TYPE = "110100|110101|110102|110103|110104|110105|110201|110202|110203|110204|110205|110206|110207|110208|110209|110210|080501|080106|140100|140200|140400|140600";
}
