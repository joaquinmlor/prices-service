package com.example.prices.application.service;

import com.example.prices.application.port.in.GetApplicablePriceUseCase;
import com.example.prices.application.port.out.PriceRepository;
import com.example.prices.domain.exception.PriceNotFoundException;
import com.example.prices.domain.model.Price;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PriceService implements GetApplicablePriceUseCase {

  private final PriceRepository repository;

  @Override
  public Price getApplicablePrice(
      final LocalDateTime applicationDate,
      final String productId,
      final Long brandId) {

    return repository
        .findApplicablePrice(applicationDate, productId, brandId)
        .orElseThrow(() -> new PriceNotFoundException(applicationDate, productId, brandId));
  }
}
