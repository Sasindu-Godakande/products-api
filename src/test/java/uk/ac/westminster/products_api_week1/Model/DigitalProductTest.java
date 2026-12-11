package uk.ac.westminster.products_api_week1.Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DigitalProductTest {

    private DigitalProduct newEbook() {
        return new DigitalProduct(1L, "E-book", 9.99, "/dl/1", 4.2);
    }

    @Test
    void shouldUpdatePriceWhenValid() {
        DigitalProduct ebook = newEbook();

        ebook.setPrice(7.49);

        assertEquals(7.49, ebook.getPrice(), 0.001);
    }

    @Test
    void shouldRejectNegativePrice() {
        DigitalProduct ebook = newEbook();

        assertThrows(IllegalArgumentException.class, () -> ebook.setPrice(-0.01));
    }

    @Test
    void shouldApplyDiscountWhenRateIsTenPercent() {
        DigitalProduct ebook = newEbook();

        ebook.applyDiscount(0.10);

        assertEquals(8.991, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldKeepFullPriceWhenRateIsZero() {
        DigitalProduct ebook = newEbook();

        ebook.applyDiscount(0);

        assertEquals(9.99, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldAcceptDiscountWhenRateIsExactlyTwentyPercent() {
        DigitalProduct ebook = newEbook();

        ebook.applyDiscount(0.20);

        assertEquals(7.992, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldRejectDiscountWhenRateIsNegative() {
        DigitalProduct ebook = newEbook();

        assertThrows(IllegalArgumentException.class, () -> ebook.applyDiscount(-0.01));
    }

    @Test
    void shouldRejectDiscountWhenRateIsAboveTwentyPercent() {
        DigitalProduct ebook = newEbook();

        assertThrows(IllegalArgumentException.class, () -> ebook.applyDiscount(0.21));
    }

    @Test
    void shouldKeepDiscountedPriceWhenDiscountIsRejected() {
        DigitalProduct ebook = newEbook();

        assertThrows(IllegalArgumentException.class, () -> ebook.applyDiscount(0.21));

        assertEquals(9.99, ebook.getDiscountedPrice(), 0.001);
    }
}
