package com.javamastery.currency.controller;

import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.entity.CurrencyEntity;
import com.javamastery.currency.helper.CurrencyHelper;
import com.javamastery.currency.service.CurrencyService;
import com.javamastery.currency.service.ExchangeRateService;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/currency")
@RequiredArgsConstructor
@Slf4j
public class CurrencyController {

  private final CurrencyService currencyService;

  private final ExchangeRateService exchangeRateService;

  @GetMapping
  public List<Currency> getCurrencies() {
    log.info(
        "class CurrencyController method getCurrencies get list of currencies from currencyService");
    return currencyService.getCurrencies();
  }

  @GetMapping("/exchange-rates")
  public ExchangeRate getExchangeRates(
      @RequestParam BigDecimal amount,
      @RequestParam Currency fromCurrency,
      @RequestParam Currency toCurrency) {
    log.info("class CurrencyController method getExchangeRates ");
    if (!CurrencyHelper.isValidIsoCurrency(fromCurrency.getCurrencyCode())
        || !CurrencyHelper.isValidIsoCurrency(toCurrency.getCurrencyCode())) {
      throw new IllegalArgumentException("Invalid currency code");
    }
    return exchangeRateService.getExchangeRate(amount, fromCurrency, toCurrency);
  }

  @GetMapping("/trends")
  public ExchangeRateTrendResponse getTrends(@RequestParam Currency fromCurrency,
      @RequestParam Currency toCurrency, @RequestParam String period) {

    if (!CurrencyHelper.isValidIsoCurrency(fromCurrency.getCurrencyCode())
        || !CurrencyHelper.isValidIsoCurrency(toCurrency.getCurrencyCode())) {
      throw new IllegalArgumentException("Invalid currency code");
    }
    return exchangeRateService.getTrends(fromCurrency, toCurrency, period);
  }

  @PostMapping
  public String addCurrency(@RequestParam List<Currency> currencies) {
    log.info(
        "class CurrencyController method addCurrency adds currency to list in currencyService");
    return currencyService.addCurrencies(currencies);
  }

  @PostMapping("/refresh")
  public void refreshCurrencies() {
    log.info(
        "class CurrencyController method refreshCurrencies fetch currencies from external apis and choose best rates");
    exchangeRateService.getBestRates();
  }

  @DeleteMapping
  public String deleteCurrencies(@RequestParam List<Currency> currencies) {
    log.info(
        "class CurrencyController method deleteCurrency deletes currency from list in currencyService");
    return currencyService.deleteCurrencies(currencies);
  }

}
