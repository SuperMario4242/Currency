package com.javamastery.currency.client;

import com.javamastery.currency.dto.CurrencyResponse;
import com.javamastery.currency.utils.WebClientFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class FixerApiClient {

  @Value("${FIXER_API_KEY}")
  private String accessKey;

  @Value("${FIXER_API_URL}")
  private String baseUrl;

  private final WebClientFactory webClientFactory;

  private WebClient getClient() {
    return webClientFactory.createClient(baseUrl);
  }

  public Mono<CurrencyResponse> getClientResponse(){
    return getClient().get()
        .uri(uriBuilder -> uriBuilder
            .scheme("https")
            .path("/latest")
            .queryParam("access_key", accessKey)
            .build())
        .retrieve()
        .bodyToMono(CurrencyResponse.class);
  }
}
