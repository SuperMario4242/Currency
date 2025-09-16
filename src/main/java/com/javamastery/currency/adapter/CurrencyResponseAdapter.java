package com.javamastery.currency.adapter;

import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Map;

public interface CurrencyResponseAdapter {
  Currency base();
  LocalDateTime date();
  Map<Currency,Double> rates();
}
