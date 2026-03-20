package com.javamastery.currency.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfiguration {

  @Value("${FIXER_API_URL}")
  private String fixerBaseUrl;

  @Value("${OPEN_EXCHANGE_RATES_URL}")
  private String openExchangeBaseUrl;

  @Value("${EXCHANGE_RATE1_URL}")
  private String exchangeRate1BaseUrl;

  @Value("${EXCHANGE_RATE2_URL}")
  private String exchangeRate2BaseUrl;

  @Bean
  public RestClient fixerApiRestClient() {
    return RestClient.builder()
        .baseUrl(fixerBaseUrl)
        .build();
  }

  @Bean
  public RestClient openExchangeApiRestClient() {
    return RestClient.builder()
        .baseUrl(openExchangeBaseUrl)
        .build();
  }

  @Bean
  public RestClient exchangeRateProvider1ApiRestClient() {
    return RestClient.builder()
        .baseUrl(exchangeRate1BaseUrl)
        .build();
  }

  @Bean
  public RestClient exchangeRateProvider2ApiRestClient() {
    return RestClient.builder()
        .baseUrl(exchangeRate2BaseUrl)
        .build();
  }

}
