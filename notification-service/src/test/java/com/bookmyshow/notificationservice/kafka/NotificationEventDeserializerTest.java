package com.bookmyshow.notificationservice.kafka;

import org.apache.kafka.common.header.internals.RecordHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.kafka.support.serializer.SerializationUtils.VALUE_DESERIALIZER_EXCEPTION_HEADER;

class NotificationEventDeserializerTest {

    private static final String TOPIC = "user.registered";
    private static final String EVENT = """
            {"userId":42,"name":"Test User","email":"test@example.com"}
            """;

    @Test
    void readsNewAndPreviouslyPublishedEvents() {
        var deserializer = new NotificationEventDeserializer();
        var expected = Map.of("userId", 42, "name", "Test User", "email", "test@example.com");
        byte[] legacyEvent = JsonMapper.builder().build().writeValueAsBytes(EVENT);

        assertEquals(expected, deserializer.deserialize(TOPIC, EVENT.getBytes(StandardCharsets.UTF_8)));
        assertEquals(expected, deserializer.deserialize(TOPIC, legacyEvent));
    }

    @Test
    void exposesMalformedValuesToTheKafkaErrorHandler() {
        try (var deserializer = new ErrorHandlingDeserializer<>(new NotificationEventDeserializer())) {
            var headers = new RecordHeaders();

            assertNull(deserializer.deserialize(TOPIC, headers, "{".getBytes(StandardCharsets.UTF_8)));
            assertNotNull(headers.lastHeader(VALUE_DESERIALIZER_EXCEPTION_HEADER));
        }
    }
}
