package com.example.prices.infrastructure.persistence;

import com.example.prices.infrastructure.persistence.model.PriceEntity;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceJpaRepository extends JpaRepository<PriceEntity, UUID> {

  Optional<PriceEntity>
      findFirstByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByPriorityDesc(
          String productId, Long brandId, LocalDateTime startDate, LocalDateTime endDate);
}
