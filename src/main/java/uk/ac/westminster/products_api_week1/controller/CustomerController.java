package uk.ac.westminster.products_api_week1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import uk.ac.westminster.products_api_week1.Model.Customer;
import uk.ac.westminster.products_api_week1.service.CustomerService;

@RestController
@RequestMapping("/customers")
@Tag(name = "Customers", description = "Sample customer from Tutorial 2 (Customer HAS-A Address)")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(summary = "Get a sample customer by ID",
            description = "Returns a sample customer with a nested address, using the id you send. "
                    + "Shows composition in the JSON. Responds 200 OK.")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Customer getById(
            @Parameter(description = "Customer id", example = "1") @PathVariable Long id) {
        return customerService.getCustomerById(id);
    }
}
