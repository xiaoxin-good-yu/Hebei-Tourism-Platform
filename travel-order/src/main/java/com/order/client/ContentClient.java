package com.order.client;

import com.common.domain.R;
import com.common.domain.dto.DeductStockDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "travel-content-service")
public interface ContentClient {

    @PostMapping("/travel/hotel/inventory/deduct")
    R<Void> deductStock(@RequestBody List<DeductStockDTO> list);

    @GetMapping("/travel/hotel/room")
    Map<String, Long> getRoomTypeMapping(@RequestParam("hotelId") String hotelId);
}
