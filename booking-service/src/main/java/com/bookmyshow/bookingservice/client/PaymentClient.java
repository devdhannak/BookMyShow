package com.bookmyshow.bookingservice.client;

import com.bookmyshow.bookingservice.dto.PaymentDtos;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service",url = "${payment.service.url}")
public interface PaymentClient {

    PaymentDtos.OrderResponse createOrder(@RequestBody PaymentDtos.CreateOrderRequest request);

    PaymentDtos.VerifyResponse verify(@RequestBody PaymentDtos.VerifyRequest request);

    void refund(@RequestBody PaymentDtos.RefundRequest request);
}
