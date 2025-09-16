package com.javamastery.currency.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.javamastery.currency.service.CurrencyService;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CurrencyController.class)
class CurrencyControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CurrencyService currencyService;

  @Test
  void testGetCurrency() throws Exception {
    List<Currency> currencies = new ArrayList<>();
    currencies.add(Currency.getInstance("CAD"));
    currencies.add(Currency.getInstance("CHF"));
    currencies.add(Currency.getInstance("EUR"));
    currencies.add(Currency.getInstance("GBP"));
    currencies.add(Currency.getInstance("USD"));

    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    String jsonResponse = mapper.writeValueAsString(currencies);

    when(currencyService.getCurrencies()).thenReturn(currencies);
    mockMvc.perform(get("/api/v1/currency"))
        .andExpect(status().isOk())
        .andExpect(content().json(jsonResponse));
  }

  @Test
  void testGetCurrencyById() throws Exception {

    when(currencyService.getCurrencyById(5)).thenReturn("Currency with id: 1");

    mockMvc.perform(get("/api/v1/currency/{id}", 5))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency with id: 1"));
  }

  @Test
  void testAddCurrency() throws Exception {
    when(currencyService.addCurrency(Currency.getInstance("USD"))).thenReturn("Currency USD added successfully");

    mockMvc.perform(post("/api/v1/currency").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD added successfully"));
  }

  @Test
  void testUpdateCurrency() throws Exception {
    when(currencyService.updateCurrency(Currency.getInstance("USD"))).thenReturn("Currency USD updated successfully");
    mockMvc.perform(put("/api/v1/currency").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD updated successfully"));
  }

  @Test
  void testDeleteCurrency() throws Exception {
    when(currencyService.deleteCurrency(Currency.getInstance("USD"))).thenReturn("Currency USD deleted successfully");
    mockMvc.perform(delete("/api/v1/currency").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD deleted successfully"));
  }

}
