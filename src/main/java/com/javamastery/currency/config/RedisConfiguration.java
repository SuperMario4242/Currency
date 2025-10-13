package com.javamastery.currency.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javamastery.currency.entity.ExchangeRateEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@RequiredArgsConstructor
public class RedisConfiguration {

  private final ObjectMapper objectMapper;

  @Bean
  public RedisTemplate<String, ExchangeRateEntity> redisTemplate(RedisConnectionFactory factory) {
    RedisTemplate<String, ExchangeRateEntity> template = new RedisTemplate<>();
    template.setConnectionFactory(factory);
    Jackson2JsonRedisSerializer<ExchangeRateEntity> serializer =
        new Jackson2JsonRedisSerializer<>(objectMapper, ExchangeRateEntity.class);
    template.setKeySerializer(new StringRedisSerializer());
    template.setValueSerializer(serializer);
    template.setHashKeySerializer(new StringRedisSerializer());
    template.setHashValueSerializer(serializer);
    template.afterPropertiesSet();
    return template;
  }

}
