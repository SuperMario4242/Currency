package com.javamastery.currency.config;

import com.javamastery.currency.utils.WebClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebClientConfiguration {

  @Bean
  public WebClientFactory webClientFactory() {
    return new WebClientFactory();
  }
}
