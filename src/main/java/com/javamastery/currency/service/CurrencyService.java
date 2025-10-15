package com.javamastery.currency.service;

import com.javamastery.currency.entity.CurrencyEntity;
import com.javamastery.currency.exception.CurrenciesAlreadyExistException;
import com.javamastery.currency.exception.CurrenciesDoNotExistException;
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

  private final CurrencyRepository currencyRepository;

  public List<Currency> getCurrencies() {
    log.info("class CurrencyService method getCurrencies gets list of supported currencies");
    return currencyRepository.findAll().stream()
        .map(CurrencyEntity::getCurrency)
        .toList();
  }

  @Transactional
  public boolean addCurrencies(List<Currency> currencies) {
    log.info("class CurrencyService method addCurrency adds currency to database");
    List<Currency> existingCurrencies = currencyRepository.findAll()
        .stream().map(CurrencyEntity::getCurrency).toList();

    List<Currency> currenciesThatAlreadyExist = currencies.stream()
        .filter(existingCurrencies::contains)
        .toList();

    if (!currenciesThatAlreadyExist.isEmpty()) {
      throw new CurrenciesAlreadyExistException("Currencies already exist: " + currenciesThatAlreadyExist);
    }

    List<CurrencyEntity> currencyEntities = currencies.stream()
        .filter(currency -> !existingCurrencies.contains(currency))
        .map(currency ->
            CurrencyEntity
                .builder()
                .currency(currency)
                .createdAt(LocalDateTime.now())
                .build())
        .toList();

    if (currencyEntities.isEmpty()) {
      log.info("No new currencies to add.");
      return false;
    }
    currencyRepository.saveAll(currencyEntities);
    log.info("Successfully added {} new currencies: {}", currencyEntities.size(), currencies);
    return true;
  }

  @Transactional
  public boolean deleteCurrencies(List<Currency> currencies) {
    log.info("class CurrencyService method deleteCurrency deletes currencies from database");
    List<Currency> existingCurrencies = currencyRepository.findAll()
        .stream().map(CurrencyEntity::getCurrency).toList();

    List<Currency> currencyThatDoNotExist = currencies.stream()
        .filter(currency -> !existingCurrencies.contains(currency))
        .toList();

    if (!currencyThatDoNotExist.isEmpty()) {
      throw new CurrenciesDoNotExistException("Currencies do not exist: " + currencyThatDoNotExist);
    }

    currencyRepository.deleteAllByCurrencyIn(currencies);
    log.info("Successfully deleted {} currencies: {}", currencies.size(), currencies);
    return true;
  }

}
