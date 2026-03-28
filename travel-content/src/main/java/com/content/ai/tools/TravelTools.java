package com.content.ai.tools;

import com.content.ai.tools.request.HotelSearchRequest;
import com.content.ai.tools.request.RestaurantSearchRequest;
import com.content.ai.tools.request.ViewSearchRequest;
import com.content.domain.po.Hotel;
import com.content.domain.po.Restaurant;
import com.content.domain.po.View;
import com.content.service.HotelService;
import com.content.service.RestaurantService;
import com.content.service.ViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class TravelTools {

    private final ViewService viewService;
    private final HotelService hotelService;
    private final RestaurantService restaurantService;

    @Bean
    @Description("根据关键词、城市名称等条件查询旅游景点信息")
    public Function<ViewSearchRequest, List<View>> searchViews() {
        return request -> {
            log.info("AI Tool Call: searchViews with {}", request);
            try {
                return viewService.getViewList(
                        request.keyword(),
                        request.cityName()
                );
            } catch (Exception e) {
                log.error("Tool execution failed", e);
                return Collections.emptyList();
            }
        };
    }

    @Bean
    @Description("根据关键词、城市、价格范围查询酒店信息")
    public Function<HotelSearchRequest, List<Hotel>> searchHotels() {
        return request -> {
            log.info("AI Tool Call: searchHotels with {}", request);
            try {
                return hotelService.getHotelList(
                        request.keyword(),
                        request.cityName(),
                        request.minPrice(),
                        request.maxPrice()
                );
            } catch (Exception e) {
                log.error("Tool execution failed", e);
                return Collections.emptyList();
            }
        };
    }

    @Bean
    @Description("根据关键词、城市名称等条件查询餐厅信息")
    public Function<RestaurantSearchRequest, List<Restaurant>> searchRestaurants() {
        return request -> {
            log.info("AI Tool Call: searchViews with {}", request);
            try {
                return restaurantService.getRestaurantList(
                        request.keyword(),
                        request.cityName()
                );
            } catch (Exception e) {
                log.error("Tool execution failed", e);
                return Collections.emptyList();
            }
        };
    }
}
