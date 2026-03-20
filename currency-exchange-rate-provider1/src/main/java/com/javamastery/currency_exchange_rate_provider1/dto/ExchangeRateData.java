package com.javamastery.currency_exchange_rate_provider1.dto;

import java.util.List;
import lombok.Builder;

@Builder
public record ExchangeRateData(List<ExchangeRateDto> exchangeRateDataList) {

}
