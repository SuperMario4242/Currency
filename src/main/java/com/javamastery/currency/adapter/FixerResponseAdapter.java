package com.javamastery.currency.adapter;

import static java.util.stream.Collectors.toMap;

import com.javamastery.currency.dto.FixerClientResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Currency;
import java.util.Map;
import lombok.Builder;

@Builder
public record FixerResponseAdapter(FixerClientResponse fixerClientResponse) implements CurrencyResponseAdapter {

  @Override
  public Currency base() {
    return Currency.getInstance(fixerClientResponse.base());
  }

  @Override
  public LocalDateTime date() {
    return LocalDateTime.ofInstant(Instant.ofEpochSecond(fixerClientResponse.timestamp()), ZoneId.of("UTC"));
  }

  @Override
  public Map<Currency, Double> rates() {
    Map<String,Double> rates = fixerClientResponse.rates();
    return rates.entrySet().stream()
        .collect(toMap(entry -> Currency.getInstance(entry.getKey()), Map.Entry::getValue));
  }

}
