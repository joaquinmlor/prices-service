package com.example.prices.infrastructure.adapter;

import com.example.prices.application.port.out.PriceRepository;
import com.example.prices.domain.model.Price;
import com.example.prices.infrastructure.persistence.PriceJpaRepository;
import com.example.prices.infrastructure.persistence.mapper.PriceEntityMapper;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PriceRepositoryAdapter implements PriceRepository {

  private final PriceJpaRepository repository;
  private final PriceEntityMapper mapper;

  @Override
  public Optional<Price> findApplicablePrice(
      final LocalDateTime applicationDate,
      final String productId,
      final Long brandId) {

    return repository
        .findFirstByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByPriorityDesc(
            productId, brandId, applicationDate, applicationDate)
        .map(mapper::toDomain);
  }
}
