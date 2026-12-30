package com.bookmyshow.paymentservice.controller;

import com.bookmyshow.paymentservice.entity.Payment;
import com.bookmyshow.paymentservice.entity.PaymentStatus;
import com.bookmyshow.paymentservice.exception.GlobalExceptionHandler;
import com.bookmyshow.paymentservice.repository.PaymentRepository;
import com.bookmyshow.paymentservice.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PaymentVerificationTest {

    private static final String SIGNATURE =
            "764e169cd5d00e82b751f73664ad3263fbd36344bbc38451167bbf5a7cb2dd29";

    private final PaymentRepository repository = mock(PaymentRepository.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var service = new PaymentService(repository);
        ReflectionTestUtils.setField(service, "keySecret", "test-secret");
        mvc = MockMvcBuilders.standaloneSetup(new PaymentController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void verifiesTheFirstCheckoutResponseAndSavesItsPaymentId() throws Exception {
        var payment = orderAwaitingPayment();

        verifyPayment("pay_test", SIGNATURE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));

        assertEquals("pay_test", payment.getPaymentId());
        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        verify(repository).save(payment);
    }

    @Test
    void rejectsASignatureForADifferentPaymentId() throws Exception {
        var payment = orderAwaitingPayment();

        verifyPayment("pay_other", SIGNATURE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false));

        assertNull(payment.getPaymentId());
    }

    @Test
    void returnsNotFoundWhenTheBookingHasNoPaymentOrder() throws Exception {
        when(repository.findByBookingId(42L)).thenReturn(Optional.empty());

        verifyPayment("pay_test", SIGNATURE)
                .andExpect(status().isNotFound());
    }

    private Payment orderAwaitingPayment() {
        var payment = new Payment();
        payment.setBookingId(42L);
        payment.setOrderId("order_test");
        payment.setStatus(PaymentStatus.CREATED);
        when(repository.findByBookingId(42L)).thenReturn(Optional.of(payment));
        return payment;
    }

    private ResultActions verifyPayment(String paymentId, String signature) throws Exception {
        return mvc.perform(post("/api/v1/payments/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"bookingId":42,"paymentId":"%s","signature":"%s"}
                        """.formatted(paymentId, signature)));
    }
}
