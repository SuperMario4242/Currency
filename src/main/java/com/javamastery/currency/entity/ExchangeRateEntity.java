package com.javamastery.currency.entity;

import com.javamastery.currency.model.ExternalExchangeProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "exchange_rate")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class ExchangeRateEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(nullable = false, name = "from_currency")
  private Currency fromCurrency;

  @Column(nullable = false, name = "to_currency")
  private Currency toCurrency;

  @Column(nullable = false, name = "rate")
  private BigDecimal rate;

  @Column(nullable = false, name = "timestamp")
  private LocalDateTime timestamp;

  @Column(nullable = false, name = "external_provider")
  @Enumerated(EnumType.STRING)
  private ExternalExchangeProvider externalProvider;

}
