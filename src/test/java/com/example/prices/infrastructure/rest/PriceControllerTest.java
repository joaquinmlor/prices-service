package com.example.prices.infrastructure.rest;

import static com.example.prices.util.PriceFixtures.APPLICATION_DATE;
import static com.example.prices.util.PriceFixtures.BRAND_ID;
import static com.example.prices.util.PriceFixtures.PRODUCT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.prices.application.port.in.GetApplicablePriceUseCase;
import com.example.prices.domain.exception.PriceNotFoundException;
import com.example.prices.infrastructure.rest.mapper.PriceRestMapperImpl;
import com.example.prices.util.PriceFixtures;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(PriceController.class)
@Import(PriceRestMapperImpl.class)
@RequiredArgsConstructor
class PriceControllerTest {

  private static final String PRICES_PATH = "/prices";

  private final MockMvc mockMvc;

  @MockitoBean
  private GetApplicablePriceUseCase useCase;

  @Test
  @DisplayName("Should return 200 with the seven price fields and no id")
  void getPrice_whenPriceFound_returns200() throws Exception {
    // Given
    when(useCase.getApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID))
        .thenReturn(PriceFixtures.price());

    // When
    final MvcResult result =
        mockMvc
            .perform(
                get(PRICES_PATH)
                    .param("applicationDate", "2020-06-14T10:00:00")
                    .param("productId", "35455")
                    .param("brandId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.productId").value("35455"))
            .andExpect(jsonPath("$.brandId").value(1))
            .andExpect(jsonPath("$.priceList").value(1))
            .andExpect(jsonPath("$.startDate").value("2020-06-14T00:00:00"))
            .andExpect(jsonPath("$.endDate").value("2020-12-31T23:59:59"))
            .andExpect(jsonPath("$.price").value(35.50))
            .andExpect(jsonPath("$.currency").value("EUR"))
            .andExpect(jsonPath("$.id").doesNotExist())
            .andReturn();

    // Then
    assertThat(result.getResponse().getContentAsString()).contains("\"price\":35.50");
    verify(useCase).getApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID);
  }

  @Test
  @DisplayName("Should return 404 problem detail when no price is applicable")
  void getPrice_whenPriceNotFound_returns404() throws Exception {
    // Given
    when(useCase.getApplicablePrice(APPLICATION_DATE, PRODUCT_ID, BRAND_ID))
        .thenThrow(new PriceNotFoundException(APPLICATION_DATE, PRODUCT_ID, BRAND_ID));

    // When / Then
    mockMvc
        .perform(
            get(PRICES_PATH)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", "35455")
                .param("brandId", "1"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.title").value("Not Found"))
        .andExpect(
            jsonPath("$.detail")
                .value(
                    "No applicable price for productId=35455, brandId=1 at 2020-06-14T10:00:00"));
  }

  @Test
  @DisplayName("Should return 404 and not 400 when ids are at the lower valid limit")
  void getPrice_whenIdsEqualOne_returns404() throws Exception {
    // Given
    when(useCase.getApplicablePrice(any(), any(), any()))
        .thenThrow(new PriceNotFoundException(APPLICATION_DATE, "1", 1L));

    // When / Then
    mockMvc
        .perform(
            get(PRICES_PATH)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", "1")
                .param("brandId", "1"))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Should accept a non-numeric productId and return 404 when it does not exist")
  void getPrice_whenProductIdIsNotNumeric_returns404() throws Exception {
    // Given
    when(useCase.getApplicablePrice(APPLICATION_DATE, "abc", BRAND_ID))
        .thenThrow(new PriceNotFoundException(APPLICATION_DATE, "abc", BRAND_ID));

    // When / Then
    mockMvc
        .perform(
            get(PRICES_PATH)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", "abc")
                .param("brandId", "1"))
        .andExpect(status().isNotFound());
  }

  @ParameterizedTest(name = "[{index}] {0}")
  @DisplayName("Should return 400 problem detail naming the parameter without calling the use case")
  @CsvSource(
      delimiter = '|',
      nullValues = "null",
      value = {
        "applicationDate | null | 35455 | 1",
        "productId | 2020-06-14T10:00:00 | null | 1",
        "brandId | 2020-06-14T10:00:00 | 35455 | null",
        "applicationDate | 14-06-2020 10:00 | 35455 | 1",
        "applicationDate | 2020-13-40T10:00:00 | 35455 | 1",
        "brandId | 2020-06-14T10:00:00 | 35455 | abc",
        "brandId | 2020-06-14T10:00:00 | 35455 | 0",
        "brandId | 2020-06-14T10:00:00 | 35455 | -1"
      })
  void getPrice_whenParameterInvalid_returns400(
      final String expectedInDetail,
      final String applicationDate,
      final String productId,
      final String brandId) throws Exception {

    // Given
    final MockHttpServletRequestBuilder request =
        get(PRICES_PATH)
            .param("applicationDate", applicationDate)
            .param("productId", productId)
            .param("brandId", brandId);

    // When
    final MvcResult result = mockMvc.perform(request).andReturn();

    // Then
    assertThat(result.getResponse().getStatus()).isEqualTo(400);
    assertThat(result.getResponse().getContentAsString())
        .contains("\"status\":400")
        .contains(expectedInDetail);
    verifyNoInteractions(useCase);
  }

  @Test
  @DisplayName("Should return generic 500 problem detail")
  void getPrice_whenUnexpectedError_returns500() throws Exception {
    // Given
    when(useCase.getApplicablePrice(any(), any(), any()))
        .thenThrow(new RuntimeException("error"));

    // When / Then
    mockMvc
        .perform(
            get(PRICES_PATH)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", "35455")
                .param("brandId", "1"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
  }
}
