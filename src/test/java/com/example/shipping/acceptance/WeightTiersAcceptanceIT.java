package com.example.shipping.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Weight Tiers")
class WeightTiersAcceptanceIT {

    @Autowired
    private MockMvcTester mvc;

    @Nested
    @DisplayName("Must set a flat base rate from the parcel's weight tier, with tier boundaries lower-bound inclusive")
    class FlatBaseRateByWeightTier {

        @ParameterizedTest(name = "The one where a {0}kg parcel has a base rate of £{1}")
        @CsvSource({
                "0.75, 2.99",
                "1,    4.99",
                "5,    8.99",
                "20,   8.99",
        })
        void baseRateComesFromWeightTier(String weightKg, String expectedBaseRate) {
            MvcTestResult result = mvc.post().uri("/api/shipping/calculate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            { "weightKg": %s, "zone": "DOMESTIC", "orderTotal": 10.00 }
                            """.formatted(weightKg))
                    .exchange();

            assertThat(result).hasStatusOk();
            assertThat(result).bodyJson()
                    .extractingPath("$.breakdown.baseRate")
                    .convertTo(InstanceOfAssertFactories.BIG_DECIMAL)
                    .isEqualByComparingTo(expectedBaseRate);
        }
    }

    @Nested
    @DisplayName("Must add a surcharge of £0.50 per kilogram over 20kg, on top of the £8.99 base")
    class SurchargeOver20Kg {

        @ParameterizedTest(name = "The one where a {0}kg parcel has a base rate of £{1}")
        @CsvSource({
                "25,    11.49",
                "22.4,  10.19",
                "25.33, 11.66",
                "20,    8.99",
                "50,    23.99",
        })
        void baseRateIncludesSurchargeOver20Kg(String weightKg, String expectedBaseRate) {
            MvcTestResult result = mvc.post().uri("/api/shipping/calculate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            { "weightKg": %s, "zone": "DOMESTIC", "orderTotal": 10.00 }
                            """.formatted(weightKg))
                    .exchange();

            assertThat(result).hasStatusOk();
            assertThat(result).bodyJson()
                    .extractingPath("$.breakdown.baseRate")
                    .convertTo(InstanceOfAssertFactories.BIG_DECIMAL)
                    .isEqualByComparingTo(expectedBaseRate);
        }
    }

    @Nested
    @DisplayName("Must reject a parcel whose weight is zero, negative, or above 50kg")
    class WeightOutsideAcceptedRange {

        private MvcTestResult calculate(String weightKg) {
            return mvc.post().uri("/api/shipping/calculate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            { "weightKg": %s, "zone": "DOMESTIC", "orderTotal": 10.00 }
                            """.formatted(weightKg))
                    .exchange();
        }

        @ParameterizedTest(name = "The one where a {0}kg parcel is accepted with a base rate of £{1}")
        @CsvSource({
                "0.01, 2.99",
                "50,   23.99",
        })
        void weightInsideRangeIsAccepted(String weightKg, String expectedBaseRate) {
            MvcTestResult result = calculate(weightKg);

            assertThat(result).hasStatusOk();
            assertThat(result).bodyJson()
                    .extractingPath("$.breakdown.baseRate")
                    .convertTo(InstanceOfAssertFactories.BIG_DECIMAL)
                    .isEqualByComparingTo(expectedBaseRate);
        }

        @ParameterizedTest(name = "The one where a {0}kg parcel is rejected as invalid")
        @CsvSource({
                "0",
                "-2",
                "50.01",
        })
        void weightOutsideRangeIsRejected(String weightKg) {
            assertThat(calculate(weightKg)).hasStatus(HttpStatus.BAD_REQUEST);
        }
    }
}
