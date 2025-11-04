package com.javamastery.currency.controller;

import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.helper.LoggingHelper;
import com.javamastery.currency.service.CurrencyService;
import com.javamastery.currency.service.CurrencyTrendsService;
import com.javamastery.currency.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/currency")
@RequiredArgsConstructor
@Slf4j
public class CurrencyController {

  private final CurrencyService currencyService;
  private final ExchangeRateService exchangeRateService;
  private final CurrencyTrendsService currencyTrendsService;

  @Operation(summary = "Get currencies",
      description = "Get list of all supported currencies from database",
      tags = {"Currency"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Currencies are found"),
      @ApiResponse(responseCode = "204", description = "Currencies are not found")
  })
  @GetMapping
  public ResponseEntity<List<Currency>> getCurrencies() {
    List<Currency> currencies = currencyService.getCurrencies();

    if (currencies.isEmpty()) {
      log.warn(
          "Method {}: List of supported currencies is empty:{}.",
          LoggingHelper.getCurrentMethod(),
          currencies);
      return ResponseEntity.noContent().build();
    }

    log.info(
        "Method {} get list of currencies: {} from currencyService",
        LoggingHelper.getCurrentMethod(),
        currencies);
    return ResponseEntity.ok(currencies);
  }

  @Operation(summary = "Get exchange rate",
      description = "Get exchange rate for fromCurrency of toCurrency",
      tags = {"Exchange Rates"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Exchange rate completed"),
      @ApiResponse(responseCode = "404", description = "Exchange rate is not available")
  })
  @GetMapping("/exchange-rates")
  public ResponseEntity<ExchangeRate> getExchangeRates(
      @RequestParam BigDecimal amount,
      @Schema(type = "string", example = "USD") @RequestParam Currency fromCurrency,
      @Schema(type = "string", example = "EUR") @RequestParam Currency toCurrency) {
    log.info("Method {} gets exchange rate  amount:{}, fromCurrency:{}, toCurrency:{}",
        LoggingHelper.getCurrentMethod(),
        amount, fromCurrency, toCurrency);
    return exchangeRateService.getExchangeRate(amount, fromCurrency, toCurrency)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @Operation(summary = "Get trends",
      description = "Get percentage of change of exchange rate according to period",
      tags = {"Trends"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Trend is computed"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Forbidden if role not admin or premium_user"),
      @ApiResponse(responseCode = "404", description = "Trend is not available")
  })
  @GetMapping("/trends")
  @PreAuthorize("hasAnyRole('ADMIN','PREMIUM_USER')")
  public ResponseEntity<ExchangeRateTrendResponse> getTrends(
      @Schema(type = "string", example = "USD") @RequestParam Currency fromCurrency,
      @Schema(type = "string", example = "EUR") @RequestParam Currency toCurrency,
      @RequestParam String period) {
    log.info("Method {} gets trends of fromCurrency:{}, toCurrency:{} for period:{}",
        LoggingHelper.getCurrentMethod(), fromCurrency, toCurrency, period);
    return currencyTrendsService.getTrends(fromCurrency, toCurrency, period)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @Operation(summary = "Add currencies",
      description = "Save new currencies that do not exist in database",
      tags = {"Currency"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Currencies added successfully"),
      @ApiResponse(responseCode = "400", description = "Bad request"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Forbidden if role not admin"),
      @ApiResponse(responseCode = "409", description = "Currencies already exist"),
  })
  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Boolean> addCurrencies(
      @NotEmpty @ArraySchema(schema = @Schema(type = "string", example = "USD")) @RequestParam List<Currency> currencies) {

    if (currencies == null) {
      return ResponseEntity.badRequest().build();
    }

    List<Currency> validCurrencies = currencies.stream()
        .filter(Objects::nonNull)
        .toList();

    if (validCurrencies.isEmpty()) {
      log.warn("Method {}: Currencies are empty: {}", LoggingHelper.getCurrentMethod(),
          validCurrencies);
      return ResponseEntity.badRequest().build();
    }

    log.info("Method {} adds currencies: {} to database in currencyService",
        LoggingHelper.getCurrentMethod(), validCurrencies);

    currencyService.addCurrencies(validCurrencies);

    return ResponseEntity.status(HttpStatus.CREATED).build();

  }

  @Operation(summary = "Refresh",
      description = "Get the latest exchange rates from api",
      tags = {"Exchange Rates"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Latest currencies fetched successfully"),
      @ApiResponse(responseCode = "204", description = "No currencies found from external APIs"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Forbidden if role not admin")
  })
  @PostMapping("/refresh")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> refreshCurrencies() {

    boolean success = exchangeRateService.fetchBestRates();

    if (!success) {
      log.warn("Method {} failed to fetch currencies", LoggingHelper.getCurrentMethod());
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    log.info(
        "Method {} fetch currencies from external apis and choose best rates",
        LoggingHelper.getCurrentMethod());
    return ResponseEntity.ok().build();

  }

  @Operation(summary = "Delete currencies",
      description = "Delete currencies that exists in database",
      tags = {"Currency"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Currencies deleted successfully"),
      @ApiResponse(responseCode = "400", description = "Bad request"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Forbidden if role not admin"),
      @ApiResponse(responseCode = "404", description = "Currencies do not exist"),
  })
  @DeleteMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Boolean> deleteCurrencies(
      @NotEmpty @ArraySchema(schema = @Schema(type = "string", example = "USD")) @RequestParam List<Currency> currencies) {

    if (currencies == null) {
      return ResponseEntity.badRequest().build();
    }

    List<Currency> validCurrencies = currencies.stream()
        .filter(Objects::nonNull)
        .toList();

    if (validCurrencies.isEmpty()) {
      log.warn("Method {}: Valid currencies are empty: {}", LoggingHelper.getCurrentMethod(),
          validCurrencies);
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    log.info("Method {} deletes currencies: {} from list in currencyService",
        LoggingHelper.getCurrentMethod(), validCurrencies);

    return ResponseEntity.status(HttpStatus.NO_CONTENT)
        .body(currencyService.deleteCurrencies(validCurrencies));
  }

}
