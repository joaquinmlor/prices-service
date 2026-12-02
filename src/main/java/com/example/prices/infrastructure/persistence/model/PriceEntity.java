package com.example.prices.infrastructure.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Entity
@Table(name = "PRICES")
@Data
public class PriceEntity {

  @Id
  private UUID id;
  private Long brandId;
  private LocalDateTime startDate;
  private LocalDateTime endDate;
  private Integer priceList;
  private String productId;
  private Integer priority;
  private BigDecimal price;
  @Column(name = "CURR")
  private String currency;
}
