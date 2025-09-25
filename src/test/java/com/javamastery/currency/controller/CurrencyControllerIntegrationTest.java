package com.javamastery.currency.controller;

import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.service.CurrencyService;
import com.javamastery.currency.service.ExchangeRateService;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class CurrencyControllerIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private CurrencyService currencyService;

  @Autowired
  private ExchangeRateService exchangeRateService;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void shouldReturnAllCurrenciesAsJsonWhenGetCurrenciesIsCalled() throws Exception {
    List<Currency> currencies = currencyService.getCurrencies();
    String expectedJson = objectMapper.writeValueAsString(currencies);
    mockMvc.perform(get("/api/v1/currency")
            .contentType(String.valueOf(MediaType.APPLICATION_JSON)))
        .andExpect(status().isOk())
        .andExpect(content().json(expectedJson));
  }

  @Test
  void shouldReturnExpectedExchangeRateWhenGetExchangeRatesIsCalled() throws Exception {
    exchangeRateService.getBestRates();
    ExchangeRate currencies = exchangeRateService.getExchangeRate(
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
  void shouldAddCurrencyWhenValidCurrencyIsProvided() throws Exception {

    try {
      mockMvc.perform(delete("/api/v1/currency")
              .param("currencies", "USD,EUR"))
          .andExpect(status().isOk());
    } catch (Exception ignored) {
      throw new IllegalArgumentException("Currency do not exist");
    }

    mockMvc.perform(post("/api/v1/currency")
            .param("currencies", "USD,EUR"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency/Currencies [USD, EUR] added successfully"));
  }

  @Test
  void shouldDeleteCurrencyWhenValidCurrencyIsProvided() throws Exception {

    try {
      mockMvc.perform(post("/api/v1/currency")
              .param("currencies", "USD,EUR"))
          .andExpect(status().isOk());
    } catch (Exception ignored) {
      throw new IllegalArgumentException("Currency already exist");
    }

    mockMvc.perform(delete("/api/v1/currency")
            .param("currencies", "USD,EUR"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency/Currencies [USD, EUR] deleted successfully"));
  }

  @Test
  void shouldReturnExchangeRateTrendResponseWhenApiIsCalledWithProperFromAndToCurrencyAndPeriod()
      throws Exception {

    ExchangeRateTrendResponse exchangeRateTrendResponse = exchangeRateService.getTrends(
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
