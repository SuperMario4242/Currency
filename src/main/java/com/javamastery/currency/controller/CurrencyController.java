package com.javamastery.currency.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import com.javamastery.currency.dto.CurrencyResponse;
import com.javamastery.currency.service.CurrencyService;
import java.time.LocalDate;
import java.util.Currency;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/currency")
@AllArgsConstructor
@Slf4j
public class CurrencyController {

  private final CurrencyService currencyService;

  @GetMapping
  public Set<CurrencyResponse> getCurrencies() throws JsonProcessingException {
    log.info("class CurrencyController method Get currencies");
    return currencyService.getCurrencies();
  }

  @GetMapping("/{id}")
  public String getCurrencyById(@PathVariable Integer id) {
    log.info("class CurrencyController method  getCurrencyById");
    return currencyService.getCurrencyById(id);
  }

  @PostMapping
  public String addCurrency(@RequestParam String currency) {
    log.info("class CurrencyController method addCurrency");
    return currencyService.addCurrency(currency);
  }

  @PutMapping
  public String updateCurrency(@RequestParam String currency) {
    log.info("class CurrencyController method updateCurrency");
    return currencyService.updateCurrency(currency);
  }

  @DeleteMapping
  public String deleteCurrency(@RequestParam String currency) {
    log.info("class CurrencyController method deleteCurrency: ");
    return currencyService.deleteCurrency(currency);
  }

}
