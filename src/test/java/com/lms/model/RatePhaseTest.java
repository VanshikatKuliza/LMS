package com.lms.model;

import com.lms.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Rate Phase Tests")
class RatePhaseTest {

    @Nested
    @DisplayName("Basic Properties")
    class BasicProperties {

        @Test
        @DisplayName("Should create rate phase with correct properties")
        void shouldCreateRatePhaseWithCorrectProperties() {
            RatePhase phase = TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(10.5)
                .withMoratorium(3, 2, 5000.0)
                .build();

            assertEquals(12, phase.getMonths());
            assertEquals(10.5, phase.getAnnualRate());
            assertEquals(3, phase.getMoratoriumMonths());
            assertEquals(2, phase.getMoratoriumType());
            assertEquals(5000.0, phase.getPartialEMI());
        }

        @Test
        @DisplayName("Should create rate phase without moratorium")
        void shouldCreateRatePhaseWithoutMoratorium() {
            RatePhase phase = TestDataBuilder.ratePhase()
                .withMonths(24)
                .withAnnualRate(8.75)
                .build();

            assertEquals(24, phase.getMonths());
            assertEquals(8.75, phase.getAnnualRate());
            assertEquals(0, phase.getMoratoriumMonths());
            assertEquals(0, phase.getMoratoriumType());
            assertEquals(0.0, phase.getPartialEMI());
        }
    }

    @Nested
    @DisplayName("Moratorium Types")
    class MoratoriumTypes {

        @Test
        @DisplayName("Should handle no EMI moratorium type")
        void shouldHandleNoEMIMoratoriumType() {
            RatePhase phase = TestDataBuilder.ratePhase()
                .withMoratorium(6, 1, 0.0)
                .build();

            assertEquals(1, phase.getMoratoriumType());
            assertEquals(0.0, phase.getPartialEMI());
        }

        @Test
        @DisplayName("Should handle partial EMI moratorium type")
        void shouldHandlePartialEMIMoratoriumType() {
            RatePhase phase = TestDataBuilder.ratePhase()
                .withMoratorium(4, 2, 3000.0)
                .build();

            assertEquals(2, phase.getMoratoriumType());
            assertEquals(3000.0, phase.getPartialEMI());
        }

        @Test
        @DisplayName("Should handle interest-only moratorium type")
        void shouldHandleInterestOnlyMoratoriumType() {
            RatePhase phase = TestDataBuilder.ratePhase()
                .withMoratorium(2, 3, 0.0)
                .build();

            assertEquals(3, phase.getMoratoriumType());
        }
    }

    @Nested
    @DisplayName("Disbursement Handling")
    class DisbursementHandling {

        @Test
        @DisplayName("Should handle disbursed amount")
        void shouldHandleDisbursedAmount() {
            RatePhase phase = new RatePhase(12, 10.0, 0, 0, 0.0, true, 500000.0);

            assertTrue(phase.isDisbursed(), "Phase should be marked as disbursed");
            assertEquals(500000.0, phase.getDisbursedAmount(), 0.01, "Disbursed amount should match");
        }

        @Test
        @DisplayName("Should handle non-disbursed phase")
        void shouldHandleNonDisbursedPhase() {
            RatePhase phase = new RatePhase(6, 9.0, 0, 0, 0.0, false, 0.0);

            assertFalse(phase.isDisbursed(), "Phase should not be marked as disbursed");
            assertEquals(0.0, phase.getDisbursedAmount(), 0.01, "Disbursed amount should be zero");
        }

        @Test
        @DisplayName("Should handle final disbursement flag")
        void shouldHandleFinalDisbursementFlag() {
            RatePhase phase = new RatePhase(18, 11.0, 0, 0, 0.0, true, 700000.0, true);

            assertTrue(phase.isFinalDisbursement(), "Phase should be marked as final disbursement");
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle zero interest rate")
        void shouldHandleZeroInterestRate() {
            RatePhase phase = TestDataBuilder.ratePhase()
                .withAnnualRate(0.0)
                .build();

            assertEquals(0.0, phase.getAnnualRate());
        }

        @Test
        @DisplayName("Should handle high interest rate")
        void shouldHandleHighInterestRate() {
            RatePhase phase = TestDataBuilder.ratePhase()
                .withAnnualRate(50.0)
                .build();

            assertEquals(50.0, phase.getAnnualRate());
        }

        @Test
        @DisplayName("Should handle single month phase")
        void shouldHandleSingleMonthPhase() {
            RatePhase phase = TestDataBuilder.ratePhase()
                .withMonths(1)
                .build();

            assertEquals(1, phase.getMonths());
        }
    }
}
