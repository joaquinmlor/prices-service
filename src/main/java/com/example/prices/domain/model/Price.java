package com.example.prices.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Price(
    String productId,
    Long brandId,
    Integer priceList,
    LocalDateTime startDate,
    LocalDateTime endDate,
    BigDecimal price,
    String currency) {}
