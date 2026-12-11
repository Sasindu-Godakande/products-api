package uk.ac.westminster.products_api_week1.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.westminster.products_api_week1.Model.DigitalProduct;
import uk.ac.westminster.products_api_week1.Model.PhysicalProduct;
import uk.ac.westminster.products_api_week1.Model.Product;
import uk.ac.westminster.products_api_week1.exception.DuplicateProductException;
import uk.ac.westminster.products_api_week1.exception.InvalidProductException;
import uk.ac.westminster.products_api_week1.exception.ProductNotFoundException;
import uk.ac.westminster.products_api_week1.service.ProductService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private static final String VALID_PHYSICAL_JSON = """
            { "name": "Laptop", "price": 899.99, "weightKg": 2.5, "dimensions": "35cm x 20cm" }
            """;

    @Test
    void shouldReturnProductAsJson()
            throws Exception {
        when(productService.getProductById(1L))
                .thenReturn(new DigitalProduct(1L, "E-book", 9.99, "/dl/1", 4.2));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("E-book"));
    }

    @Test
    void shouldReturn404WithErrorBodyWhenProductNotFound() throws Exception {
        when(productService.getProductById(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product not found with id: 99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void shouldReturn400WhenIdIsNotANumber() throws Exception {
        mockMvc.perform(get("/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(productService);
    }

    @Test
    void shouldReturn201WhenProductCreated() throws Exception {
        when(productService.addProduct(any(Product.class)))
                .thenReturn(new PhysicalProduct(6L, "Laptop", 899.99, 2.5, "35cm x 20cm"));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PHYSICAL_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6));
    }

    @Test
    void shouldReturn400AndSaveNothingWhenPriceIsNegative() throws Exception {
        String negativePrice = """
                { "name": "Laptop", "price": -5, "weightKg": 2.5, "dimensions": "35cm x 20cm" }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(negativePrice))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(productService, never()).addProduct(any());
    }

    @Test
    void shouldReturn400WhenServiceRejectsProduct() throws Exception {
        when(productService.addProduct(any(Product.class)))
                .thenThrow(new InvalidProductException("Product name must not be blank"));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PHYSICAL_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Product name must not be blank"));
    }

    @Test
    void shouldReturn409WhenIdAlreadyExists() throws Exception {
        when(productService.addProduct(any(Product.class)))
                .thenThrow(new DuplicateProductException(2L));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PHYSICAL_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldReturn204WhenProductDeleted() throws Exception {
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct(1L);
    }

    @Test
    void shouldReturn404WhenDeletingMissingProduct() throws Exception {
        doThrow(new ProductNotFoundException(99L)).when(productService).deleteProduct(99L);

        mockMvc.perform(delete("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturn400WhenSearchNameIsMissing() throws Exception {
        mockMvc.perform(get("/products/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Required query parameter 'name' is missing"));
    }

    @Test
    void shouldReturn200WhenDiscountApplied() throws Exception {
        DigitalProduct book = new DigitalProduct(3L, "Book", 10.00, "/dl/3", 1.0);
        book.applyDiscount(0.10);
        when(productService.applyDiscount(3L, 0.10)).thenReturn(book);

        mockMvc.perform(patch("/products/3/discount").param("rate", "0.10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountedPrice").value(9.0));
    }
}
