package uk.ac.westminster.products_api_week1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import uk.ac.westminster.products_api_week1.Model.Product;
import uk.ac.westminster.products_api_week1.exception.ErrorResponse;
import uk.ac.westminster.products_api_week1.service.ProductService;

import java.util.List;

/**
 * Presentation layer: HTTP only. Every method is one line that calls one service method.
 *  - Success status: @ResponseStatus on each method.
 *  - Error status:   never here - the service throws and GlobalExceptionHandler answers.
 *  - Documentation:  @Operation (summary + description) and @ApiResponses (Tutorial 9).
 */
@RestController
@RequestMapping("/products")
@Tag(name = "Products", description = "Create, read, search, discount and delete products in the catalogue")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Get all products",
            description = "Returns every product in the catalogue: digital, physical and bundle products. "
                    + "Responds 200 OK, with an empty list if there are none.")
    @ApiResponse(responseCode = "200", description = "All products returned")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @Operation(summary = "Get a product by ID",
            description = "Returns one product. Responds 404 Not Found if no product has this id, "
                    + "and 400 Bad Request if the id is not a number.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "400", description = "The id is not a number",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No product with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Product getProductById(
            @Parameter(description = "Product id", example = "1") @PathVariable Long id) {
        return productService.getProductById(id);
    }

    @Operation(summary = "Create a product",
            description = "Creates a digital, physical or bundle product. The type is worked out from the fields "
                    + "you send. Leave out the id and the service assigns one. Responds 201 Created with the saved "
                    + "product, 400 Bad Request for a blank name, a negative price or an unknown product type, "
                    + "and 409 Conflict if the id you sent already exists.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created"),
            @ApiResponse(responseCode = "400", description = "Invalid product data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "A product with this id already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@RequestBody Product product) {
        return productService.addProduct(product);
    }

    @Operation(summary = "Delete a product by ID",
            description = "Deletes one product. Responds 204 No Content with no body on success, "
                    + "and 404 Not Found if no product has this id (nothing is deleted).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deleted"),
            @ApiResponse(responseCode = "404", description = "No product with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @Parameter(description = "Product id", example = "1") @PathVariable Long id) {
        productService.deleteProduct(id);
    }

    @Operation(summary = "Search products by name",
            description = "Returns every product whose name contains the search term, ignoring upper and lower case. "
                    + "Responds 200 OK with an empty list if nothing matches, and 400 Bad Request if 'name' "
                    + "is missing or blank.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching products returned (may be empty)"),
            @ApiResponse(responseCode = "400", description = "Search term missing or blank",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public List<Product> search(
            @Parameter(description = "Part of a product name", example = "Printer") @RequestParam String name) {
        return productService.findByName(name);
    }

    @Operation(summary = "Get a summary of every product",
            description = "Returns one summary line per product. Each product type writes its own summary "
                    + "(polymorphism). Responds 200 OK.")
    @ApiResponse(responseCode = "200", description = "Summaries returned")
    @GetMapping("/summaries")
    @ResponseStatus(HttpStatus.OK)
    public List<String> getSummaries() {
        return productService.getAllSummaries();
    }

    @Operation(summary = "Apply a discount to a product",
            description = "Applies a discount rate (0.10 = 10%) and returns the product with its new discountedPrice. "
                    + "Digital products accept 0 to 0.20. Physical products accept 0 to 1, but the discount is "
                    + "capped at 20% because shipping is never discounted. Responds 200 OK, 400 Bad Request if the "
                    + "rate is out of range or the product (a bundle) cannot be discounted, and 404 Not Found "
                    + "if no product has this id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Discount applied"),
            @ApiResponse(responseCode = "400", description = "Rate out of range, missing, or product cannot be discounted",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No product with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{id}/discount")
    @ResponseStatus(HttpStatus.OK)
    public Product applyDiscount(
            @Parameter(description = "Product id", example = "3") @PathVariable Long id,
            @Parameter(description = "Discount rate between 0 and 1", example = "0.10") @RequestParam double rate) {
        return productService.applyDiscount(id, rate);
    }
}
