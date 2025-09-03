package com.javamastery.currency.service;

import com.javamastery.currency.dto.CurrencyResponse;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

@Service
public class CurrencyService {


  public CurrencyResponse getCurrencies() {
    Map<String, Double> rates = new HashMap<>();
    rates.put("CAD", 1.260046);
    rates.put("CHF", 0.933058);
    rates.put("EUR", 0.806942);
    rates.put("GBP", 0.719154);

    return CurrencyResponse.builder()
        .status(true)
        .timestamps(System.currentTimeMillis()/1000)
        .base("USD")
        .date(LocalDate.now())
        .rates(rates).build();
  }

  public String getCurrencyById(Integer id) {
    return "Currency with id: " + id;
  }

  public String addCurrency(String currency) {
    return "Currency " + currency + " added successfully";
  }

  public String updateCurrency(String currency) {
    return "Currency " + currency + " updated successfully";
  }

  public String deleteCurrency(String currency) {
    return "Currency " + currency + " deleted successfully";
  }

}
