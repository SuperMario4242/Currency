package com.javamastery.currency.adapter;

import static com.javamastery.currency.helper.CurrencyHelper.isValidIsoCurrency;
import static com.javamastery.currency.model.ExternalExchangeProvider.OPEN_EXCHANGE;
import static java.util.stream.Collectors.toMap;

import com.javamastery.currency.dto.OpenExchangeClientResponse;
import com.javamastery.currency.model.ExternalExchangeProvider;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Currency;
import java.util.Map;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

@Builder
@Slf4j
public record OpenExchangeResponseAdapter(OpenExchangeClientResponse openExchangeClientResponse) implements CurrencyResponseAdapter {

  @Override
  public Currency base() {
    return Currency.getInstance(openExchangeClientResponse.base());
  }

  @Override
  public LocalDateTime date() {
    return LocalDateTime.ofInstant(Instant.ofEpochSecond(openExchangeClientResponse.timestamp()), ZoneId.of("UTC"));
  }

  @Override
  public Map<Currency, BigDecimal> rates() {
    Map<String,BigDecimal> rates = openExchangeClientResponse.rates();
    return rates.entrySet().stream()
        .filter(entry -> isValidIsoCurrency(entry.getKey()))
        .collect(toMap(entry -> Currency.getInstance(entry.getKey()), Map.Entry::getValue));
  }

  @Override
  public ExternalExchangeProvider provider() {
    return OPEN_EXCHANGE;
  }

}
