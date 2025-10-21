package com.javamastery.currency.client;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.adapter.OpenExchangeResponseAdapter;
import com.javamastery.currency.dto.OpenExchangeClientResponse;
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
public class OpenExchangeClient implements ExternalClient {

  private static final String APP_ID = "app_id";
  private static final String GET_LATEST_CURRENCY_RATE_PATH = "/latest.json";
  private static final String TARGET_CURRENCIES = "symbols";

  @Value("${OPEN_EXCHANGE_RATES_API_KEY}")
  private String appId;
  private final RestClient openExchangeApiRestClient;
  private final CurrencyService currencyService;

  public Optional<CurrencyResponseAdapter> getClientResponse() {
    OpenExchangeClientResponse openExchangeClientResponse = openExchangeApiRestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(GET_LATEST_CURRENCY_RATE_PATH)
            .queryParam(APP_ID, appId)
            .queryParam(TARGET_CURRENCIES, SymbolHelper.getSymbols(currencyService))
            .build())
        .retrieve()
        .body(OpenExchangeClientResponse.class);

    return Optional.ofNullable(wrapResponseToOpenExchangeResponseAdapter(openExchangeClientResponse));
  }

  private OpenExchangeResponseAdapter wrapResponseToOpenExchangeResponseAdapter(OpenExchangeClientResponse openExchangeClientResponse) {
    return new OpenExchangeResponseAdapter(openExchangeClientResponse);
  }

}
