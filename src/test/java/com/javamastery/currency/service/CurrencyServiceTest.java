package com.javamastery.currency.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

import com.javamastery.currency.entity.CurrencyEntity;
import com.javamastery.currency.repository.CurrencyRepository;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@RequiredArgsConstructor
@ExtendWith(MockitoExtension.class)
class CurrencyServiceTest {

  @InjectMocks
  private CurrencyService currencyService;

  @Mock
  private CurrencyRepository currencyRepository;

  @Test
  void shouldReturnListOfCurrenciesWhenApiReturnValidData() {
    when(currencyRepository.findAll()).thenReturn(List.of(
        new CurrencyEntity(1L, Currency.getInstance("CAD"), LocalDateTime.now()),
        new CurrencyEntity(2L, Currency.getInstance("CHF"), LocalDateTime.now()),
        new CurrencyEntity(3L, Currency.getInstance("EUR"), LocalDateTime.now()),
        new CurrencyEntity(4L, Currency.getInstance("GBP"), LocalDateTime.now())
    ));
    List<Currency> result = currencyService.getCurrencies();
    assertThat(result.get(0)).isEqualTo(Currency.getInstance("CAD"));
    assertThat(result.get(1)).isEqualTo(Currency.getInstance("CHF"));
    assertThat(result.get(2)).isEqualTo(Currency.getInstance("EUR"));
    assertThat(result.get(3)).isEqualTo(Currency.getInstance("GBP"));
  }

  @Test
  void shouldAddCurrencyToListAndReturnLogMessageIfOperationIsValid() {

    when(currencyRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
    String result = currencyService.addCurrencies(List.of(Currency.getInstance("JPY")));
    assertEquals("Currency/Currencies [JPY] added successfully", result);
  }

  @Test
  void shouldDeleteCurrencyFromListAndReturnLogMessageIfOperationIsValid() {
    when(currencyRepository.existsByCurrencyIn(List.of(Currency.getInstance("GBP")))).thenReturn(
        true);
    String result = currencyService.deleteCurrencies(List.of(Currency.getInstance("GBP")));
    assertEquals("Currency/Currencies [GBP] deleted successfully", result);
  }

}
