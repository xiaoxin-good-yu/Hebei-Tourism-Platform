package com.content.domain.vo.poi;

import lombok.Data;

import java.util.List;

@Data
public class GeoResponse {
    private String status;
    private String info;
    private String infocode;
    private String count;
    private List<Geocode> geocodes;

    @Data
    public static class Geocode {
        private String formatted_address;
        private String country;
        private String province;
        private String citycode;
        private String city;
        private String adcode;
        private String location;
        private String level;
    }
}
