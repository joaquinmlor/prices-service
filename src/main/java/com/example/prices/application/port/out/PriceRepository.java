package com.example.prices.application.port.out;

import com.example.prices.domain.model.Price;
import java.time.LocalDateTime;
import java.util.Optional;

public interface PriceRepository {

  Optional<Price> findApplicablePrice(
      LocalDateTime applicationDate, String productId, Long brandId);
}
