package com.example.prices.application.service;

import static com.example.prices.util.PriceFixtures.APPLICATION_DATE;
import static com.example.prices.util.PriceFixtures.BRAND_ID;
import static com.example.prices.util.PriceFixtures.PRODUCT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.prices.application.port.out.PriceRepository;
import com.example.prices.domain.exception.PriceNotFoundException;
import com.example.prices.domain.model.Price;
import com.example.prices.util.PriceFixtures;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PriceServiceTest {

  @Mock
  private PriceRepository repository;

  @InjectMocks
  private PriceService service;

  @Test
  @DisplayName("Should return the price provided by the repository")
  void getApplicablePrice_whenPortReturnsPrice_returnsPrice() {
    // Given
    final Price expected = PriceFixtures.price();
    when(repository.findApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID))
        .thenReturn(Optional.of(expected));

    // When
    final Price result = service.getApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID);

    // Then
    assertThat(result).isEqualTo(expected);
    verify(repository).findApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID);
  }

  @Test
  @DisplayName("Should throw PriceNotFoundException when the repository returns no price")
  void getApplicablePrice_whenPortReturnsEmpty_throwsPriceNotFoundException() {
    // Given
    when(repository.findApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID))
        .thenReturn(Optional.empty());

    // When / Then
    assertThatThrownBy(() -> service.getApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID))
        .isInstanceOf(PriceNotFoundException.class)
        .hasMessage("No applicable price for productId=35455, brandId=1 at 2020-06-14T10:00:00");
  }
}
