package com.javamastery.currency_exchange_rate_provider1.dto;

import java.math.BigDecimal;
import java.util.Currency;
import lombok.Builder;

@Builder
public record ExchangeRateDto(Currency baseCurrency,
                              Currency toCurrency,
                              BigDecimal rate) {

}
