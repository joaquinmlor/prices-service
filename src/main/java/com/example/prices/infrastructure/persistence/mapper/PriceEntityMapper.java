package com.example.prices.infrastructure.persistence.mapper;

import com.example.prices.domain.model.Price;
import com.example.prices.infrastructure.persistence.model.PriceEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PriceEntityMapper {

  Price toDomain(PriceEntity entity);
}
