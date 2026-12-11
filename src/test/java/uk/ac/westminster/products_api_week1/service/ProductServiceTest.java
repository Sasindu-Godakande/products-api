package uk.ac.westminster.products_api_week1.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.westminster.products_api_week1.Model.BundleProduct;
import uk.ac.westminster.products_api_week1.Model.DigitalProduct;
import uk.ac.westminster.products_api_week1.Model.PhysicalProduct;
import uk.ac.westminster.products_api_week1.Model.Product;
import uk.ac.westminster.products_api_week1.Repository.ProductRepository;
import uk.ac.westminster.products_api_week1.exception.DuplicateProductException;
import uk.ac.westminster.products_api_week1.exception.InvalidProductException;
import uk.ac.westminster.products_api_week1.exception.ProductNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private final Product ebook =
            new DigitalProduct(1L, "E-book", 9.99, "/dl/1", 4.2);
    private final Product monitor =
            new PhysicalProduct(2L, "Monitor", 249.99, 5.4, "60x40");


    @Test
    void shouldReturnAllProducts() {
        when(productRepository.findAll()).thenReturn(List.of(ebook, monitor));

        List<Product> productList = productService.getAllProducts();

        assertEquals(2, productList.size());
        assertEquals("E-book", productList.get(0).getName());
    }

    @Test
    void shouldReturnProductById() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(ebook));

        Product product = productService.getProductById(1L);

        assertEquals("E-book", product.getName());
        assertEquals(9.99, product.getPrice(), 0.001);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productService.getProductById(99L));
        verify(productRepository).findById(99L);
    }


    @Test
    void shouldSaveNewProduct() {
        Product notes = new DigitalProduct(null, "Course Notes", 4.99, "/dl/2", 1.1);
        when(productRepository.save(notes)).thenReturn(notes);

        Product result = productService.addProduct(notes);

        verify(productRepository).save(notes);
        assertEquals("Course Notes", result.getName());
    }

    @Test
    void shouldRejectProductWhenNameIsBlank() {
        Product noName = new DigitalProduct(null, "  ", 4.99, "/dl/2", 1.1);

        assertThrows(InvalidProductException.class, () -> productService.addProduct(noName));
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldRejectProductWhenIdAlreadyExists() {
        Product copy = new DigitalProduct(1L, "Copy of E-book", 9.99, "/dl/1", 4.2);
        when(productRepository.findById(1L)).thenReturn(Optional.of(ebook));

        assertThrows(DuplicateProductException.class, () -> productService.addProduct(copy));
        verify(productRepository, never()).save(any());
    }


    @Test
    void shouldDeleteProductWhenFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(ebook));

        productService.deleteProduct(1L);

        verify(productRepository).delete(1L);
    }

    @Test
    void shouldNotDeleteWhenProductMissing() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productService.deleteProduct(99L));
        verify(productRepository, never()).delete(any());
    }


    @Test
    void shouldFindProductsByNameIgnoringCase() {
        when(productRepository.findAll()).thenReturn(List.of(ebook, monitor));

        List<Product> result = productService.findByName("moni");

        assertEquals(1, result.size());
        assertEquals("Monitor", result.get(0).getName());
    }

    @Test
    void shouldRejectSearchWhenNameIsBlank() {
        assertThrows(InvalidProductException.class, () -> productService.findByName(" "));
        verify(productRepository, never()).findAll();
    }

    @Test
    void shouldReturnOneSummaryPerProduct() {
        when(productRepository.findAll()).thenReturn(List.of(ebook, monitor));

        List<String> summaries = productService.getAllSummaries();

        assertEquals(2, summaries.size());
        assertEquals(ebook.getSummary(), summaries.get(0));
        assertEquals(monitor.getSummary(), summaries.get(1));
    }


    @Test
    void shouldApplyDiscountAndSaveProduct() {
        DigitalProduct book = new DigitalProduct(3L, "Book", 10.00, "/dl/3", 1.0);
        when(productRepository.findById(3L)).thenReturn(Optional.of(book));
        when(productRepository.save(book)).thenReturn(book);

        productService.applyDiscount(3L, 0.10);

        assertEquals(9.00, book.getDiscountedPrice(), 0.001);
        verify(productRepository).save(book);
    }

    @Test
    void shouldTranslateRejectedRateIntoInvalidProductException() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(ebook));

        assertThrows(InvalidProductException.class, () -> productService.applyDiscount(1L, 0.50));
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldRejectDiscountForBundle() {
        Product bundle = new BundleProduct(5L, "Pack", 20.00, List.of(ebook, monitor));
        when(productRepository.findById(5L)).thenReturn(Optional.of(bundle));

        assertThrows(InvalidProductException.class, () -> productService.applyDiscount(5L, 0.10));
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenDiscountingMissingProduct() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.applyDiscount(99L, 0.10));
    }
}
