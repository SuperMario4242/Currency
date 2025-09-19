package com.javamastery.currency.service;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CurrencyService {

  private final List<Currency> supportedCurrencies = new ArrayList<>();

  private static final String CURRENCY = "Currency ";

  {
    supportedCurrencies.add(Currency.getInstance("CAD"));
    supportedCurrencies.add(Currency.getInstance("CHF"));
    supportedCurrencies.add(Currency.getInstance("EUR"));
    supportedCurrencies.add(Currency.getInstance("GBP"));
  }

  public List<Currency> getCurrencies() {
    log.info("class CurrencyService method getCurrencies");
    return new  ArrayList<>(supportedCurrencies);
  }

  public String getCurrencyById(Integer id) {
    log.info("class CurrencyService method getCurrencyById");
    return supportedCurrencies.get(id).getCurrencyCode();
  }

  public String addCurrency(Currency currency) {
    supportedCurrencies.add(currency);
    log.info("class CurrencyService method addCurrency");
    return CURRENCY + currency.toString() + " added successfully";
  }

  public String updateCurrency(Currency currency) {
    log.info("class CurrencyService method updateCurrency");
    return CURRENCY + currency.toString() + " updated successfully";
  }

  public String deleteCurrency(Currency currency) {
    supportedCurrencies.remove(currency);
    log.info("CurrencyService deleteCurrency");
    return CURRENCY + currency.toString() + " deleted successfully";
  }

}
