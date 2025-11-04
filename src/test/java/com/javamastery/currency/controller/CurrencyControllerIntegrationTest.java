package com.javamastery.currency.controller;

import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.security.SecurityConfiguration;
import com.javamastery.currency.service.CurrencyService;
import com.javamastery.currency.service.CurrencyTrendsService;
import com.javamastery.currency.service.ExchangeRateService;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@Transactional
@Import(SecurityConfiguration.class)
@ActiveProfiles("test")
class CurrencyControllerIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private CurrencyService currencyService;

  @Autowired
  private ExchangeRateService exchangeRateService;

  @Autowired
  private CurrencyTrendsService currencyTrendsService;

  @Autowired
  private ObjectMapper objectMapper;

  @BeforeAll
  static void setUpTrustStore() {
    System.setProperty("javax.net.ssl.trustStore", "src/main/resources/certs/truststore.jks");
    System.setProperty("javax.net.ssl.trustStorePassword", "changeit");
  }

  @Test
  @WithMockUser
  void shouldReturnAllCurrenciesAsJsonWhenGetCurrenciesIsCalled() throws Exception {
    Currency usd = Currency.getInstance("USD");
    Currency eur = Currency.getInstance("EUR");
    currencyService.addCurrencies(List.of(usd, eur));

    List<Currency> currencies = currencyService.getCurrencies();
    String expectedJson = objectMapper.writeValueAsString(currencies);
    mockMvc.perform(get("/api/v1/currency")
            .contentType(String.valueOf(MediaType.APPLICATION_JSON)))
        .andExpect(status().isOk())
        .andExpect(content().json(expectedJson));
  }

  @Test
  @WithMockUser
  void shouldReturnExpectedExchangeRateWhenGetExchangeRatesIsCalled() throws Exception {
    Currency usd = Currency.getInstance("USD");
    Currency eur = Currency.getInstance("EUR");
    currencyService.addCurrencies(List.of(usd, eur));
    exchangeRateService.fetchBestRates();
    Optional<ExchangeRate> currencies = exchangeRateService.getExchangeRate(
        BigDecimal.valueOf(100),
        Currency.getInstance("USD"),
        Currency.getInstance("EUR"));

    String expectedJson = objectMapper.writeValueAsString(currencies);
    mockMvc.perform(
            get("/api/v1/currency/exchange-rates?amount=100&fromCurrency=USD&toCurrency=EUR")
                .contentType(String.valueOf(MediaType.APPLICATION_JSON)))
        .andExpect(status().isOk())
        .andExpect(content().json(expectedJson));
  }

  @Test
  @WithMockUser(username = "user", roles = {"ADMIN"})
  void shouldAddCurrencyWhenValidCurrencyIsProvided() throws Exception {
    currencyService.deleteAllCurrencies();
    mockMvc.perform(post("/api/v1/currency")
            .param("currencies", "USD,EUR"))
        .andExpect(status().isCreated());
  }

  @Test
  @WithMockUser(username = "user", roles = {"ADMIN"})
  void shouldFailWhenCurrencyAlreadyExists() throws Exception {
    currencyService.addCurrencies(List.of(Currency.getInstance("USD")));
    mockMvc.perform(post("/api/v1/currency")
            .param("currencies", "USD"))
        .andExpect(status().isConflict());
  }

  @Test
  @WithMockUser(username = "user", roles = {"ADMIN"})
  void shouldAddCurrencyAndDeleteCurrencyWhenValidCurrencyIsProvided() throws Exception {
    Currency usd = Currency.getInstance("USD");
    Currency eur = Currency.getInstance("EUR");
    currencyService.addCurrencies(List.of(usd, eur));
    mockMvc.perform(delete("/api/v1/currency")
            .param("currencies", "USD,EUR"))
        .andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(username = "user", roles = {"ADMIN","PREMIUM_USER"})
  void shouldReturnExchangeRateTrendResponseWhenApiIsCalledWithProperFromAndToCurrencyAndPeriod()
      throws Exception {

    Currency usd = Currency.getInstance("USD");
    Currency eur = Currency.getInstance("EUR");
    currencyService.addCurrencies(List.of(usd, eur));
    exchangeRateService.fetchBestRates();
    Optional<ExchangeRateTrendResponse> exchangeRateTrendResponse = currencyTrendsService.getTrends(
        Currency.getInstance("USD"),
        Currency.getInstance("EUR"), "12H");

    String jsonResponse = objectMapper.writeValueAsString(exchangeRateTrendResponse);

    mockMvc.perform(get("/api/v1/currency/trends")
            .param("fromCurrency", "USD")
            .param("toCurrency", "EUR")
            .param("period", "12H"))
        .andExpect(status().isOk())
        .andExpect(content().json(jsonResponse));
  }
}
