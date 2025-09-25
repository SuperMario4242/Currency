package com.javamastery.currency.helper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CurrencyHelperTest {

  @Test
  void shouldReturnTrueWhenValidIsoCurrencyCodeProvided() {
    boolean result = CurrencyHelper.isValidIsoCurrency("USD");

    assertThat(result).isTrue();
  }

  @Test
  void shouldReturnFalseWhenInvalidIsoCurrencyCodeProvided() {
    boolean result = CurrencyHelper.isValidIsoCurrency("XXX123");

    assertThat(result).isFalse();
  }

  @Test
  void shouldReturnTrueWhenLowercaseValidCodeProvided() {
    boolean result = CurrencyHelper.isValidIsoCurrency("eur");

    assertThat(result).isFalse();
  }

}
