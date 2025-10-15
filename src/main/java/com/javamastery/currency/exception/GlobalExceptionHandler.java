package com.javamastery.currency.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler({
      CurrenciesDoNotExistException.class,
      ExchangeRateNotAvailableException.class,
      TrendNotAvailableException.class,
  })
  public ResponseEntity<String> handleCurrenciesNotExistAndExchangeRateAndTrendNotAvailableExceptions(
      RuntimeException e) {
    log.error(e.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
  }

  @ExceptionHandler(CurrenciesAlreadyExistException.class)
  public ResponseEntity<String> handleCurrenciesAlreadyExistException(CurrenciesAlreadyExistException e) {
    log.error(e.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException e) {
    log.error(e.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
  }

}
