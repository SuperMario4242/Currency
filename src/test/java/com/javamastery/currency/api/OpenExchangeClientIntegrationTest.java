package com.javamastery.currency.api;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.javamastery.currency.client.OpenExchangeClient;
import com.javamastery.currency.dto.CurrencyResponse;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.wiremock.integrations.testcontainers.WireMockContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Slf4j
public class OpenExchangeClientIntegrationTest {

  @Autowired
  private OpenExchangeClient openExchangeClient;

  @Container
  private static final WireMockContainer openExchangeMock = new WireMockContainer("wiremock/wiremock:3.13.1-1")
      .withExposedPorts(8080);

  @DynamicPropertySource
  static void overrideProperties(DynamicPropertyRegistry registry) {
    registry.add("OPEN_EXCHANGE_RATES_URL",
        () -> "http://" + openExchangeMock.getHost() + ":" + openExchangeMock.getMappedPort(8080));
    registry.add("OPEN_EXCHANGE_RATES_API_KEY", () -> "dummy-open-key");
  }

  @BeforeEach
  void setup() {
    configureFor(openExchangeMock.getHost(), openExchangeMock.getMappedPort(8080));
    openExchangeMock.withCommand("--verbose");
  }
  @Test
  void testGetCurrency() {
    String mockedResponse = """
      {
         "success": true,
         "base": "USD",
         "date": "2025-09-09",
         "rates": {
            "GBP": 0.75,
            "EUR": 0.85
        }
      }
      """;

    stubFor(get(urlPathEqualTo("/latest.json"))
        .withQueryParam("app_id", equalTo("dummy-open-key"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody(mockedResponse)));

    CurrencyResponse expected = CurrencyResponse.builder()
        .success(true)
        .base(Currency.getInstance("USD"))
        .date(LocalDateTime.of(2025, 9, 9, 0, 0))
        .rates(Map.of(
            Currency.getInstance("EUR"), 0.85,
            Currency.getInstance("GBP"), 0.75
        ))
        .build();

    CurrencyResponse actual = openExchangeClient.getClientResponse().block();

    Assertions.assertNotNull(actual);
    assertThat(actual).isEqualTo(expected);
    assertThat(actual.success()).isTrue();
    assertThat(actual.base()).isEqualTo(Currency.getInstance("USD"));

    verify(getRequestedFor(urlPathEqualTo("/latest.json"))
        .withQueryParam("app_id", equalTo("dummy-open-key")));
  }
}
