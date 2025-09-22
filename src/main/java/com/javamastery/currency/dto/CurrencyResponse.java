package com.javamastery.currency.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;
import lombok.Builder;

@Builder
public record CurrencyResponse(
    boolean success,
    Currency base,
    LocalDateTime date,
    Map<Currency, BigDecimal> rates) {

}
