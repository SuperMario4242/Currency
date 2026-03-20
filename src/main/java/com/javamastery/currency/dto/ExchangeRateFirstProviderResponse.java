package com.javamastery.currency.dto;

import java.util.List;

public record ExchangeRateFirstProviderResponse(
    List<FirstProviderRateDto> exchangeRateDataList
) {

}
