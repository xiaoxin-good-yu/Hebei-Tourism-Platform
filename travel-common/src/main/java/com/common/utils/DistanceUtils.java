package com.common.utils;

/**
 * 经纬度距离计算工具类
 */
public class DistanceUtils {

    // 地球半径，单位：米
    private static final double EARTH_RADIUS = 6378137;

    /**
     * 根据经纬度计算两点间的直线距离（单位：米）
     *
     * @param lng1 起点经度
     * @param lat1 起点纬度
     * @param lng2 终点经度
     * @param lat2 终点纬度
     * @return 距离（米）
     */
    public static double getDistance(double lng1, double lat1, double lng2, double lat2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lng1) - Math.toRadians(lng2);

        double s = 2 * Math.asin(Math.sqrt(
            Math.pow(Math.sin(a / 2), 2) +
            Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)
        ));
        
        s = s * EARTH_RADIUS;
        return Math.round(s);
    }

    /**
     * 根据经纬度字符串计算距离
     * @param location1 "经度,纬度" (例如 "116.481028,39.989643")
     * @param location2 "经度,纬度"
     * @return 距离（米），如果格式错误返回 -1
     */
    public static Long getDistance(String location1, String location2) {
        if (location1 == null || location2 == null || location1.isEmpty() || location2.isEmpty()) {
            return null;
        }
        try {
            String[] split1 = location1.split(",");
            String[] split2 = location2.split(",");
            if (split1.length != 2 || split2.length != 2) {
                return null;
            }
            
            double d = getDistance(
                Double.parseDouble(split1[0]), 
                Double.parseDouble(split1[1]), 
                Double.parseDouble(split2[0]), 
                Double.parseDouble(split2[1])
            );
            return (long) d;
        } catch (Exception e) {
            return null;
        }
    }
}
