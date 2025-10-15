package com.javamastery.currency.client;

import static java.util.stream.Collectors.joining;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

public interface ExternalClient {

  Optional<CurrencyResponseAdapter> getClientResponse();

  default String currenciesToString(List<Currency> currencies) {
    return currencies.stream()
        .map(Currency::getCurrencyCode)
        .collect(joining(","));
  }

}
