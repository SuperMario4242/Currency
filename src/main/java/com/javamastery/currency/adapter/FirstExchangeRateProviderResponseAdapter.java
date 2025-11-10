package com.javamastery.currency.adapter;

import static com.javamastery.currency.model.ExternalExchangeProvider.FIRST_EXCHANGE_RATE_PROVIDER;
import static java.util.stream.Collectors.toMap;

import com.javamastery.currency.dto.ExchangeRateFirstProviderResponse;
import com.javamastery.currency.dto.FirstProviderRateDto;
import com.javamastery.currency.model.ExternalExchangeProvider;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;
import lombok.Builder;

@Builder
public record FirstExchangeRateProviderResponseAdapter(
    ExchangeRateFirstProviderResponse exchangeRateFirstProviderResponse) implements CurrencyResponseAdapter {

  @Override
  public Currency base() {
    return exchangeRateFirstProviderResponse
        .exchangeRateDataList()
        .getFirst()
        .baseCurrency();
  }

  @Override
  public LocalDateTime date() {
    return LocalDateTime.now();
  }

  @Override
  public Map<Currency, BigDecimal> rates() {
    return exchangeRateFirstProviderResponse.exchangeRateDataList()
        .stream()
        .collect(toMap(
            FirstProviderRateDto::toCurrency,
            FirstProviderRateDto::rate
        ));
  }

  @Override
  public ExternalExchangeProvider provider() {
    return FIRST_EXCHANGE_RATE_PROVIDER;
  }
}
