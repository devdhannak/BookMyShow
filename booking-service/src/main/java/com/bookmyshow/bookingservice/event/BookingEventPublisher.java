package com.bookmyshow.bookingservice.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class BookingEventPublisher {

    private final KafkaTemplate<String,String > kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publish(String topic,BookingEvent event){

        try {
            kafkaTemplate.send(topic,String.valueOf(event.getBookingId()),objectMapper.writeValueAsString(event));
            log.info("Published {} for booking {}",topic,event.getBookingId());
        } catch (Exception e) {
            log.error("Failed to publish {} for booking {}: {}",topic,event.getBookingId(),e.getMessage());
        }

    }
}
