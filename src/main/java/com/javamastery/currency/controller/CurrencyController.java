package com.javamastery.currency.controller;

import com.javamastery.currency.dto.CurrencyResponse;
import com.javamastery.currency.service.CurrencyService;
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
public class CurrencyController {

  private final CurrencyService  currencyService;

  public CurrencyController(CurrencyService currencyService) {
    this.currencyService = currencyService;
  }

  @GetMapping
  public CurrencyResponse getCurrencies() {
   return currencyService.getCurrencies();
  }

  @GetMapping("/{id}")
  public String getCurrencyById(@PathVariable Integer id) {
    return currencyService.getCurrencyById(id);
  }

  @PostMapping("/add")
  public String addCurrency(@RequestParam String currency) {
    return currencyService.addCurrency(currency);
  }

  @PutMapping("/update")
  public String updateCurrency(@RequestParam String currency) {
    return currencyService.updateCurrency(currency);
  }
  @DeleteMapping("/delete")
  public String deleteCurrency(@RequestParam String currency) {
    return currencyService.deleteCurrency(currency);
  }

}
