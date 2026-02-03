package com.content.domain.vo.poi;

import lombok.Data;

@Data
public class WebIpPlusResponse {

    private Integer status;

    private String info;

    private Integer infocode;

    private String county;

    private String province;

    private String city;

    private String district;

    private Integer adcode;

    private String location;

    private String ips;

    private Integer ip;
}
