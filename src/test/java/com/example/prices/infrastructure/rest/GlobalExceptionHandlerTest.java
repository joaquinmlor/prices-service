package com.example.prices.infrastructure.rest;

import static com.example.prices.util.PriceFixtures.APPLICATION_DATE;
import static com.example.prices.util.PriceFixtures.BRAND_ID;
import static com.example.prices.util.PriceFixtures.PRODUCT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.prices.domain.exception.PriceNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ProblemDetail;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  @DisplayName("Should return 400 naming the parameter and the violation message")
  void handleConstraintViolation_whenOneViolation_returns400() {
    // Given
    final ConstraintViolationException exception =
        new ConstraintViolationException(
            Set.of(mockConstraintViolation("brandId", "must be greater than or equal to 1")));

    // When
    final ProblemDetail result = handler.handleConstraintViolation(exception);

    // Then
    assertThat(result.getStatus()).isEqualTo(400);
    assertThat(result.getDetail()).isEqualTo("brandId: must be greater than or equal to 1");
  }

  @Test
  @DisplayName("Should return 400 joining the violations sorted by parameter")
  void handleConstraintViolation_whenSeveralViolations_returns400SortedByParameter() {
    // Given
    final ConstraintViolation<?> productIdViolation =
        mockConstraintViolation("productId", "must not be null");
    final ConstraintViolation<?> brandIdViolation =
        mockConstraintViolation("brandId", "must be greater than or equal to 1");
    final ConstraintViolationException exception = mock(ConstraintViolationException.class);
    when(exception.getConstraintViolations())
        .thenReturn(new LinkedHashSet<>(List.of(productIdViolation, brandIdViolation)));

    // When
    final ProblemDetail result = handler.handleConstraintViolation(exception);

    // Then
    assertThat(result.getStatus()).isEqualTo(400);
    assertThat(result.getDetail())
        .isEqualTo("brandId: must be greater than or equal to 1, productId: must not be null");
  }

  @Test
  @DisplayName("Should return 404 with the exception message")
  void handlePriceNotFound_whenPriceNotFound_returns404() {
    // Given
    final PriceNotFoundException exception =
        new PriceNotFoundException(APPLICATION_DATE, PRODUCT_ID, BRAND_ID);

    // When
    final ProblemDetail result = handler.handlePriceNotFound(exception);

    // Then
    assertThat(result.getStatus()).isEqualTo(404);
    assertThat(result.getDetail())
        .isEqualTo("No applicable price for productId=35455, brandId=1 at 2020-06-14T10:00:00");
  }

  @Test
  @DisplayName("Should return 500 with a generic detail and without leaking the exception")
  void handleUnexpected_whenUnexpectedError_returns500() {
    // Given
    final Exception exception = new RuntimeException("error");

    // When
    final ProblemDetail result = handler.handleUnexpected(exception);

    // Then
    assertThat(result.getStatus()).isEqualTo(500);
    assertThat(result.getDetail()).isEqualTo("An unexpected error occurred");
  }

  private static ConstraintViolation<?> mockConstraintViolation(
      final String parameterName,
      final String message) {

    final ConstraintViolation<?> violation = mock(ConstraintViolation.class);
    final Path path = mock(Path.class);
    final Path.Node methodNode = mock(Path.Node.class);
    final Path.Node parameterNode = mock(Path.Node.class);

    when(violation.getPropertyPath()).thenReturn(path);
    when(path.spliterator()).thenReturn(List.of(methodNode, parameterNode).spliterator());
    when(parameterNode.getName()).thenReturn(parameterName);
    when(violation.getMessage()).thenReturn(message);

    return violation;
  }
}
