package com.javamastery.currency.client;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.adapter.FirstExchangeRateProviderResponseAdapter;
import com.javamastery.currency.dto.ExchangeRateFirstProviderResponse;
import com.javamastery.currency.helper.SymbolHelper;
import com.javamastery.currency.service.CurrencyService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateProvider1Client implements ExternalClient {

  private static final String BASE_CURRENCY = "baseCurrency";
  private static final String TARGET_CURRENCIES = "supportedCurrencies";
  private static final String BASE_USD = "USD";

  private final RestClient exchangeRateProvider1ApiRestClient;
  private final CurrencyService currencyService;

  public Optional<CurrencyResponseAdapter> getClientResponse() {
    ExchangeRateFirstProviderResponse exchangeRateFirstProviderResponse = exchangeRateProvider1ApiRestClient.get()
        .uri(uriBuilder -> uriBuilder
            .queryParam(BASE_CURRENCY, BASE_USD)
            .queryParam(TARGET_CURRENCIES, SymbolHelper.getSymbols(currencyService))
            .build())
        .retrieve()
        .body(ExchangeRateFirstProviderResponse.class);
    return Optional
        .ofNullable(exchangeRateFirstProviderResponse)
        .map(FirstExchangeRateProviderResponseAdapter::new);
  }
}
