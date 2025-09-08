package com.javamastery.currency.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.javamastery.currency.dto.CurrencyEnum;
import com.javamastery.currency.dto.CurrencyResponse;
import com.javamastery.currency.service.CurrencyService;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.javamastery.currency.dto.CurrencyEnum.CAD;
import static com.javamastery.currency.dto.CurrencyEnum.CHF;
import static com.javamastery.currency.dto.CurrencyEnum.EUR;
import static com.javamastery.currency.dto.CurrencyEnum.GBP;
import static com.javamastery.currency.dto.CurrencyEnum.USD;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CurrencyController.class)
public class CurrencyControllerTest {

  @Autowired
  private MockMvc mockMvc;


  @MockitoBean
  private CurrencyService currencyService;

  @Test
  void testGetCurrency() throws Exception {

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

    Set<CurrencyResponse> currencies = new HashSet<>();
    currencies.add(response);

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
    when(currencyService.addCurrency(USD)).thenReturn("Currency USD added successfully");

    mockMvc.perform(post("/api/v1/currency").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD added successfully"));
  }

  @Test
  void testUpdateCurrency() throws Exception {
    when(currencyService.updateCurrency(USD)).thenReturn("Currency USD updated successfully");
    mockMvc.perform(put("/api/v1/currency").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD updated successfully"));
  }

  @Test
  void testDeleteCurrency() throws Exception {
    when(currencyService.deleteCurrency(USD)).thenReturn("Currency USD deleted successfully");
    mockMvc.perform(delete("/api/v1/currency").param("currency", "USD"))
        .andExpect(status().isOk())
        .andExpect(content().string("Currency USD deleted successfully"));
  }

}
