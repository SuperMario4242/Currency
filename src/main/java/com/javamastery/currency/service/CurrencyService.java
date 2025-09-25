package com.javamastery.currency.service;

import com.javamastery.currency.entity.CurrencyEntity;
import com.javamastery.currency.repository.CurrencyRepository;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CurrencyService {

  private final CurrencyRepository currencyRepository;

  private static final String CURRENCY = "Currency/Currencies ";

  public List<Currency> getCurrencies() {
    log.info("class CurrencyService method getCurrencies gets list of supported currencies");
    return currencyRepository.findAll().stream()
        .map(CurrencyEntity::getCurrency)
        .toList();
  }
  @Transactional
  public String addCurrencies(List<Currency> currencies) {
    log.info("class CurrencyService method addCurrency adds currency to list");
    List<Currency> existingCurrencies = currencyRepository.findAll()
        .stream().map(CurrencyEntity::getCurrency).toList();

    List<CurrencyEntity> currencyEntities = currencies.stream()
        .filter(currency -> !existingCurrencies.contains(currency))
        .map(currency -> new CurrencyEntity(null, currency, Instant.now()))
        .toList();

    if (!currencyEntities.isEmpty()) {
      currencyRepository.saveAll(currencyEntities);
      log.info("New currencies added successfully");
      return CURRENCY + currencies + " added successfully";
    }

    return CURRENCY + currencies + " already exists";
  }

  @Transactional
  public String deleteCurrencies(List<Currency>  currencies) {

    if (currencies.isEmpty()) {
     throw new IllegalArgumentException("Currencies are empty");
    }

    if (!currencyRepository.existsByCurrencyIn(currencies)) {
      throw new IllegalArgumentException("Currencies do not exists");
    }

    currencyRepository.deleteAllByCurrencyIn(currencies);

    log.info("class CurrencyService method deleteCurrency deletes currencies from list");
    return CURRENCY + currencies + " deleted successfully";
  }

}
