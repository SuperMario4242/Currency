package com.javamastery.currency_exchange_rate_provider1.controller;

import com.javamastery.currency_exchange_rate_provider1.dto.ExchangeRateData;
import com.javamastery.currency_exchange_rate_provider1.dto.ExchangeRateDto;
import com.javamastery.currency_exchange_rate_provider1.service.ExchangeRateService;
import java.util.Currency;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/exchange-rate")
@RequiredArgsConstructor
public class ExchangeRateProviderController {

  private final ExchangeRateService  exchangeRateService;

  @GetMapping
  public ExchangeRateData getExchangeRate(
      @RequestParam Currency baseCurrency,
      @RequestParam List<Currency> supportedCurrencies){
        log.info("getExchangeRate first provider");
        return exchangeRateService.getExchangeRate(baseCurrency,supportedCurrencies);
  }
}
