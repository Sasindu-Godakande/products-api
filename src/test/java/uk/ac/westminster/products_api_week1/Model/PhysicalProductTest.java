package uk.ac.westminster.products_api_week1.Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhysicalProductTest {

    private PhysicalProduct newMonitor() {
        return new PhysicalProduct(2L, "Monitor", 100.00, 5.4, "60x40");
    }

    @Test
    void shouldApplyFullRateWhenBelowCap() {
        PhysicalProduct monitor = newMonitor();

        monitor.applyDiscount(0.10);

        assertEquals(90.00, monitor.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldCapDiscountAtTwentyPercentWhenRateIsHigher() {
        PhysicalProduct monitor = newMonitor();

        monitor.applyDiscount(0.50);

        assertEquals(80.00, monitor.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldRejectDiscountWhenRateIsNegative() {
        PhysicalProduct monitor = newMonitor();

        assertThrows(IllegalArgumentException.class, () -> monitor.applyDiscount(-0.01));
        assertEquals(100.00, monitor.getDiscountedPrice(), 0.001);
    }
}
