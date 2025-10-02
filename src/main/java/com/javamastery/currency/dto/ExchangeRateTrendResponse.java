package com.javamastery.currency.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import lombok.Builder;

@Builder
public record ExchangeRateTrendResponse(
    Currency fromCurrency,
    Currency toCurrency,
    String period,
    BigDecimal lastRate,
    BigDecimal oldRate,
    LocalDateTime lastTimestamp,
    LocalDateTime oldTimestamp,
    BigDecimal trendRatePercentage
) {

}
