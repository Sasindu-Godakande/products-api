package uk.ac.westminster.products_api_week1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@Tag(name = "Health", description = "Simple Week 1 endpoints to check the API is running")
public class HelloController {

    @Operation(summary = "Say hello", description = "Returns a fixed greeting. Responds 200 OK.")
    @GetMapping("/hello")
    @ResponseStatus(HttpStatus.OK)
    public String hello() {
        return "Hello from Spring Boot!";
    }

    @Operation(summary = "Say goodbye", description = "Returns a fixed farewell. Responds 200 OK.")
    @GetMapping("/goodbye")
    @ResponseStatus(HttpStatus.OK)
    public String goodbye() {
        return "Goodbye!";
    }

    @Operation(summary = "Check the API is running", description = "Returns a status line with today's date. Responds 200 OK.")
    @GetMapping("/status")
    @ResponseStatus(HttpStatus.OK)
    public String status() {
        return "API running - " + LocalDate.now();
    }
}
