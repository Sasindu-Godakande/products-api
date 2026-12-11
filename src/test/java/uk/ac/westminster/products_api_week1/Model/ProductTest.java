package uk.ac.westminster.products_api_week1.Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void shouldUpdatePriceWhenValid() {
        Product monitor = new PhysicalProduct(1L, "Monitor", 249.99, 5.4, "60x40");

        monitor.setPrice(349.99);

        assertNotNull(monitor.getPrice());
        assertEquals(349.99, monitor.getPrice(), 0.01);
    }

    @Test
    void shouldRejectNegativePrices(){
        Product monitor = new PhysicalProduct(1L, "Monitor", 249.99, 5.4, "60x40");

        assertThrows(IllegalArgumentException.class, () -> monitor.setPrice(-249.99));
    }
}