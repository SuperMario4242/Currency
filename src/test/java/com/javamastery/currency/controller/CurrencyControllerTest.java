package com.javamastery.currency.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.security.SecurityConfiguration;
import com.javamastery.currency.service.CurrencyService;
import com.javamastery.currency.service.CurrencyTrendsService;
import com.javamastery.currency.service.ExchangeRateService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CurrencyController.class)
@Import(SecurityConfiguration.class)
class CurrencyControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private CurrencyService currencyService;

  @MockitoBean
  private ExchangeRateService exchangeRateService;

  @MockitoBean
  private CurrencyTrendsService  currencyTrendsService;

  @Test
  @WithMockUser
  void shouldReturnAllCurrenciesAsJsonWhenGetCurrenciesIsCalled() throws Exception {
    List<Currency> currencies = new ArrayList<>();
    currencies.add(Currency.getInstance("CAD"));
    currencies.add(Currency.getInstance("CHF"));
    currencies.add(Currency.getInstance("EUR"));
    currencies.add(Currency.getInstance("GBP"));
    currencies.add(Currency.getInstance("USD"));

    String jsonResponse = objectMapper.writeValueAsString(currencies);

    when(currencyService.getCurrencies()).thenReturn(currencies);
    mockMvc.perform(get("/api/v1/currency"))
        .andExpect(status().isOk())
        .andExpect(content().json(jsonResponse));
  }

  @Test
  @WithMockUser(username = "user", roles = {"ADMIN"})
  void shouldAddCurrencyWhenValidCurrencyIsProvided() throws Exception {

    List<Currency> currencies = List.of(
        Currency.getInstance("USD"),
        Currency.getInstance("EUR")
    );

    when(currencyService.addCurrencies(currencies)).thenReturn(
        true);
    mockMvc.perform(post("/api/v1/currency")
            .param("currencies", "USD,EUR"))
        .andExpect(status().isCreated());
  }

  @Test
  @WithMockUser(username = "user", roles = {"ADMIN"})
  void shouldDeleteCurrencyWhenValidCurrencyIsProvided() throws Exception {
    List<Currency> currencies = List.of(
        Currency.getInstance("USD"),
        Currency.getInstance("EUR")
    );
    when(currencyService.deleteCurrencies(currencies)).thenReturn(
        true);
    mockMvc.perform(delete("/api/v1/currency").param("currencies", "USD,EUR"))
        .andExpect(status().isNoContent())
        .andExpect(content().string(String.valueOf(true)));
  }

  @Test
  @WithMockUser
  void shouldReturnExchangeRateWhenApiIsCalledWithProperFromAndToCurrencyAndAmount()
      throws Exception {
    ExchangeRate rate = ExchangeRate.builder()
        .amount(BigDecimal.valueOf(100))
        .toCurrency(Currency.getInstance("USD"))
        .fromCurrency(Currency.getInstance("EUR"))
        .rate(BigDecimal.valueOf(101))
        .build();

    when(exchangeRateService.getExchangeRate(
        BigDecimal.valueOf(100),
        Currency.getInstance("USD"),
        Currency.getInstance("EUR")))
        .thenReturn(Optional.ofNullable(rate));

    String jsonResponse = objectMapper.writeValueAsString(rate);

    mockMvc.perform(get("/api/v1/currency/exchange-rates")
            .param("amount", "100")
            .param("fromCurrency", "USD")
            .param("toCurrency", "EUR"))
        .andExpect(status().isOk())
        .andExpect(content().json(jsonResponse));
  }

  @Test
  @WithMockUser(username = "admin", roles = {"ADMIN"})
  void shouldCallServiceWhenRefreshingCurrencies() throws Exception {

    when(exchangeRateService.fetchBestRates()).thenReturn(true);
    mockMvc.perform(post("/api/v1/currency/refresh"))
        .andExpect(status().isOk());
    verify(exchangeRateService).fetchBestRates();
  }

  @Test
  @WithMockUser(username = "user", roles = {"ADMIN","PREMIUM_USER"})
  void shouldReturnExchangeRateTrendResponseWhenApiIsCalledWithProperFromAndToCurrencyAndPeriod()
      throws Exception {

    ExchangeRateTrendResponse exchangeRateTrendResponse = ExchangeRateTrendResponse.builder()
        .fromCurrency(Currency.getInstance("USD"))
        .toCurrency(Currency.getInstance("EUR"))
        .period("12H")
        .trendRatePercentage(BigDecimal.valueOf(1))
        .build();

    when(currencyTrendsService.getTrends(Currency.getInstance("USD"),
        Currency.getInstance("EUR"), "12H")).thenReturn(
        Optional.ofNullable(exchangeRateTrendResponse));
    String jsonResponse = objectMapper.writeValueAsString(exchangeRateTrendResponse);

    mockMvc.perform(get("/api/v1/currency/trends")
            .param("fromCurrency", "USD")
            .param("toCurrency", "EUR")
            .param("period", "12H"))
        .andExpect(status().isOk())
        .andExpect(content().json(jsonResponse));

  }

}
