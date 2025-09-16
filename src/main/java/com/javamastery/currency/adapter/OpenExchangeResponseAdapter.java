package com.javamastery.currency.adapter;

import static java.util.stream.Collectors.toMap;

import com.javamastery.currency.dto.OpenExchangeClientResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Currency;
import java.util.Map;
import lombok.Builder;

@Builder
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
  public Map<Currency, Double> rates() {
    Map<String,Double> rates = openExchangeClientResponse.rates();
    return rates.entrySet().stream()
        .collect(toMap(entry -> Currency.getInstance(entry.getKey()), Map.Entry::getValue));
  }

}
