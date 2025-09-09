package com.javamastery.currency.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.javamastery.currency.utils.CurrencyResponseDeserializer;
import java.time.LocalDateTime;
import java.util.EnumMap;
import lombok.Builder;

@Builder
@JsonDeserialize(using = CurrencyResponseDeserializer.class)
public record CurrencyResponse(boolean success, CurrencyEnum base, LocalDateTime date, EnumMap<CurrencyEnum,Double> rates) {

}
