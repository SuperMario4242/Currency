package com.javamastery.currency.dto;

import java.time.LocalDateTime;
import java.util.EnumMap;
import lombok.Builder;

@Builder
public record CurrencyResponse(boolean success, CurrencyEnum base, LocalDateTime date, EnumMap<CurrencyEnum,Double> rates) {

}
