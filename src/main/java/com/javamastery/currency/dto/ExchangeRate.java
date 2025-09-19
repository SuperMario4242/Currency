package com.javamastery.currency.dto;

import java.math.BigDecimal;
import java.util.Currency;
import lombok.Builder;

@Builder
public record ExchangeRate(
    BigDecimal amount ,
    Currency fromCurrency,
    Currency toCurrency,
    BigDecimal rate) {
}
