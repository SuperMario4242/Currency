package com.javamastery.currency.service;

import com.javamastery.currency.entity.CurrencyEntity;
import com.javamastery.currency.repository.CurrencyRepository;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CurrencyService {

  private static final String CURRENCY = "Currency/Currencies ";
  private final CurrencyRepository currencyRepository;

  public List<Currency> getCurrencies() {
    log.info("class CurrencyService method getCurrencies gets list of supported currencies");
    return currencyRepository.findAll().stream()
        .map(CurrencyEntity::getCurrency)
        .toList();
  }

  @Transactional
  public String addCurrencies(List<Currency> currencies) {
    log.info("class CurrencyService method addCurrency adds currency to database");
    List<Currency> existingCurrencies = currencyRepository.findAll()
        .stream().map(CurrencyEntity::getCurrency).toList();

    List<CurrencyEntity> currencyEntities = currencies.stream()
        .filter(currency -> !existingCurrencies.contains(currency))
        .map(currency -> new CurrencyEntity(null, currency, LocalDateTime.now()))
        .toList();

    if (!currencyEntities.isEmpty()) {
      currencyRepository.saveAll(currencyEntities);
      log.info("New currencies added successfully");
      return CURRENCY + currencies + " added successfully";
    }

    return CURRENCY + currencies + " already exists";
  }

  @Transactional
  public String deleteCurrencies(List<Currency> currencies) {

    if (currencies.isEmpty()) {
      throw new IllegalArgumentException("Currencies are empty");
    }

    if (!currencyRepository.existsByCurrencyIn(currencies)) {
      throw new IllegalArgumentException("Currencies do not exists");
    }

    currencyRepository.deleteAllByCurrencyIn(currencies);

    log.info("class CurrencyService method deleteCurrency deletes currencies from database");
    return CURRENCY + currencies + " deleted successfully";
  }

}
