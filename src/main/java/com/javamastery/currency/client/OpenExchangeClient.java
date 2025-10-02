package com.javamastery.currency.client;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.adapter.OpenExchangeResponseAdapter;
import com.javamastery.currency.dto.OpenExchangeClientResponse;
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

  @Value("${OPEN_EXCHANGE_RATES_API_KEY}")
  private String appId;
  private final RestClient openExchangeApiRestClient;

  public Optional<CurrencyResponseAdapter> getClientResponse() {
    OpenExchangeClientResponse openExchangeClientResponse = openExchangeApiRestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path(GET_LATEST_CURRENCY_RATE_PATH)
            .queryParam(APP_ID, appId)
            .build())
        .retrieve()
        .body(OpenExchangeClientResponse.class);

    return Optional.of(new OpenExchangeResponseAdapter(openExchangeClientResponse));
  }
}
