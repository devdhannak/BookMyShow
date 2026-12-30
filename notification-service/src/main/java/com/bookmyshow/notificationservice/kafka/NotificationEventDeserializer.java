package com.bookmyshow.notificationservice.kafka;

import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Deserializer;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

public class NotificationEventDeserializer implements Deserializer<Map<String, Object>> {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final TypeReference<Map<String, Object>> EVENT_TYPE = new TypeReference<>() {};

    @Override
    public Map<String, Object> deserialize(String topic, byte[] data) {
        if (data == null) {
            return null;
        }

        JsonNode event = MAPPER.readTree(data);
        // Older producers passed already-serialized JSON to a JSON serializer.
        if (event.isString()) {
            event = MAPPER.readTree(event.asText());
        }
        if (!event.isObject()) {
            throw new SerializationException("Expected a JSON event object on topic " + topic);
        }
        return MAPPER.convertValue(event, EVENT_TYPE);
    }
}
