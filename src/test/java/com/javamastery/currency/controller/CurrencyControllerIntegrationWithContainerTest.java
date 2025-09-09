package com.javamastery.currency.controller;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.putRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.javamastery.currency.dto.CurrencyEnum.CAD;
import static com.javamastery.currency.dto.CurrencyEnum.CHF;
import static com.javamastery.currency.dto.CurrencyEnum.EUR;
import static com.javamastery.currency.dto.CurrencyEnum.GBP;
import static com.javamastery.currency.dto.CurrencyEnum.USD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.slf4j.LoggerFactory.getLogger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javamastery.currency.dto.CurrencyEnum;
import com.javamastery.currency.dto.CurrencyResponse;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.containers.output.Slf4jLogConsumer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.wiremock.integrations.testcontainers.WireMockContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@RequiredArgsConstructor
public class CurrencyControllerIntegrationWithContainerTest {

  @Autowired
  private ObjectMapper objectMapper;

  private HttpClient httpClient;
  private String baseUrl;

  @Container
  private static final WireMockContainer wireMockContainer = new WireMockContainer(DockerImageName.parse("wiremock/wiremock:3.13.1-1"))
      .withLogConsumer(new Slf4jLogConsumer(getLogger("WireMock")))
      .withExposedPorts(8080);

  @BeforeEach
  public void setup() {
    configureFor(wireMockContainer.getHost(), wireMockContainer.getMappedPort(8080));
    baseUrl = "http://" + wireMockContainer.getHost() + ":" + wireMockContainer.getMappedPort(8080);
    httpClient = HttpClient.newHttpClient();
  }

  @Test
  void testGetCurrencies() throws Exception {
    EnumMap<CurrencyEnum, Double> rates = new EnumMap<>(CurrencyEnum.class);
    rates.put(CAD, 1.260046);
    rates.put(CHF, 0.933058);
    rates.put(EUR, 0.806942);
    rates.put(GBP, 0.719154);

    CurrencyResponse response = CurrencyResponse.builder()
        .success(true)
        .base(USD)
        .date(LocalDateTime.of(2025, 9, 5, 14, 30, 45))
        .rates(rates)
        .build();

    Set<CurrencyResponse> currencies = Set.of(response);
    stubFor(get(urlPathEqualTo("/api/v1/currency"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "text/plain")
            .withBody(objectMapper.writeValueAsString(currencies))));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/api/v1/currency"))
        .GET()
        .build();
    HttpResponse<String> httpResponse = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    assertEquals(200, httpResponse.statusCode());
    CurrencyResponse[] currenciesResponse = objectMapper.readValue(httpResponse.body(), CurrencyResponse[].class);
    assertNotNull(currencies);
    assertEquals(1, currenciesResponse.length);

    CurrencyResponse currencyResponse = currenciesResponse[0];
    assertTrue(currencyResponse.success());
    assertEquals(USD, currencyResponse.base());
    assertEquals(LocalDateTime.of(2025, 9, 5, 14, 30, 45), currencyResponse.date());
    assertEquals(rates, currencyResponse.rates());

    verify(getRequestedFor(urlEqualTo("/api/v1/currency")));
  }

  @Test
  void testGetCurrencyById() throws Exception {
    stubFor(get(urlPathEqualTo("/api/v1/currency/1"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "text/plain")
            .withBody("Currency with id: 1")));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/api/v1/currency/1"))
        .GET()
        .build();
    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    assertEquals(200, response.statusCode());
    assertEquals("Currency with id: 1", response.body());

    verify(getRequestedFor(urlEqualTo("/api/v1/currency/1")));
  }

  @Test
  void testDeleteCurrency() throws Exception {
    stubFor(delete(urlPathEqualTo("/api/v1/currency"))
        .withQueryParam("currency", equalTo("USD"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "text/plain")
            .withBody("Currency USD deleted successfully")));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/api/v1/currency?currency=USD"))
        .DELETE()
        .build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    assertEquals(200, response.statusCode());
    assertEquals("Currency USD deleted successfully", response.body());

    verify(deleteRequestedFor(urlPathEqualTo("/api/v1/currency"))
        .withQueryParam("currency", equalTo("USD")));

  }

  @Test
  void testAddCurrency() throws Exception {
    stubFor(post(urlPathEqualTo("/api/v1/currency"))
        .withQueryParam("currency", equalTo("USD"))
        .willReturn(aResponse()
            .withStatus(201)
            .withHeader("Content-Type", "text/plain")
            .withBody("Currency USD added successfully")));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/api/v1/currency?currency=USD"))
        .POST(HttpRequest.BodyPublishers.noBody())
        .build();
    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    assertEquals(201, response.statusCode());
    assertEquals("Currency USD added successfully", response.body());

    verify(postRequestedFor(urlPathEqualTo("/api/v1/currency"))
        .withQueryParam("currency", equalTo("USD")));
  }


  @Test
  void testUpdateCurrency() throws Exception {
    stubFor(put(urlPathEqualTo("/api/v1/currency"))
        .withQueryParam("currency", equalTo("USD"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "text/plain")
            .withBody("Currency USD updated successfully")));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/api/v1/currency?currency=USD"))
        .PUT(HttpRequest.BodyPublishers.noBody())
        .build();
    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    assertEquals(200, response.statusCode());
    assertEquals("Currency USD updated successfully", response.body());

    verify(putRequestedFor(urlPathEqualTo("/api/v1/currency"))
        .withQueryParam("currency", equalTo("USD")));
  }
}
