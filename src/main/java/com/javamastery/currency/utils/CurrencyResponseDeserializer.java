package com.javamastery.currency.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.javamastery.currency.dto.CurrencyResponse;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CurrencyResponseDeserializer extends JsonDeserializer<CurrencyResponse> {

  @Override
  public CurrencyResponse deserialize(JsonParser jsonParser,
      DeserializationContext deserializationContext) throws IOException {

    JsonNode node = jsonParser.getCodec().readTree(jsonParser);
    boolean success = node.has("success") ? node.path("success").asBoolean() : true;
    Currency base = Currency.getInstance(node.get("base").asText());
    long timestamp = node.has("timestamp") ? node.path("timestamp").asLong() : 0;
    LocalDateTime dateTime;
    if (node.has("date")) {
      String dateText = node.path("date").asText();

      if (dateText.contains("T")) {
        dateTime = LocalDateTime.parse(dateText);
      } else {
        LocalDate datePart = LocalDate.parse(dateText);
        LocalTime timePart = LocalTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneOffset.UTC);
        dateTime = LocalDateTime.of(datePart, timePart);
      }
    } else {
      dateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneOffset.UTC);
    }

    JsonNode ratesNode = node.path("rates");
    Map<Currency, Double> rates = new HashMap<>();
    ratesNode.properties().forEach(entry -> {
      try {
        Currency currency = Currency.getInstance(entry.getKey());
        rates.put(currency, entry.getValue().asDouble());
      } catch (IllegalArgumentException e) {
        // skip invalid code
        System.out.println("Invalid currency code: " + entry.getKey());
      }
    });
    return CurrencyResponse.builder().success(success).base(base).date(dateTime).rates(rates)
        .build();
  }

}
