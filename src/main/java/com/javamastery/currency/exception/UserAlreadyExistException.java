package com.javamastery.currency.exception;

public class UserAlreadyExistException  extends RuntimeException {
  public UserAlreadyExistException(String message) {
    super(message);
  }

}
