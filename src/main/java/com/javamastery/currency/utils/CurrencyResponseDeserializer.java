package com.javamastery.currency.utils;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.javamastery.currency.dto.CurrencyEnum;
import com.javamastery.currency.dto.CurrencyResponse;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CurrencyResponseDeserializer extends JsonDeserializer<CurrencyResponse> {

  @Override
  public CurrencyResponse deserialize(JsonParser jsonParser,
      DeserializationContext deserializationContext) throws IOException, JacksonException {

    JsonNode node = jsonParser.getCodec().readTree(jsonParser);
    boolean success = node.has("success") ? node.path("success").asBoolean() : true;
    CurrencyEnum base = CurrencyEnum.valueOf(node.get("base").asText());
    //LocalDate date = LocalDate.parse(node.get("date").asText());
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

    EnumMap<CurrencyEnum, Double> rates = new EnumMap<>(CurrencyEnum.class);

    Iterator<Entry<String, JsonNode>> fields = ratesNode.fields();

    while (fields.hasNext()) {

      Map.Entry<String, JsonNode> entry = fields.next();
      try {
        CurrencyEnum currency = CurrencyEnum.valueOf(entry.getKey());
        rates.put(currency, Double.parseDouble(entry.getValue().asText()));
      } catch (Exception ignored) {
        log.info("Ignoring unrecognized currency: {}", entry.getKey());
      }
    }
    return CurrencyResponse.builder().success(success).base(base).date(dateTime).rates(rates)
        .build();
  }

}
