package com.example.prices.util;

import com.example.prices.domain.model.Price;
import com.example.prices.infrastructure.persistence.model.PriceEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public final class PriceFixtures {

  public static final String PRODUCT_ID = "35455";
  public static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
  public static final Long BRAND_ID = 1L;
  public static final LocalDateTime APPLICATION_DATE = LocalDateTime.of(2020, 6, 14, 10, 0, 0);

  private PriceFixtures() {}

  public static Price price() {
    return new Price(
        PRODUCT_ID,
        BRAND_ID,
        1,
        LocalDateTime.of(2020, 6, 14, 0, 0, 0),
        LocalDateTime.of(2020, 12, 31, 23, 59, 59),
        new BigDecimal("35.50"),
        "EUR");
  }

  public static PriceEntity priceEntity() {
    final PriceEntity entity = new PriceEntity();
    entity.setId(ID);
    entity.setBrandId(BRAND_ID);
    entity.setStartDate(LocalDateTime.of(2020, 6, 14, 0, 0, 0));
    entity.setEndDate(LocalDateTime.of(2020, 12, 31, 23, 59, 59));
    entity.setPriceList(1);
    entity.setProductId(PRODUCT_ID);
    entity.setPriority(0);
    entity.setPrice(new BigDecimal("35.50"));
    entity.setCurrency("EUR");
    return entity;
  }
}
