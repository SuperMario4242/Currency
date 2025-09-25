package com.javamastery.currency.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import lombok.Builder;

@Builder
public record ExchangeRateTrendResponse(
    Currency fromCurrency,
    Currency toCurrency,
    String period,
    BigDecimal lastRate,
    BigDecimal oldRate,
    Instant lastTimestamp,
    Instant oldTimestamp,
    BigDecimal trendRatePercentage
) {

}
