package com.javamastery.currency.utils;

import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import javax.net.ssl.SSLException;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

public class WebClientFactory {

  public WebClient createClient(String baseUrl) {
    HttpClient httpClient = HttpClient.create()
        .secure(sslContextSpec -> {
          try {
            sslContextSpec.sslContext(
                SslContextBuilder.forClient()
                    .trustManager(InsecureTrustManagerFactory.INSTANCE)
                    .build()
            );
          } catch (SSLException e) {
            throw new RuntimeException("Failed to configure SSL context", e);
          }
        });

    return WebClient.builder()
        .baseUrl(baseUrl)
        .clientConnector(new ReactorClientHttpConnector(httpClient))
        .build();
  }
}
