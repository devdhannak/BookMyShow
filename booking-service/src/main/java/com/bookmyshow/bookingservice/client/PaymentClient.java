package com.bookmyshow.bookingservice.client;

import com.bookmyshow.bookingservice.dto.PaymentDtos;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", url = "${payment.service.url}", path = "/api/v1/payments")
public interface PaymentClient {

    @PostMapping("/createorder")
    PaymentDtos.OrderResponse createOrder(@RequestBody PaymentDtos.CreateOrderRequest request);

    @PostMapping("/verify")
    PaymentDtos.VerifyResponse verify(@RequestBody PaymentDtos.VerifyRequest request);

    @PostMapping("/refund")
    void refund(@RequestBody PaymentDtos.RefundRequest request);
}
