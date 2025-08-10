package com.hmall.api.client;

import com.hmall.api.dto.Order;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "order-service")
public interface OrderClient {
    @PutMapping("/orders/update/po")
    void updateOrder(@RequestBody Order order);
}
