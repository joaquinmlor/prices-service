package com.example.prices.infrastructure.rest;

import com.example.prices.application.port.in.GetApplicablePriceUseCase;
import com.example.prices.infrastructure.rest.api.PricesApi;
import com.example.prices.infrastructure.rest.dto.PriceResponse;
import com.example.prices.infrastructure.rest.mapper.PriceRestMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PriceController implements PricesApi {

  private final GetApplicablePriceUseCase useCase;
  private final PriceRestMapper mapper;

  @Override
  public ResponseEntity<PriceResponse> getPrice(
      final LocalDateTime applicationDate,
      final String productId,
      final Long brandId) {

    return ResponseEntity.ok(
        mapper.toResponse(useCase.getApplicablePrice(applicationDate, productId, brandId)));
  }
}
