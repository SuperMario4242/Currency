package com.javamastery.currency.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler({
      CurrenciesDoNotExistException.class,
      ExchangeRateNotAvailableException.class,
      UnsupportedCurrenciesException.class,
      UsernameNotFoundException.class
  })
  public ResponseEntity<String> handleCurrenciesNotExistAndExchangeRateAndTrendNotAvailableExceptions(
      RuntimeException e) {
    return buildErrorResponse(e, HttpStatus.NOT_FOUND, e.getMessage());
  }

  @ExceptionHandler({
      CurrenciesAlreadyExistException.class,
      UserAlreadyExistException.class,
  })
  public ResponseEntity<String> handleCurrenciesAlreadyExistException(RuntimeException  e) {
    return buildErrorResponse(e, HttpStatus.CONFLICT, e.getMessage());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException e) {
    return buildErrorResponse(e, HttpStatus.BAD_REQUEST, e.getMessage());
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<String> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
    String message = "Invalid currency code: " + e.getValue();
    return buildErrorResponse(e, HttpStatus.BAD_REQUEST, message);
  }

  private ResponseEntity<String> buildErrorResponse(Exception e, HttpStatus status, String message) {
    log.error("{}", message, e);
    return ResponseEntity.status(status).body(message);
  }

}
