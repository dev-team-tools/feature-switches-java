package com.dev.team.tools.feature.switches.impl;

import com.dev.team.tools.feature.switches.FeatureSwitch;
import com.dev.team.tools.feature.switches.FeatureSwitchContext;
import com.dev.team.tools.feature.switches.FeatureSwitchManager;
import com.dev.team.tools.feature.switches.impl.http.ObjectMapperBodyHandler;
import com.dev.team.tools.feature.switches.impl.http.ObjectMapperPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;
import java.util.Set;

public class FeatureSwitchManagerImpl implements FeatureSwitchManager {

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
    public Set<FeatureSwitch> getSwitches() {
        var authValue = String.format("Bearer %s", this.secretToken);
        var fullUrl = String.format("%s/%s", this.baseUri, this.environment);
        var fullUri = URI.create(fullUrl);
        var request = HttpRequest.newBuilder()
                .GET()
                .uri(fullUri)
                .header("Authorization", authValue)
                .header("User-Agent", "dev-team-tools-fs-java/0.0.1")
                .build();
        try {
            var featureSwitchType = this.objectMapper
                    .getTypeFactory()
                    .constructCollectionType(Set.class, FeatureSwitch.class);

            HttpResponse<Set<FeatureSwitch>> result =
                    this.httpClient.send(request, ObjectMapperBodyHandler.of(featureSwitchType, this.objectMapper));
            return result.body();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Set<FeatureSwitch> getSwitches(FeatureSwitchContext context) {
        var authValue = String.format("Bearer %s", this.secretToken);
        var fullUrl = String.format("%s/%s", this.baseUri, this.environment);
        var fullUri = URI.create(fullUrl);
        var request = HttpRequest.newBuilder()
                .POST(ObjectMapperPublisher.ofJson(context, this.objectMapper))
                .uri(fullUri)
                .header("Authorization", authValue)
                .header("User-Agent", "dev-team-tools-fs-java/0.0.1")
                .build();
        try {
            var featureSwitchType = this.objectMapper
                    .getTypeFactory()
                    .constructCollectionType(Set.class, FeatureSwitch.class);

            HttpResponse<Set<FeatureSwitch>> result =
                    this.httpClient.send(request, ObjectMapperBodyHandler.of(featureSwitchType, this.objectMapper));
            return result.body();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<FeatureSwitch> getSwitch(final String name) {

        var authValue = String.format("Bearer %s", this.secretToken);
        var fullUrl = String.format("%s/%s/%s", this.baseUri, this.environment, name);
        var fullUri = URI.create(fullUrl);
        var builder = HttpRequest.newBuilder()
                .uri(fullUri);

        addStandardHeader(builder);
        return handleSingleSwitchRequest(builder.build());
    }

    @Override
    public Optional<FeatureSwitch> getSwitch(final String name, final FeatureSwitchContext context) {

        var fullUrl = String.format("%s/%s/%s", this.baseUri, this.environment, name);
        var fullUri = URI.create(fullUrl);
        var builder = HttpRequest.newBuilder()
                .uri(fullUri)
                .POST(ObjectMapperPublisher.ofJson(context, this.objectMapper));

        addStandardHeader(builder);

        return handleSingleSwitchRequest(builder.build());
    }

    private void addStandardHeader(final HttpRequest.Builder builder) {

        var authValue = String.format("Bearer %s", this.secretToken);
        var userAgent = "dev-team-tools-fs-java/0.0.1";

        builder.setHeader("Authorization", authValue);
        builder.setHeader("User-Agent", userAgent);
    }

    private Optional<FeatureSwitch> handleSingleSwitchRequest(final HttpRequest request) {

        try {
            HttpResponse<String> result =
                    this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (result.statusCode() == 200) {
                return Optional.of(this.objectMapper.readValue(result.body(), FeatureSwitch.class));
            } else {
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
