package com.javamastery.currency.service;

import static com.javamastery.currency.dto.CurrencyEnum.CAD;
import static com.javamastery.currency.dto.CurrencyEnum.CHF;
import static com.javamastery.currency.dto.CurrencyEnum.EUR;
import static com.javamastery.currency.dto.CurrencyEnum.GBP;

import com.javamastery.currency.client.FixerApiClient;
import com.javamastery.currency.client.OpenExchangeClient;
import com.javamastery.currency.dto.CurrencyEnum;
import com.javamastery.currency.dto.CurrencyResponse;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CurrencyService {


  private final FixerApiClient fixerApiClient;

  private final OpenExchangeClient openExchangeClient;

  public Set<CurrencyResponse> getCurrencies() {
    Map<Currency, Double> rates = new HashMap<>();
    rates.put(Currency.getInstance("CAD"), 1.260046);
    rates.put(Currency.getInstance("CHF"), 0.933058);
    rates.put(Currency.getInstance("EUR"), 0.806942);
    rates.put(Currency.getInstance("GBP"), 0.719154);

    log.info("class CurrencyService method getCurrencies");
    CurrencyResponse response = CurrencyResponse.builder()
        .success(true)
        .base(Currency.getInstance("USD"))
        .date(LocalDateTime.of(2025, 9, 5, 14, 30, 45))
        .rates(rates).build();
    Set<CurrencyResponse> currencies = new HashSet<>();
    currencies.add(response);
    return currencies;
  }

  public String getCurrencyById(Integer id) {
    log.info("class CurrencyService method getCurrencyById");
    return "Currency with id: " + id;
  }

  public String addCurrency(CurrencyEnum currency) {
    log.info("class CurrencyService method addCurrency");
    return "Currency " + currency.toString() + " added successfully";
  }

  public String updateCurrency(CurrencyEnum currency) {
    log.info("class CurrencyService method updateCurrency");
    return "Currency " + currency.toString() + " updated successfully";
  }

  public String deleteCurrency(CurrencyEnum currency) {
    log.info("CurrencyService deleteCurrency");
    return "Currency " + currency.toString() + " deleted successfully";
  }

  public Set<CurrencyResponse> getCurrenciesFromFixerApi() {
    Set<CurrencyResponse> currencies = new HashSet<>();
    CurrencyResponse currencyResponse = fixerApiClient.getClientResponse().block();
    currencies.add(currencyResponse);
    return currencies;
  }

  public Set<CurrencyResponse> getCurrenciesFromOpenExchangeApi() {
    Set<CurrencyResponse> currencies = new HashSet<>();
    CurrencyResponse currencyResponse = openExchangeClient.getClientResponse().block();
    currencies.add(currencyResponse);
    return currencies;
  }

}
