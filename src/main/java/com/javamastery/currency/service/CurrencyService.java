package com.javamastery.currency.service;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.client.ExternalClient;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CurrencyService {

  private final List<ExternalClient> externalClients;

  private static final String CURRENCY = "Currency ";

  public List<Currency> getCurrencies() {

    List<Currency> currencies = new ArrayList<>();
    currencies.add(Currency.getInstance("CAD"));
    currencies.add(Currency.getInstance("CHF"));
    currencies.add(Currency.getInstance("EUR"));
    currencies.add(Currency.getInstance("GBP"));

    log.info("class CurrencyService method getCurrencies");

    return currencies;
  }

  public String getCurrencyById(Integer id) {
    log.info("class CurrencyService method getCurrencyById");
    return "Currency with id: " + id;
  }

  public String addCurrency(Currency currency) {
    log.info("class CurrencyService method addCurrency");
    return CURRENCY + currency.toString() + " added successfully";
  }

  public String updateCurrency(Currency currency) {
    log.info("class CurrencyService method updateCurrency");
    return CURRENCY + currency.toString() + " updated successfully";
  }

  public String deleteCurrency(Currency currency) {
    log.info("CurrencyService deleteCurrency");
    return CURRENCY + currency.toString() + " deleted successfully";
  }

  public Set<CurrencyResponseAdapter> getExchangeRates() {
    Set<CurrencyResponseAdapter> responses = new HashSet<>();
    log.info("class CurrencyService method getExternalClients");

    return externalClients.stream()
        .map(externalClient -> {
          responses.add(externalClient.getClientResponse().orElse(null));
          return responses;
        }).flatMap(Set::stream).collect(Collectors.toSet());
  }

}
