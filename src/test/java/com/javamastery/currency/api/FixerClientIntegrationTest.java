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
import com.javamastery.currency.client.FixerApiClient;
import com.javamastery.currency.dto.CurrencyResponse;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;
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
public class FixerClientIntegrationTest {

  @Autowired
  private FixerApiClient fixerApiClient;

  @Container
  private static final WireMockContainer fixerMock = new WireMockContainer("wiremock/wiremock:3.13.1-1")
      .withExposedPorts(8080);

  @DynamicPropertySource
  static void overrideProperties(DynamicPropertyRegistry registry) {
    registry.add("FIXER_API_URL", () -> "http://" + fixerMock.getHost() + ":" + fixerMock.getMappedPort(8080));
    registry.add("FIXER_API_KEY", () -> "dummy-fixer-key");
  }

  @BeforeEach
  void setup() {
    configureFor(fixerMock.getHost(), fixerMock.getMappedPort(8080));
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

    stubFor(get(urlPathEqualTo("/latest"))
        .withQueryParam("access_key", equalTo("dummy-fixer-key"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody(mockedResponse)));

    CurrencyResponse expected = CurrencyResponse.builder()
        .success(true)
        .base(Currency.getInstance("USD"))
        .date(LocalDateTime.of(2025, 9, 9, 0, 0))
        .rates(Map.of(
            Currency.getInstance("GBP"), 0.75,
            Currency.getInstance("EUR"), 0.85
        ))
        .build();

    CurrencyResponse actual = fixerApiClient.getClientResponse().block();

    assertThat(actual).isEqualTo(expected);

    verify(getRequestedFor(urlPathEqualTo("/latest"))
        .withQueryParam("access_key", equalTo("dummy-fixer-key")));
  }

}
