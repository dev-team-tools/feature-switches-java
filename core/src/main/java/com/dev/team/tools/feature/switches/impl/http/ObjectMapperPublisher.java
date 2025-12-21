package com.dev.team.tools.feature.switches.impl.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.http.HttpRequest;

public class ObjectMapperPublisher {

    public static <T> HttpRequest.BodyPublisher ofJson(final T value, final ObjectMapper mapper) {
        try {
            byte[] json = mapper.writeValueAsBytes(value);
            return HttpRequest.BodyPublishers.ofByteArray(json);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize request body to JSON", e);
        }
    }
}
