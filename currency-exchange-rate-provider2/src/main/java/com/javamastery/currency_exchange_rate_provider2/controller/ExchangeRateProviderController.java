package com.javamastery.currency_exchange_rate_provider2.controller;

import com.javamastery.currency_exchange_rate_provider2.dto.ExchangeRateDto;
import com.javamastery.currency_exchange_rate_provider2.service.ExchangeRateService;
import java.util.Currency;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/exchange-rate")
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateProviderController {

  private final ExchangeRateService exchangeRateService;

  @GetMapping
  public ExchangeRateDto getExchangeRate(@RequestParam Currency baseCurrency,
      @RequestParam List<Currency> supportedCurrencies){
    log.info("getExchangeRate second provider");
    return exchangeRateService.getExchangeRate(baseCurrency,supportedCurrencies);
  }
}
