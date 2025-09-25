package com.javamastery.currency.repository;

import com.javamastery.currency.entity.CurrencyEntity;
import java.util.Currency;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CurrencyRepository  extends JpaRepository<CurrencyEntity, Long> {

  void deleteAllByCurrencyIn(List<Currency> currencies);

  boolean existsByCurrencyIn(List<Currency> currencies);
}
