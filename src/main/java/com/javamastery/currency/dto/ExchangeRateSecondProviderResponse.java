package com.javamastery.currency.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;

public record ExchangeRateSecondProviderResponse(
    Currency baseCurrency,
    Map<String, BigDecimal> exchangeRate,
    LocalDateTime date
) {

}
