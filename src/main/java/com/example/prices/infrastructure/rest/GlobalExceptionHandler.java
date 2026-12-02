package com.example.prices.infrastructure.rest;

import com.example.prices.domain.exception.PriceNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(ConstraintViolationException.class)
  ProblemDetail handleConstraintViolation(final ConstraintViolationException exception) {
    final String detail =
        exception.getConstraintViolations().stream()
            .map(GlobalExceptionHandler::describe)
            .sorted()
            .collect(Collectors.joining(", "));
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
  }

  @ExceptionHandler(PriceNotFoundException.class)
  ProblemDetail handlePriceNotFound(final PriceNotFoundException exception) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
  }

  @ExceptionHandler(Exception.class)
  ProblemDetail handleUnexpected(final Exception exception) {
    log.error("Unexpected error", exception);
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
  }

  private static String describe(final ConstraintViolation<?> violation) {
    return getName(violation) + ": " + violation.getMessage();
  }

  private static String getName(final ConstraintViolation<?> violation) {
    // The path is "method.parameter" (like "getPrice.brandId"): the parameter is the last node
    return StreamSupport.stream(violation.getPropertyPath().spliterator(), false)
        .reduce((first, second) -> second)
        .orElseThrow()
        .getName();
  }
}
