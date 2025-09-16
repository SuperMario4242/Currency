package com.javamastery.currency.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.web.client.RestClientSsl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfiguration {

  @Value("${FIXER_API_URL}")
  private String fixerBaseUrl;

  @Value("${OPEN_EXCHANGE_RATES_URL}")
  private String openExchangeBaseUrl;

  @Bean
  public RestClient fixerApiRestClient(RestClientSsl restClientSsl) {
    return RestClient.builder()
        .baseUrl(fixerBaseUrl)
        .apply(restClientSsl.fromBundle("myApiBundle"))
        .build();
  }

  @Bean
  public RestClient openExchangeApiRestClient(RestClientSsl restClientSsl) {
    return RestClient.builder()
        .baseUrl(openExchangeBaseUrl)
        .apply(restClientSsl.fromBundle("myApiBundle"))
        .build();
  }

}
