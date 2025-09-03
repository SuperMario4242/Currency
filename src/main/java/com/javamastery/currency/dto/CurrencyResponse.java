package com.javamastery.currency.dto;

import java.time.LocalDate;
import java.util.Map;
import lombok.Builder;

@Builder
public record CurrencyResponse(boolean status, Long timestamps, String base, LocalDate date, Map<String, Double> rates) {

}
