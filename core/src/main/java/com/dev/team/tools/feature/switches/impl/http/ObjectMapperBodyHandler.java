package com.dev.team.tools.feature.switches.impl.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ObjectMapperBodyHandler {

    public static <T> HttpResponse.BodyHandler<T> of(final JavaType type, final ObjectMapper mapper) {
        return responseInfo ->
                HttpResponse.BodySubscribers.mapping(
                        HttpResponse.BodyHandlers.ofByteArray().apply(responseInfo),
                        bytes -> {
                            try {
                                return mapper.readValue(bytes, type);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                );
    }

}
