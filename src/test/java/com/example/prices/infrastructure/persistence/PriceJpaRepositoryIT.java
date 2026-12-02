package com.example.prices.infrastructure.persistence;

import static com.example.prices.util.PriceFixtures.BRAND_ID;
import static com.example.prices.util.PriceFixtures.PRODUCT_ID;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.prices.infrastructure.persistence.model.PriceEntity;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@RequiredArgsConstructor
class PriceJpaRepositoryIT {

  private final PriceJpaRepository repository;

  static Stream<Arguments> applicableDates() {
    return Stream.of(
        Arguments.of(LocalDateTime.of(2020, 6, 14, 10, 0, 0), 1),
        Arguments.of(LocalDateTime.of(2020, 6, 14, 16, 0, 0), 2),
        Arguments.of(LocalDateTime.of(2020, 6, 14, 21, 0, 0), 1),
        Arguments.of(LocalDateTime.of(2020, 6, 15, 10, 0, 0), 3),
        Arguments.of(LocalDateTime.of(2020, 6, 16, 21, 0, 0), 4),
        Arguments.of(LocalDateTime.of(2020, 6, 14, 0, 0, 0), 1),
        Arguments.of(LocalDateTime.of(2020, 6, 14, 15, 0, 0), 2),
        Arguments.of(LocalDateTime.of(2020, 6, 14, 18, 30, 0), 2),
        Arguments.of(LocalDateTime.of(2020, 6, 14, 18, 30, 1), 1),
        Arguments.of(LocalDateTime.of(2020, 6, 15, 11, 0, 0), 3),
        Arguments.of(LocalDateTime.of(2020, 12, 31, 23, 59, 59), 4));
  }

  static Stream<Arguments> notApplicable() {
    return Stream.of(
        Arguments.of(LocalDateTime.of(2020, 6, 13, 23, 59, 59), "35455", 1L),
        Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0, 0), "35455", 1L),
        Arguments.of(LocalDateTime.of(2020, 6, 14, 10, 0, 0), "99999", 1L),
        Arguments.of(LocalDateTime.of(2020, 6, 14, 10, 0, 0), "35455", 2L));
  }

  @ParameterizedTest
  @MethodSource("applicableDates")
  @DisplayName("Should return the expected price list for the initial data")
  void findApplicable_whenDateCovered_returnsExpectedPriceList(
      final LocalDateTime date,
      final int expectedPriceList) {

    // When
    final Optional<PriceEntity> result = find(date, PRODUCT_ID, BRAND_ID);

    // Then
    assertThat(result).get().extracting(PriceEntity::getPriceList).isEqualTo(expectedPriceList);
  }

  @ParameterizedTest
  @MethodSource("notApplicable")
  @DisplayName("Should return empty when no price applies")
  void findApplicable_whenNoPriceApplies_returnsEmpty(
      final LocalDateTime date,
      final String productId,
      final Long brandId) {

    // When
    final Optional<PriceEntity> result = find(date, productId, brandId);

    // Then
    assertThat(result).isEmpty();
  }

  private Optional<PriceEntity> find(
      final LocalDateTime date,
      final String productId,
      final Long brandId) {

    return repository
        .findFirstByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByPriorityDesc(
            productId, brandId, date, date);
  }
}
