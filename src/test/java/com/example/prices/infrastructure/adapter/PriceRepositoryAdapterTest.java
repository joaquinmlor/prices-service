package com.example.prices.infrastructure.adapter;

import static com.example.prices.util.PriceFixtures.APPLICATION_DATE;
import static com.example.prices.util.PriceFixtures.BRAND_ID;
import static com.example.prices.util.PriceFixtures.PRODUCT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.prices.domain.model.Price;
import com.example.prices.infrastructure.persistence.PriceJpaRepository;
import com.example.prices.infrastructure.persistence.mapper.PriceEntityMapperImpl;
import com.example.prices.util.PriceFixtures;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PriceRepositoryAdapterTest {

  @Mock
  private PriceJpaRepository repository;

  private PriceRepositoryAdapter adapter;

  @BeforeEach
  void setUp() {
    adapter = new PriceRepositoryAdapter(repository, new PriceEntityMapperImpl());
  }

  @Test
  @DisplayName("Should map the entity to the domain price using applicationDate as both bounds")
  void findApplicablePrice_whenEntityFound_returnsMappedPrice() {
    // Given
    when(repository
            .findFirstByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByPriorityDesc(
                PRODUCT_ID, BRAND_ID, APPLICATION_DATE, APPLICATION_DATE))
        .thenReturn(Optional.of(PriceFixtures.priceEntity()));

    // When
    final Optional<Price> result =
        adapter.findApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID);

    // Then
    assertThat(result).get().usingRecursiveComparison().isEqualTo(PriceFixtures.price());
    verify(repository)
        .findFirstByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByPriorityDesc(
            PRODUCT_ID, BRAND_ID, APPLICATION_DATE, APPLICATION_DATE);
  }

  @Test
  @DisplayName("Should return empty when the repository finds nothing")
  void findApplicablePrice_whenNoEntity_returnsEmpty() {
    // Given
    when(repository
            .findFirstByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByPriorityDesc(
                PRODUCT_ID, BRAND_ID, APPLICATION_DATE, APPLICATION_DATE))
        .thenReturn(Optional.empty());

    // When
    final Optional<Price> result =
        adapter.findApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID);

    // Then
    assertThat(result).isEmpty();
  }
}
