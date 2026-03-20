package com.javamastery.currency_exchange_rate_provider2.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;
import lombok.Builder;

@Builder
public record ExchangeRateDto(
    Currency baseCurrency,
    Map<Currency, BigDecimal> exchangeRate,
    LocalDateTime date ) {

}
