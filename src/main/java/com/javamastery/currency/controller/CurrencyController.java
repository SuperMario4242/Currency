package com.javamastery.currency.controller;

import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.service.CurrencyService;
import com.javamastery.currency.service.CurrencyTrendsService;
import com.javamastery.currency.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    log.info(
        "class CurrencyController method getCurrencies get list of currencies from currencyService");
    List<Currency> currencies = currencyService.getCurrencies();
    if (currencies.isEmpty()) {
      return ResponseEntity.noContent().build();
    }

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
  public ExchangeRate getExchangeRates(
      @RequestParam BigDecimal amount,
      @RequestParam Currency fromCurrency,
      @RequestParam Currency toCurrency) {
    log.info("class CurrencyController method getExchangeRates ");
    return exchangeRateService.getExchangeRate(amount, fromCurrency, toCurrency);
  }

  @Operation(summary = "Get trends",
      description = "Get percentage of change of exchange rate according to period",
      tags = {"Trends"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Trend is computed"),
      @ApiResponse(responseCode = "404", description = "Trend is not available")
  })
  @GetMapping("/trends")
  public ExchangeRateTrendResponse getTrends(@RequestParam Currency fromCurrency,
      @RequestParam Currency toCurrency, @RequestParam String period) {
    return currencyTrendsService.getTrends(fromCurrency, toCurrency, period);
  }

  @Operation(summary = "Add currencies",
      description = "Save new currencies that do not exist in database",
      tags = {"Currency"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Currencies added successfully"),
      @ApiResponse(responseCode = "409", description = "Currencies already exist"),
      @ApiResponse(responseCode = "500", description = "Internal server error")
  })
  @PostMapping
  public ResponseEntity<Boolean> addCurrency(@NotEmpty @RequestParam List<Currency> currencies) {
    log.info(
        "class CurrencyController method addCurrency adds currency to list in currencyService");

    boolean added = currencyService.addCurrencies(currencies);
    if (added) {
      return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
  }

  @Operation(summary = "Refresh",
      description = "Get the latest exchange rates from api",
      tags = {"Exchange Rates"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Latest currencies fetched successfully"),
      @ApiResponse(responseCode = "404", description = "No currencies found from external APIs"),
      @ApiResponse(responseCode = "500", description = "Failed to fetch or process exchange rates")
  })
  @PostMapping("/refresh")
  public ResponseEntity<Void> refreshCurrencies() {
    log.info(
        "class CurrencyController method refreshCurrencies fetch currencies from external apis and choose best rates");
    try {
      boolean success = exchangeRateService.getBestRates();

      if (!success) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
      }

      return ResponseEntity.ok().build();
    } catch (Exception e) {
      log.error("Failed to fetch exchange rates", e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Operation(summary = "Delete currencies",
      description = "Delete currencies that exists in database",
      tags = {"Currency"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Currencies deleted successfully"),
      @ApiResponse(responseCode = "404", description = "Currencies do not exist"),
      @ApiResponse(responseCode = "500", description = "Internal server error")
  })
  @DeleteMapping
  public boolean deleteCurrencies(@NotEmpty @RequestParam List<Currency> currencies) {
    log.info(
        "class CurrencyController method deleteCurrency deletes currency from list in currencyService");
      return currencyService.deleteCurrencies(currencies);
  }

}
