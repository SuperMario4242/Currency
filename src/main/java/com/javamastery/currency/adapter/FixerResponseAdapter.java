package com.javamastery.currency.adapter;

import static com.javamastery.currency.helper.CurrencyHelper.isValidIsoCurrency;
import static com.javamastery.currency.model.ExternalExchangeProvider.FIXER;
import static java.util.stream.Collectors.toMap;

import com.javamastery.currency.dto.FixerClientResponse;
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
  public Map<Currency, BigDecimal> rates() {
    Map<String,BigDecimal> rates = fixerClientResponse.rates();
    return rates.entrySet().stream()
        .filter(entry -> isValidIsoCurrency(entry.getKey()))
        .collect(toMap(entry -> Currency.getInstance(entry.getKey()), Map.Entry::getValue));
  }

  @Override
  public ExternalExchangeProvider provider() {
    return FIXER;
  }

}
