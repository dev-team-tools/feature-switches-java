package com.dev.team.tools.feature.switches.impl;

import com.dev.team.tools.feature.switches.ContextValue;
import com.dev.team.tools.feature.switches.FeatureSwitch;
import com.dev.team.tools.feature.switches.FeatureSwitchContext;
import com.dev.team.tools.feature.switches.FeatureSwitchManager;
import com.dev.team.tools.feature.switches.exception.FeatureSwitchManagerException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.notFound;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static org.assertj.core.api.Assertions.assertThat;

@WireMockTest
class FeatureSwitchManagerImplTest {

    private static final String ENVIRONMENT = "stage";
    private final HttpClient httpClient = HttpClient.newBuilder().build();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private FeatureSwitchManager featureSwitchManager;

    @BeforeEach
    void init(WireMockRuntimeInfo wmRuntimeInfo) {
        System.out.println(wmRuntimeInfo);

        this.featureSwitchManager = new FeatureSwitchManagerImpl(this.httpClient,
                URI.create(wmRuntimeInfo.getHttpBaseUrl()),
                "some-secret-token",
                ENVIRONMENT,
                this.objectMapper);
    }

    @Test
    void shouldGetSwitchesByEnvironment() throws FeatureSwitchManagerException {

        stubFor(get(String.format("/%s", ENVIRONMENT))
                .withHeader("Authorization", equalTo("Bearer some-secret-token"))
                .withHeader("User-Agent", equalTo("dev-team-tools-fs-java/0.0.1"))
                .willReturn(okJson("""
                        [
                          {
                            "key": "exampleSwitch",
                            "value": false
                          },
                          {
                            "key": "pokedexEnabled",
                            "value": true
                          }
                        ]""")));

        var result = this.featureSwitchManager.getSwitches();

        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyInAnyOrder(new FeatureSwitch("exampleSwitch", false), new FeatureSwitch("pokedexEnabled", true));
    }

    @Test
    void shouldGetSwitchesByEnvironmentWithContext() throws FeatureSwitchManagerException {

        stubFor(post(String.format("/%s", ENVIRONMENT))
                .withHeader("Authorization", equalTo("Bearer some-secret-token"))
                .withHeader("User-Agent", equalTo("dev-team-tools-fs-java/0.0.1"))
                .withRequestBody(equalToJson("""
                        {
                            "userId": "some-user-id",
                            "userName": "Some user name",
                            "context": [
                                {
                                    "key": "companyId",
                                    "value": "some-company-id"
                                }
                            ]
                        }"""))
                .willReturn(okJson("""
                        [
                          {
                            "key": "exampleSwitch",
                            "value": true
                          },
                          {
                            "key": "pokedexEnabled",
                            "value": true
                          }
                        ]""")));

        var context = FeatureSwitchContext.builder("some-user-id", "Some user name")
                .addContextValue(new ContextValue("companyId", "some-company-id"))
                .build();
        var result = this.featureSwitchManager.getSwitches(context);

        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyInAnyOrder(new FeatureSwitch("exampleSwitch", true),
                new FeatureSwitch("pokedexEnabled", true));
    }

    @Test
    void shouldGetFeatureSwitchByName() throws FeatureSwitchManagerException {
        var switchName = "someSwitchName";
        stubFor(get(String.format("/%s/%s", ENVIRONMENT, switchName))
                .withHeader("Authorization", equalTo("Bearer some-secret-token"))
                .withHeader("User-Agent", equalTo("dev-team-tools-fs-java/0.0.1"))
                .willReturn(okJson("""
                         {
                           "key": "someSwitchName",
                           "value": false
                         }
                        """)));

        var result = this.featureSwitchManager.getSwitch(switchName);

        assertThat(result).isPresent()
                .contains(new FeatureSwitch(switchName, false));
    }

    @Test
    void shouldGetOptionalEmptyWhenSwitchDoesNotExist() throws FeatureSwitchManagerException {
        var switchName = "someSwitchName";
        stubFor(get(String.format("/%s/%s", ENVIRONMENT, switchName))
                .withHeader("Authorization", equalTo("Bearer some-secret-token"))
                .withHeader("User-Agent", equalTo("dev-team-tools-fs-java/0.0.1"))
                .willReturn(notFound()));

        var result = this.featureSwitchManager.getSwitch(switchName);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldGetFeatureSwitchByNameAndContext() throws FeatureSwitchManagerException {

        var switchName = "someSwitchName";
        stubFor(post(String.format("/%s/%s", ENVIRONMENT, switchName))
                .withHeader("Authorization", equalTo("Bearer some-secret-token"))
                .withHeader("User-Agent", equalTo("dev-team-tools-fs-java/0.0.1"))
                .withRequestBody(equalToJson("""
                        {
                            "userId": "some-user-id",
                            "userName": "Some user name",
                            "context": [
                                {
                                    "key": "companyId",
                                    "value": "some-company-id"
                                }
                            ]
                        }"""))
                .willReturn(okJson("""
                         {
                           "key": "someSwitchName",
                           "value": false
                         }
                        """)));

        var context = FeatureSwitchContext.builder("some-user-id", "Some user name")
                .addContextValue(new ContextValue("companyId", "some-company-id"))
                .build();
        var result = this.featureSwitchManager.getSwitch(switchName, context);

        assertThat(result).isPresent()
                .contains(new FeatureSwitch(switchName, false));
    }

    @Test
    void shouldGetOptionalEmptyWhenSwitchDoesNotExistWithContext() throws FeatureSwitchManagerException {

        var switchName = "someSwitchName";
        stubFor(post(String.format("/%s/%s", ENVIRONMENT, switchName))
                .withHeader("Authorization", equalTo("Bearer some-secret-token"))
                .withHeader("User-Agent", equalTo("dev-team-tools-fs-java/0.0.1"))
                .withRequestBody(equalToJson("""
                        {
                            "userId": "some-user-id",
                            "userName": "Some user name",
                            "context": [
                                {
                                    "key": "companyId",
                                    "value": "some-company-id"
                                }
                            ]
                        }"""))
                .willReturn(notFound()));

        var context = FeatureSwitchContext.builder("some-user-id", "Some user name")
                .addContextValue(new ContextValue("companyId", "some-company-id"))
                .build();
        var result = this.featureSwitchManager.getSwitch(switchName, context);

        assertThat(result).isEmpty();
    }

}