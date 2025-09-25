package com.javamastery.currency.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Currency;

@Converter(autoApply = true)
public class CurrencyAttributeConverter implements AttributeConverter<Currency, String> {

  @Override
  public String convertToDatabaseColumn(Currency currency) {
    return currency.getCurrencyCode();
  }

  @Override
  public Currency convertToEntityAttribute(String s) {
    return Currency.getInstance(s);
  }
}
