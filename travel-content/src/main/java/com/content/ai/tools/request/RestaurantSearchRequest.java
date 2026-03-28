package com.content.ai.tools.request;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

@JsonClassDescription("根据关键词和城市查询餐厅的请求参数")
public record RestaurantSearchRequest (
    @JsonProperty(required = false) @JsonPropertyDescription("景点名称或关键词，例如：'避暑山庄', '古城'") String keyword,
    @JsonProperty(required = false) @JsonPropertyDescription("所在城市名称，例如：'承德', '石家庄'") String cityName
) {}
