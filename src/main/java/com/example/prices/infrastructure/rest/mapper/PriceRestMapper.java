package com.example.prices.infrastructure.rest.mapper;

import com.example.prices.domain.model.Price;
import com.example.prices.infrastructure.rest.dto.PriceResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PriceRestMapper {

  PriceResponse toResponse(Price price);
}
