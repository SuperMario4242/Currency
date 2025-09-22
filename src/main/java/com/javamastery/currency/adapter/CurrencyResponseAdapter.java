package com.javamastery.currency.adapter;

import com.javamastery.currency.model.ExternalExchangeProvider;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;

public interface CurrencyResponseAdapter {

  Currency base();

  LocalDateTime date();

  Map<Currency, BigDecimal> rates();

  ExternalExchangeProvider provider();
}
