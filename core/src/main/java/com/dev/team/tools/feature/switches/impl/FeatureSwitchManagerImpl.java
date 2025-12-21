package com.dev.team.tools.feature.switches.impl;

import com.dev.team.tools.feature.switches.FeatureSwitch;
import com.dev.team.tools.feature.switches.FeatureSwitchContext;
import com.dev.team.tools.feature.switches.FeatureSwitchManager;
import com.dev.team.tools.feature.switches.exception.FeatureSwitchManagerException;
import com.dev.team.tools.feature.switches.impl.http.ObjectMapperPublisher;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

public class FeatureSwitchManagerImpl implements FeatureSwitchManager {

    private static final Logger log = LoggerFactory.getLogger(FeatureSwitchManagerImpl.class);

    private final HttpClient httpClient;
    private final URI baseUri;
    private final String secretToken;
    private final String environment;
    private final ObjectMapper objectMapper;

    public FeatureSwitchManagerImpl(HttpClient httpClient,
                                    URI baseUri,
                                    String secretToken,
                                    String environment,
                                    ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.baseUri = baseUri;
        this.secretToken = secretToken;
        this.environment = environment;
        this.objectMapper = objectMapper;
    }

    @Override
    public Set<FeatureSwitch> getSwitches() throws FeatureSwitchManagerException {
        var fullUrl = String.format("%s/%s", this.baseUri, this.environment);
        var fullUri = URI.create(fullUrl);
        var builder = HttpRequest.newBuilder()
                .GET()
                .uri(fullUri);

        this.addStandardHeader(builder);

        var request = builder.build();

        var featureSwitchType = this.objectMapper
                .getTypeFactory()
                .constructCollectionType(Set.class, FeatureSwitch.class);
        Optional<Set<FeatureSwitch>> resultOpt = this.handleRequest(request, featureSwitchType);

        return resultOpt
                .orElse(Collections.emptySet());
    }

    @Override
    public Set<FeatureSwitch> getSwitches(FeatureSwitchContext context) throws FeatureSwitchManagerException {
        var fullUrl = String.format("%s/%s", this.baseUri, this.environment);
        var fullUri = URI.create(fullUrl);
        var builder = HttpRequest.newBuilder()
                .POST(ObjectMapperPublisher.ofJson(context, this.objectMapper))
                .uri(fullUri);

        this.addStandardHeader(builder);
        var request = builder.build();

        var featureSwitchType = this.objectMapper
                .getTypeFactory()
                .constructCollectionType(Set.class, FeatureSwitch.class);
        Optional<Set<FeatureSwitch>> resultOpt = this.handleRequest(request, featureSwitchType);

        return resultOpt
                .orElse(Collections.emptySet());
    }

    @Override
    public Optional<FeatureSwitch> getSwitch(final String name) throws FeatureSwitchManagerException {

        var authValue = String.format("Bearer %s", this.secretToken);
        var fullUrl = String.format("%s/%s/%s", this.baseUri, this.environment, name);
        var fullUri = URI.create(fullUrl);
        var builder = HttpRequest.newBuilder()
                .uri(fullUri);

        addStandardHeader(builder);
        var featureSwitchType = this.objectMapper
                .getTypeFactory()
                .constructType(FeatureSwitch.class);

        return handleRequest(builder.build(), featureSwitchType);
    }

    @Override
    public Optional<FeatureSwitch> getSwitch(final String name, final FeatureSwitchContext context) throws FeatureSwitchManagerException {

        var fullUrl = String.format("%s/%s/%s", this.baseUri, this.environment, name);
        var fullUri = URI.create(fullUrl);
        var builder = HttpRequest.newBuilder()
                .uri(fullUri)
                .POST(ObjectMapperPublisher.ofJson(context, this.objectMapper));

        addStandardHeader(builder);

        var featureSwitchType = this.objectMapper
                .getTypeFactory()
                .constructType(FeatureSwitch.class);

        return handleRequest(builder.build(), featureSwitchType);
    }

    private void addStandardHeader(final HttpRequest.Builder builder) {

        var authValue = String.format("Bearer %s", this.secretToken);
        var userAgent = "dev-team-tools-fs-java/0.0.1";

        builder.setHeader("Authorization", authValue);
        builder.setHeader("User-Agent", userAgent);
    }

    private <T> Optional<T> handleRequest(final HttpRequest request, JavaType clazz) throws FeatureSwitchManagerException {
        try {
            log.debug("Getting a single feature switch - {}", request.uri());
            HttpResponse<String> result =
                    this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            log.debug("Http status code returned - {}", result.statusCode());
            if (result.statusCode() == 200) {

                return Optional.of(this.objectMapper.readValue(result.body(), clazz));
            } else if (result.statusCode() == 404) {
                return Optional.empty();
            } else {
                var message = String.format("Unexpected status code (%s) returned when fetching a feature switch", result.statusCode());
                throw new FeatureSwitchManagerException(message);
            }
        } catch (IOException | InterruptedException ex) {
            log.error("An unexpected error occurred while fetching a feature switch", ex);
            throw new FeatureSwitchManagerException("An unexpected error occurred while fetching a feature switch", ex);
        }
    }

}
