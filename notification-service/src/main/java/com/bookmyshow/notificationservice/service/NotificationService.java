package com.bookmyshow.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class NotificationService {

    @KafkaListener(topics = "user.registered")
    public void consumeUserRegistered(@Payload Map<String, Object> event) {
        sendNotification(value(event, "userId"), "Welcome to BookMyShow",
                String.format("Welcome %s! Your account has been successfully registered. Email: %s",
                        value(event, "name"), value(event, "email")));
    }

    @KafkaListener(topics = "booking.confirmed")
    public void consumeBookingConfirmed(@Payload Map<String, Object> event) {
        sendNotification(value(event, "userId"), "Booking Confirmed",
                String.format("Your booking for %s at %s is confirmed. Seats: %s. Amount: %s Booking Id: %s",
                        value(event, "movieTitle"), value(event, "theatreName"),
                        value(event, "seats"), value(event, "amount"), value(event, "bookingId")));
    }

    @KafkaListener(topics = "booking.failed")
    public void consumeBookingFailed(@Payload Map<String, Object> event) {
        sendNotification(value(event, "userId"), "Booking Failed",
                String.format("Your booking for %s could not be completed - Reason: %s. Booking Id: %s",
                        value(event, "movieTitle"), value(event, "reason"), value(event, "bookingId")));
    }

    private String value(Map<String, Object> event, String key) {
        return String.valueOf(event.get(key));
    }

    private void sendNotification(String userId, String title, String message) {
        log.info("To User: {} | Title: {} | Message: {}", userId, title, message);
    }
}