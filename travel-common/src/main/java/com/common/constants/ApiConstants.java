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
    String API_REGION_SHIJIAZHUANG = "130100"; // 河北石家庄
    String API_REGION_TANGSHAN = "130200"; // 河北唐山
    String API_REGION_QINHUANGDAO = "130300"; // 河北秦皇岛
    String API_REGION_HANDAN = "130400"; // 河北邯郸
    String API_REGION_XINGTAI = "130500"; // 河北邢台
    String API_REGION_BAODING = "130600"; // 河北保定
    String API_REGION_ZHANGJIAKOU = "130700"; // 河北张家口
    String API_REGION_CHENGDE = "130800"; // 河北承德
    String API_REGION_CANGZHOU = "130900"; // 河北沧州
    String API_REGION_LANGFANG = "131000"; // 河北廊坊
    String API_REGION_HENGSHUI = "131100"; // 河北衡水

    //景点页面指定地点类型
    String API_TYPE = "110100|110101|110102|110103|110104|110105|110201|110202|110203|110204|110205|110206" +
            "|110207|110208|110209|110210|080501|080106|140100|140200|140400|140600";
    //酒店页面指定地点类型
    String API_HOTEL_TYPE = "100100|100101|100102|100103|100104|100105|100200|100201";
    //美食页面指定地点类型 (餐饮服务)
    String API_FOOD_TYPE = "050101|050102|050103|050104|050105|050106|050107|050108|050109|050110" +
            "|050111|050112|050113|050114|050115|050116|050117|050118|050119|050120|050121|050122|050123" +
            "|050201|050202|050203|050204|050205|050206|050207|050208|050209|050210|050211|050212|050213|050214|050215|050216|050217" +
            "|050301|050302|050303|050304|050305|050306|050307|050308|050309|050310|050311";
    //地方菜
    String API_FOOD_TYPE_DiFang = "050102|050103|050104|050105|050106|050107|050108|050109|050110" +
            "|050111|050112|050113|050114|050115|050116|050118|050120|050121|050122|050123";
    //火锅店
    String API_FOOD_TYPE_HuoGuo = "050117";
    //西餐
    String API_FOOD_TYPE_XiCai = "050201|050202|050203|050204|050205|050206|050207|050208|050209|050210|050211|050212|050213|050214|050215|050216|050217";
    //快餐
    String API_FOOD_TYPE_KuaCai = "050301|050302|050303|050304|050305|050306|050307|050308|050309|050310|050311";
    //河北市级常量
    String HEBEI = "河北省"; // 河北
    String SHIJIAZHUANG = "石家庄市"; // 河北石家庄
    String TANGSHAN = "唐山市"; // 河北唐山
    String QINHUANGDAO = "秦皇岛市"; // 河北秦皇岛
    String HANDAN = "邯郸市"; // 河北邯郸
    String XINGTAI = "邢台市"; // 河北邢台
    String BAODING = "保定市"; // 河北保定
    String ZHANGJIAKOU = "张家口市"; // 河北张家口
    String CHENGDE = "承德市"; // 河北承德
    String CANGZHOU = "沧州市"; // 河北沧州
    String LANGFANG = "廊坊市"; // 河北廊坊
    String HENGSHUI = "衡水市"; // 河北衡水
}
