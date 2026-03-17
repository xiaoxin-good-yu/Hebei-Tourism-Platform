package com.content.ai.tools.request;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

@JsonClassDescription("查询酒店的请求参数")
public record HotelSearchRequest(
        @JsonProperty(required = false) @JsonPropertyDescription("酒店名称或关键词，例如：'希尔顿'") String keyword,
        @JsonProperty(required = false) @JsonPropertyDescription("所在城市名称，例如：'石家庄'") String cityName,
        @JsonProperty(required = false) @JsonPropertyDescription("最低价格") Integer minPrice,
        @JsonProperty(required = false) @JsonPropertyDescription("最高价格") Integer maxPrice
) {}
