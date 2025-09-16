package com.javamastery.currency.controller;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.service.CurrencyService;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
@Slf4j
public class CurrencyController {

  private final CurrencyService currencyService;

  @GetMapping
  public List<Currency> getCurrencies() {
    log.info("class CurrencyController method getCurrencies ");
    return currencyService.getCurrencies();
  }

  @GetMapping("/exchange-rates")
  public Set<CurrencyResponseAdapter> getExchangeRates(@RequestParam Double amount, @RequestParam Currency from, @RequestParam Currency to) {
    log.info("class CurrencyController method getExchangeRates ");
    return currencyService.getExchangeRates();
  }

  @GetMapping("/{id}")
  public String getCurrencyById(@PathVariable Integer id) {
    log.info("class CurrencyController method  getCurrencyById");
    return currencyService.getCurrencyById(id);
  }

  @PostMapping
  public String addCurrency(@RequestParam Currency currency) {
    log.info("class CurrencyController method addCurrency");
    return currencyService.addCurrency(currency);
  }

  @PutMapping
  public String updateCurrency(@RequestParam Currency currency) {
    log.info("class CurrencyController method updateCurrency");
    return currencyService.updateCurrency(currency);
  }

  @DeleteMapping
  public String deleteCurrency(@RequestParam Currency currency) {
    log.info("class CurrencyController method deleteCurrency: ");
    return currencyService.deleteCurrency(currency);
  }

}
