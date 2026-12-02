package com.example.prices.application.port.in;

import com.example.prices.domain.model.Price;
import java.time.LocalDateTime;

public interface GetApplicablePriceUseCase {

  Price getApplicablePrice(LocalDateTime applicationDate, String productId, Long brandId);
}
