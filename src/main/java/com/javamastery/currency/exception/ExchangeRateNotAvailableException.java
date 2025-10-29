package com.javamastery.currency.exception;

public class ExchangeRateNotAvailableException extends RuntimeException {
  public ExchangeRateNotAvailableException(String message) {
    super(message);
  }

}
