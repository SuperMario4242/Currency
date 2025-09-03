package com.javamastery.currency.controller;

import com.javamastery.currency.dto.CurrencyResponse;
import com.javamastery.currency.service.CurrencyService;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CurrencyController.class)
public class CurrencyControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CurrencyService currencyService;

  @Test
  void testGetCurrency() throws Exception {
    CurrencyResponse response = CurrencyResponse.builder()
        .status(true)
        .timestamps(System.currentTimeMillis() / 1000)
        .base("USD")
        .date(LocalDate.now())
        .rates(Map.of(
            "CAD", 1.260046,
            "CHF", 0.933058,
            "EUR", 0.806942,
            "GBP", 0.719154
        ))
        .build();

    when(currencyService.getCurrencies()).thenReturn(response);
    mockMvc.perform(get("/api/v1/currency"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.base").value("USD"))
        .andExpect(jsonPath("$.date").value(LocalDate.now().toString()))
        .andExpect(jsonPath("$.rates.CAD").value(1.260046))
        .andExpect(jsonPath("$.rates.CHF").value(0.933058))
        .andExpect(jsonPath("$.rates.EUR").value(0.806942))
        .andExpect(jsonPath("$.rates.GBP").value(0.719154));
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
    when(currencyService.addCurrency("USD")).thenReturn("Currency USD added successfully");

    mockMvc.perform(post("/api/v1/currency/add").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD added successfully"));
  }

  @Test
  void testUpdateCurrency() throws Exception {
    when(currencyService.updateCurrency("USD")).thenReturn("Currency USD updated successfully");
    mockMvc.perform(put("/api/v1/currency/update").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD updated successfully"));
  }

  @Test
  void testDeleteCurrency() throws Exception {
    when(currencyService.deleteCurrency("USD")).thenReturn("Currency USD deleted successfully");
    mockMvc.perform(delete("/api/v1/currency/delete").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD deleted successfully"));
  }

}
