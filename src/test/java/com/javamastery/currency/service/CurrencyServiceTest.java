package com.javamastery.currency.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.adapter.FixerResponseAdapter;
import com.javamastery.currency.adapter.OpenExchangeResponseAdapter;
import com.javamastery.currency.client.ExternalClient;
import com.javamastery.currency.client.FixerApiClient;
import com.javamastery.currency.client.OpenExchangeClient;
import com.javamastery.currency.dto.FixerClientResponse;
import com.javamastery.currency.dto.OpenExchangeClientResponse;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
class CurrencyServiceTest {

  private CurrencyService service;

  private ExternalClient client1;
  private ExternalClient client2;
  @BeforeEach
  void setUp() {
    client1 = mock(FixerApiClient.class);
    client2 = mock(OpenExchangeClient.class);
    service = new CurrencyService(List.of(client1, client2));
  }

  @Test
  void testGetCurrencies() {
   List<Currency> result = service.getCurrencies();
    assertThat(result.get(0)).isEqualTo(Currency.getInstance("CAD"));
    assertThat(result.get(1)).isEqualTo(Currency.getInstance("CHF"));
    assertThat(result.get(2)).isEqualTo(Currency.getInstance("EUR"));
    assertThat(result.get(3)).isEqualTo(Currency.getInstance("GBP"));
  }

  @Test
  void testGetCurrencyById() {
    String result = service.getCurrencyById(5);
    assertEquals("Currency with id: 5", result);
  }

  @Test
  void testAddCurrency() {
    String result = service.addCurrency(Currency.getInstance("JPY"));
    assertEquals("Currency JPY added successfully", result);
  }

  @Test
  void testUpdateCurrency() {
    String result = service.updateCurrency(Currency.getInstance("EUR"));
    assertEquals("Currency EUR updated successfully", result);
  }

  @Test
  void testDeleteCurrency() {
    String result = service.deleteCurrency(Currency.getInstance("GBP"));
    assertEquals("Currency GBP deleted successfully", result);
  }

  @Test
  void testGetExchangeRates() {

    Map<String,Double> rates = new HashMap<>();
    rates.put("USD",100.0);
    rates.put("EUR",200.0);
    rates.put("GBP",300.0);
    rates.put("JPY",400.0);

    FixerClientResponse fixerClientResponse = FixerClientResponse.builder()
        .success(true)
        .base("USD")
        .timestamp(1757944841)
        .rates(rates)
        .build();

    FixerResponseAdapter response1 = new FixerResponseAdapter(fixerClientResponse);

    OpenExchangeClientResponse openExchangeClientResponse = OpenExchangeClientResponse.builder()
        .base("USD")
        .timestamp(1757944841)
        .rates(rates)
        .build();

    OpenExchangeResponseAdapter response2 = new OpenExchangeResponseAdapter(openExchangeClientResponse);

    when(client1.getClientResponse()).thenReturn(Optional.of(response1));
    when(client2.getClientResponse()).thenReturn(Optional.of(response2));

    Set<CurrencyResponseAdapter> result = service.getExchangeRates();

    assertThat(result).containsExactlyInAnyOrder(response1, response2);
    verify(client1).getClientResponse();
    verify(client2).getClientResponse();

  }
}
