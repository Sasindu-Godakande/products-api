package uk.ac.westminster.products_api_week1.Model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BundleProductTest {

    @Test
    void shouldListItemCountAndNamesInSummary() {
        Product ebook = new DigitalProduct(null, "E-book", 4.50, "/dl/1", 2.0);
        Product bookmark = new PhysicalProduct(null, "Bookmark", 5.50, 0.01, "5cm x 15cm");
        BundleProduct pack = new BundleProduct(1L, "Reading Pack", 10.00, List.of(ebook, bookmark));

        String summary = pack.getSummary();

        assertTrue(summary.startsWith("Bundle: Reading Pack"));
        assertTrue(summary.contains("Number of Items:2"));
        assertTrue(summary.contains("E-book,Bookmark"));
    }
}
