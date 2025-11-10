package com.javamastery.currency.dto;

import java.math.BigDecimal;
import java.util.Currency;

public record FirstProviderRateDto(
    Currency baseCurrency,
    Currency toCurrency,
    BigDecimal rate
) {

}
