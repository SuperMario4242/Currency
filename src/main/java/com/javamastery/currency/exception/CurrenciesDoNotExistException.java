package com.javamastery.currency.exception;

public class CurrenciesDoNotExistException extends RuntimeException {
  public CurrenciesDoNotExistException(String message) {
		super(message);
  }

}
