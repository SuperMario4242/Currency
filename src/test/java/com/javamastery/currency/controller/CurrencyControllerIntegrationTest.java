package com.javamastery.currency.controller;

import com.javamastery.currency.dto.ExchangeRate;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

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
  void testGetCurrencies() throws Exception {
    List<Currency> currencies = currencyService.getCurrencies();
    String expectedJson = objectMapper.writeValueAsString(currencies);
    mockMvc.perform(get("/api/v1/currency")
            .contentType(String.valueOf(MediaType.APPLICATION_JSON)))
        .andExpect(status().isOk())
        .andExpect(content().json(expectedJson));
  }

  @Test
  void getExchangeRates() throws Exception {
    exchangeRateService.getBestRates();
    ExchangeRate currencies = exchangeRateService.getExchangeRate(
        BigDecimal.valueOf(100),
        Currency.getInstance("USD"),
        Currency.getInstance("EUR"));

    String expectedJson = objectMapper.writeValueAsString(currencies);
    mockMvc.perform(get("/api/v1/currency/exchange-rates?amount=100&fromCurrency=USD&toCurrency=EUR")
            .contentType(String.valueOf(MediaType.APPLICATION_JSON)))
        .andExpect(status().isOk())
        .andExpect(content().json(expectedJson));
  }

  @Test
  void testGetCurrencyById() throws Exception {
    String result = currencyService.getCurrencyById(1);
    mockMvc.perform(get("/api/v1/currency/{id}", 1))
        .andExpect(status().isOk())
        .andExpect(content().string(result));
  }

  @Test
  void testAddCurrency() throws Exception {
    String result = currencyService.addCurrency(Currency.getInstance("USD"));
    mockMvc.perform(post("/api/v1/currency")
            .param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string(result));
  }

  @Test
  void testUpdateCurrency() throws Exception {
    String result = currencyService.updateCurrency(Currency.getInstance("USD"));
    mockMvc.perform(put("/api/v1/currency")
            .param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string(result));
  }

  @Test
  void testDeleteCurrency() throws Exception {
    String result = currencyService.deleteCurrency(Currency.getInstance("USD"));
    mockMvc.perform(delete("/api/v1/currency")
            .param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string(result));
  }
}
