package com.javamastery.currency.dto;

import java.time.LocalDate;
import java.util.Currency;
import java.util.Map;
import lombok.Builder;

@Builder
public record CurrencyResponse(boolean success, Long timestamp, Currency base, LocalDate date, Map<String, Double> rates) {

}
