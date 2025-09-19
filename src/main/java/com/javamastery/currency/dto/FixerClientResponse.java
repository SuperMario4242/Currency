package com.javamastery.currency.dto;

import java.math.BigDecimal;
import java.util.Map;
import lombok.Builder;

@Builder
public record FixerClientResponse(
    boolean success,
    String base,
    long timestamp,
    Map<String, BigDecimal> rates) {

}
