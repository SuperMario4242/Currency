package com.javamastery.currency.client;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.adapter.FixerResponseAdapter;
import com.javamastery.currency.dto.FixerClientResponse;
import com.javamastery.currency.helper.SymbolHelper;
import com.javamastery.currency.service.CurrencyService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class FixerApiClient implements ExternalClient {

  private static final String ACCESS_KEY = "access_key";
  private static final String GET_LATEST_CURRENCY_RATE_PATH = "/latest";
  private static final String TARGET_CURRENCIES = "symbols";

  @Value("${FIXER_API_KEY}")
  private String accessKey;
  private final RestClient fixerApiRestClient;
  private final CurrencyService currencyService;

  public Optional<CurrencyResponseAdapter> getClientResponse() {
    FixerClientResponse fixerClientResponse = fixerApiRestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(GET_LATEST_CURRENCY_RATE_PATH)
            .queryParam(ACCESS_KEY, accessKey)
            .queryParam(TARGET_CURRENCIES, SymbolHelper.getSymbols(currencyService))
            .build())
        .retrieve()
        .body(FixerClientResponse.class);
    return Optional.ofNullable(wrapResponseToFixerResponseAdapter(fixerClientResponse));
  }

  private FixerResponseAdapter wrapResponseToFixerResponseAdapter(
      FixerClientResponse fixerClientResponse) {
    return new FixerResponseAdapter(fixerClientResponse);
  }

}
