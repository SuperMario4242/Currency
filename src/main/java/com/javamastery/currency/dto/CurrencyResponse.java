package com.javamastery.currency.dto;

import java.time.LocalDateTime;
import java.util.Map;
import lombok.Builder;

@Builder
public record CurrencyResponse(boolean success, CurrencyEnum base, LocalDateTime date, Map<CurrencyEnum,Double> rates) {

}
