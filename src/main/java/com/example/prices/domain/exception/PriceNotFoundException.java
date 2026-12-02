package com.example.prices.domain.exception;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PriceNotFoundException extends RuntimeException {

  public PriceNotFoundException(
      final LocalDateTime applicationDate,
      final String productId,
      final Long brandId) {

    super(
        "No applicable price for productId="
            + productId
            + ", brandId="
            + brandId
            + " at "
            + applicationDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
  }
}
