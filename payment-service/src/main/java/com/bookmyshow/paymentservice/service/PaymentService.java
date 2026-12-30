package com.bookmyshow.paymentservice.service;

import com.bookmyshow.paymentservice.dto.PaymentDtos;
import com.bookmyshow.paymentservice.entity.Payment;
import com.bookmyshow.paymentservice.entity.PaymentStatus;
import com.bookmyshow.paymentservice.exception.ApiException;
import com.bookmyshow.paymentservice.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Value("${payment.key-id}")
    private String keyId;
    @Value("${payment.key-secret}")
    private String keySecret;

    public PaymentDtos.OrderResponse createOrder(PaymentDtos.CreateOrderRequest request) {

        var existing = paymentRepository.findByBookingId(request.getBookingId());

        if(existing.isPresent()){
            return new PaymentDtos.OrderResponse(existing.get().getOrderId(),"RAZORPAY",keyId);
        }

        String orderId;
        try {

            RazorpayClient client = new RazorpayClient(keyId,keySecret);
            JSONObject options = new JSONObject();
            options.put("amount",request.getAmount().multiply(BigDecimal.valueOf(100)).intValue());
            options.put("currency","INR");
            options.put("receipt","booking_"+request.getBookingId());
            Order order = client.orders.create(options);
            orderId = order.get("id");

        }catch (Exception e){
            log.error("Razorpay order failed: {}",e.getMessage());
            throw new ApiException(HttpStatus.BAD_GATEWAY,"Could not create payment order.");
        }

        Payment payment = new Payment();
        payment.setBookingId(request.getBookingId());
        payment.setAmount(request.getAmount());
        payment.setOrderId(orderId);
        payment.setStatus(PaymentStatus.CREATED);

        Payment savedPayment = paymentRepository.save(payment);
        return new PaymentDtos.OrderResponse(orderId,"RAZORPAY",keyId);

    }

    public PaymentDtos.VerifyResponse verify(PaymentDtos.VerifyRequest request){
        if (!StringUtils.hasText(request.getPaymentId()) || !StringUtils.hasText(request.getSignature())) {
            return new PaymentDtos.VerifyResponse(false);
        }

        Payment payment = paymentRepository.findByBookingId(request.getBookingId())
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Payment not found."));

        if(payment.getStatus() == PaymentStatus.SUCCESS){
            return new PaymentDtos.VerifyResponse(request.getPaymentId().equals(payment.getPaymentId()));
        }
        boolean valid;
        try {
            JSONObject object = new JSONObject();
            object.put("razorpay_order_id",payment.getOrderId());
            object.put("razorpay_payment_id",request.getPaymentId());
            object.put("razorpay_signature",request.getSignature());

            valid = Utils.verifyPaymentSignature(object,keySecret);
        } catch (RazorpayException e) {
            log.warn("Razorpay verification could not run for booking {}", request.getBookingId());
            throw new ApiException(HttpStatus.BAD_GATEWAY,"Payment verification failed.");
        }
        if (valid) {
            payment.setPaymentId(request.getPaymentId());
        }
        payment.setStatus(valid ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        paymentRepository.save(payment);
        log.info("Payment for booking {} verified {}",request.getBookingId(),valid);
        return new PaymentDtos.VerifyResponse(valid);

    }

    public void refund(PaymentDtos.RefundRequest request){
        Payment payment = paymentRepository.findByBookingId(request.getBookingId())
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Payment not found."));

        if(payment.getStatus() == PaymentStatus.REFUNDED) return;
        if(payment.getPaymentId() != null){
            try {

                RazorpayClient client = new RazorpayClient(keyId,keySecret);
                JSONObject options = new JSONObject();
                options.put("amount",payment.getAmount().multiply(BigDecimal.valueOf(100)).intValue());
                client.payments.refund(payment.getPaymentId(),options);

            } catch (Exception e) {
                log.error("Razorpay refund failed for booking {}: {}",request.getBookingId(),e.getMessage());
                throw new ApiException(HttpStatus.BAD_GATEWAY,"Refund failed.");
            }
        }
        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);
        log.info("Payment for booking {} REFUNDED",request.getBookingId());

    }
}
