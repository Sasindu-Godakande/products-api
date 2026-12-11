package uk.ac.westminster.products_api_week1.Repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.westminster.products_api_week1.Model.DigitalProduct;
import uk.ac.westminster.products_api_week1.Model.Product;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {

    private InMemoryRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRepository();   // fresh, with its seed products, for every test
    }

    @Test
    void shouldAssignIdWhenSavingNewProduct() {
        Product notes = new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1);

        Product saved = repository.save(notes);

        assertNotNull(saved.getId());
        assertSame(notes, repository.findById(saved.getId()).get());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(repository.findById(999L).isEmpty());
    }

    @Test
    void shouldDeleteProduct() {
        Product saved = repository.save(new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1));

        repository.delete(saved.getId());

        assertTrue(repository.findById(saved.getId()).isEmpty());
    }

    @Test
    void shouldStoreEverySeedProductUnderItsOwnId() {
        for (Product p : repository.findAll()) {
            assertSame(p, repository.findById(p.getId()).get());
        }
    }

    @Test
    void shouldNotOverwriteProductSavedWithExplicitId() {
        Product explicit = repository.save(new DigitalProduct(50L, "Explicit", 1.00, "/dl/50", 1.0));

        Product generated = repository.save(new DigitalProduct(null, "Generated", 2.00, "/dl/51", 1.0));

        assertNotEquals(explicit.getId(), generated.getId());
        assertEquals("Explicit", repository.findById(50L).get().getName());
    }
}
