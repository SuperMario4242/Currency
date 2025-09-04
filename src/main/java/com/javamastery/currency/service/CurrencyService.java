package com.javamastery.currency.service;

import com.javamastery.currency.dto.CurrencyResponse;
import java.time.LocalDate;
import java.util.Currency;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CurrencyService {

  public Set<CurrencyResponse> getCurrencies() {
    Map<String, Double> rates = new HashMap<>();
    rates.put("CAD", 1.260046);
    rates.put("CHF", 0.933058);
    rates.put("EUR", 0.806942);
    rates.put("GBP", 0.719154);
    log.info("class CurrencyService method getCurrencies");
    CurrencyResponse response = CurrencyResponse.builder()
        .success(true)
        .timestamp(System.currentTimeMillis()/1000)
        .base(Currency.getInstance("USD"))
        .date(LocalDate.of(2025, 9, 4))
        .rates(rates).build();
    Set<CurrencyResponse> currencies = new HashSet<>();
    currencies.add(response);
    return currencies;
  }

  public String getCurrencyById(Integer id) {
    log.info("class CurrencyService method getCurrencyById");
    return "Currency with id: " + id;
  }

  public String addCurrency(String currency) {
    log.info("class CurrencyService method addCurrency");
    return "Currency " + currency + " added successfully";
  }

  public String updateCurrency(String currency) {
    log.info("class CurrencyService method updateCurrency");
    return "Currency " + currency + " updated successfully";
  }

  public String deleteCurrency(String currency) {
    log.info("CurrencyService deleteCurrency");
    return "Currency " + currency + " deleted successfully";
  }

}
