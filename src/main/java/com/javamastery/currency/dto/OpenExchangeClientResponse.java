package com.javamastery.currency.dto;

import java.util.Map;
import lombok.Builder;

@Builder
public record OpenExchangeClientResponse(
    long timestamp,
    String base,
    Map<String,Double> rates
) {

}
