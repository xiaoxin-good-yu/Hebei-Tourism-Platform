package com.content.ai.tools;

import com.common.domain.dto.PageDTO;
import com.content.ai.tools.request.HotelSearchRequest;
import com.content.ai.tools.request.ViewSearchRequest;
import com.content.domain.vo.HotelListVO;
import com.content.domain.vo.ViewListVO;
import com.content.service.HotelService;
import com.content.service.ViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class TravelTools {

    private final ViewService viewService;
    private final HotelService hotelService;

    @Bean
    @Description("根据关键词、城市名称等条件查询旅游景点信息")
    public Function<ViewSearchRequest, List<ViewListVO>> searchViews() {
        return request -> {
            log.info("AI Tool Call: searchViews with {}", request);
            try {
                // 调用 ViewService.viewListQuery
                // 参数映射: name -> keyword, currentLocation -> cityName (简单映射)
                // pageNum 默认为 1
                PageDTO<ViewListVO> result = viewService.viewListQuery(
                        request.keyword(),
                        1,
                        request.cityName() != null ? request.cityName() : "石家庄", // 默认位置
                        null,
                        null,
                        null
                );
                return result.getList();
            } catch (Exception e) {
                log.error("Tool execution failed", e);
                return Collections.emptyList();
            }
        };
    }

    @Bean
    @Description("根据关键词、城市、价格范围查询酒店信息")
    public Function<HotelSearchRequest, List<HotelListVO>> searchHotels() {
        return request -> {
            log.info("AI Tool Call: searchHotels with {}", request);
            try {
                // 调用 HotelService.hotelListQuery
                // adCode暂时无法转换，传入null
                // currentLocation 默认为 cityName
                PageDTO<HotelListVO> result = hotelService.hotelListQuery(
                        null,
                        1,
                        request.cityName() != null ? request.cityName() : "石家庄",
                        LocalDate.now(),
                        LocalDate.now().plusDays(1),
                        2, // 默认2人
                        request.keyword(),
                        request.minPrice(),
                        request.maxPrice(),
                        null,
                        null,
                        null
                );
                return result.getList();
            } catch (Exception e) {
                log.error("Tool execution failed", e);
                return Collections.emptyList();
            }
        };
    }
}
