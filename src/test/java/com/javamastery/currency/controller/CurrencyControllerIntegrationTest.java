package com.javamastery.currency.controller;

import com.javamastery.currency.dto.CurrencyResponse;
import com.javamastery.currency.service.CurrencyService;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import static com.javamastery.currency.dto.CurrencyEnum.USD;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@SpringBootTest
@AutoConfigureMockMvc
public class CurrencyControllerIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private CurrencyService currencyService;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void testGetCurrencies() throws Exception {
    Set<CurrencyResponse> currencies = currencyService.getCurrencies();
    String expectedJson = objectMapper.writeValueAsString(currencies);
    mockMvc.perform(get("/api/v1/currency")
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
    String result = currencyService.addCurrency(USD);
    mockMvc.perform(post("/api/v1/currency")
            .param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string(result));
  }

  @Test
  void testUpdateCurrency() throws Exception {
    String result = currencyService.updateCurrency(USD);
    mockMvc.perform(put("/api/v1/currency")
            .param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string(result));
  }

  @Test
  void testDeleteCurrency() throws Exception {
    String result = currencyService.deleteCurrency(USD);
    mockMvc.perform(delete("/api/v1/currency")
            .param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string(result));
  }
}
