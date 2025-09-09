package com.javamastery.currency.controller;

import com.javamastery.currency.client.FixerApiClient;
import com.javamastery.currency.client.OpenExchangeClient;
import com.javamastery.currency.dto.CurrencyEnum;
import com.javamastery.currency.dto.CurrencyResponse;
import com.javamastery.currency.service.CurrencyService;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Sets;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/currency")
@RequiredArgsConstructor
@Slf4j
public class CurrencyController {

  private final CurrencyService currencyService;

  private final FixerApiClient fixerApiClient;

  private final OpenExchangeClient openExchangeClient;

  @GetMapping
  public Set<CurrencyResponse> getCurrencies() {
    log.info("class CurrencyController method Get currencies");
    CurrencyResponse response = fixerApiClient.getClientResponse().block();
    CurrencyResponse response2 = openExchangeClient.getClientResponse().block();

    Set<CurrencyResponse> currencyResponseSet = Sets.newHashSet(response, response2);
    log.info("Response from Fixer api: {}", response);
    log.info("Response from Open Exchange api: {}", response2);
    //return currencyService.getCurrencies();
    return currencyResponseSet;
  }

  @GetMapping("/{id}")
  public String getCurrencyById(@PathVariable Integer id) {
    log.info("class CurrencyController method  getCurrencyById");
    return currencyService.getCurrencyById(id);
  }

  @PostMapping
  public String addCurrency(@RequestParam CurrencyEnum currency) {
    log.info("class CurrencyController method addCurrency");
    return currencyService.addCurrency(currency);
  }

  @PutMapping
  public String updateCurrency(@RequestParam CurrencyEnum currency) {
    log.info("class CurrencyController method updateCurrency");
    return currencyService.updateCurrency(currency);
  }

  @DeleteMapping
  public String deleteCurrency(@RequestParam CurrencyEnum currency) {
    log.info("class CurrencyController method deleteCurrency: ");
    return currencyService.deleteCurrency(currency);
  }

}
