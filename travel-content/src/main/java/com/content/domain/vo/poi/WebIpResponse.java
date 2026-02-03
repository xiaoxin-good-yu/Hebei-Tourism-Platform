package com.content.domain.vo.poi;

import lombok.Data;

@Data
public class WebIpResponse {

    private Integer status;

    private String info;

    private Integer infocode;

    private String province;

    private String city;

    private Integer adcode;

    private String rectangle;
}
