package com.javamastery.currency.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.javamastery.currency.utils.CurrencyResponseDeserializer;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;
import lombok.Builder;
import org.springframework.web.reactive.function.client.WebClient.RequestHeadersSpec;

@Builder
@JsonDeserialize(using = CurrencyResponseDeserializer.class)
public record CurrencyResponse(boolean success, Currency base, LocalDateTime date, Map<Currency,Double> rates) {

}
