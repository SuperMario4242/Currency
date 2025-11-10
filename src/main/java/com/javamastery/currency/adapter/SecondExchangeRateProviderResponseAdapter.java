package com.javamastery.currency.adapter;

import static com.javamastery.currency.helper.CurrencyHelper.isValidIsoCurrency;
import static com.javamastery.currency.model.ExternalExchangeProvider.SECOND_EXCHANGE_RATE_PROVIDER;
import static java.util.stream.Collectors.toMap;

import com.javamastery.currency.dto.ExchangeRateSecondProviderResponse;
import com.javamastery.currency.model.ExternalExchangeProvider;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;

public record SecondExchangeRateProviderResponseAdapter(
    ExchangeRateSecondProviderResponse exchangeRateSecondProviderResponse)  implements CurrencyResponseAdapter{

  @Override
  public Currency base() {
    return exchangeRateSecondProviderResponse.baseCurrency();
  }

  @Override
  public LocalDateTime date() {
    return exchangeRateSecondProviderResponse.date();
  }

  @Override
  public Map<Currency, BigDecimal> rates() {
    Map<String, BigDecimal> rates = exchangeRateSecondProviderResponse.exchangeRate();
    return rates.entrySet().stream()
        .filter(entry -> isValidIsoCurrency(entry.getKey()))
        .collect(toMap(entry -> Currency.getInstance(entry.getKey()), Map.Entry::getValue));
  }

  @Override
  public ExternalExchangeProvider provider() {
    return SECOND_EXCHANGE_RATE_PROVIDER;
  }
}
