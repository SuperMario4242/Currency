package com.javamastery.currency.exception;

public class CurrenciesAlreadyExistException extends RuntimeException {

  public CurrenciesAlreadyExistException(String message) {
    super(message);
  }

}
