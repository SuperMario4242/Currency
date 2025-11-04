package com.javamastery.currency.client;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.adapter.OpenExchangeResponseAdapter;
import com.javamastery.currency.dto.OpenExchangeClientResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.TimeZone;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.wiremock.integrations.testcontainers.WireMockContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Slf4j
@ActiveProfiles("test")
class OpenExchangeClientIntegrationTest {

  @Autowired
  private OpenExchangeClient openExchangeClient;

  @Container
  private static final WireMockContainer openExchangeMock = new WireMockContainer(
      "wiremock/wiremock:3.13.1-1")
      .withExposedPorts(8080);

  @DynamicPropertySource
  static void overrideProperties(DynamicPropertyRegistry registry) {
    registry.add("OPEN_EXCHANGE_RATES_URL",
        () -> "http://" + openExchangeMock.getHost() + ":" + openExchangeMock.getMappedPort(8080));
    registry.add("OPEN_EXCHANGE_RATES_API_KEY", () -> "dummy-open-key");
  }

  @BeforeAll
  static void setTimezone() {
    TimeZone.setDefault(TimeZone.getTimeZone("Europe/Kyiv"));
  }

  @BeforeEach
  void setup() {
    configureFor(openExchangeMock.getHost(), openExchangeMock.getMappedPort(8080));
    openExchangeMock.withCommand("--verbose");
  }

  @Test
  void shouldReturnExpectedResponseWhenApiReturnsValidJson() throws IOException {
    String mockedResponse = Files.readString(
        Paths.get("src/test/resources/mock_responses/open-exchange-api.json")
    );

    stubFor(get(urlPathEqualTo("/latest.json"))
        .withQueryParam("app_id", equalTo("dummy-open-key"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody(mockedResponse)));

    OpenExchangeClientResponse expected = OpenExchangeClientResponse.builder()
        .base("USD")
        .timestamp(0)
        .rates(Map.of(
            "GBP", new BigDecimal("0.75"),
            "EUR", new BigDecimal("0.85")
        ))
        .build();

    CurrencyResponseAdapter actual = openExchangeClient.getClientResponse().orElse(null);
    assertThat(actual).isEqualTo(new OpenExchangeResponseAdapter(expected));

    Assertions.assertNotNull(actual);

    verify(getRequestedFor(urlPathEqualTo("/latest.json"))
        .withQueryParam("app_id", equalTo("dummy-open-key")));
  }
}
