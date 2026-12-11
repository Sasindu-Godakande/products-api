package uk.ac.westminster.products_api_week1.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ProductNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidProductException.class)
    public ResponseEntity<ErrorResponse> handleInvalidProduct(InvalidProductException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(DuplicateProductException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateProductException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * Jackson could not turn the request body into a Product.
     * If a setter rejected a value (Product.setPrice throws IllegalArgumentException for a negative price),
     * that message is the useful one, so we pass it on. Otherwise we explain what a valid body looks like.
     * We never echo Jackson's own message: it names internal classes.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        String ruleMessage = findIllegalArgumentMessage(ex);
        String message = (ruleMessage != null)
                ? ruleMessage
                : "Request body is missing, is not valid JSON, or does not match a product type. "
                + "Send the fields of a DigitalProduct (downloadUrl, fileSizeMb), "
                + "a PhysicalProduct (weightKg, dimensions) or a BundleProduct (items).";
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    /** /products/abc or ?rate=abc: the value cannot be converted to the parameter's type. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String expectedType = (ex.getRequiredType() != null)
                ? ex.getRequiredType().getSimpleName()
                : "a different type";
        String message = "Parameter '" + ex.getName() + "' must be " + expectedType
                + ", but was '" + ex.getValue() + "'";
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    /** A required query parameter such as ?name= or ?rate= was not sent. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST,
                "Required query parameter '" + ex.getParameterName() + "' is missing");
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message) {
        return ResponseEntity
                .status(status)
                .body(new ErrorResponse(message, status.value()));
    }

    /** Walks the "caused by" chain looking for an IllegalArgumentException thrown by one of our setters. */
    private String findIllegalArgumentMessage(Throwable ex) {
        Throwable current = ex;
        int depth = 0;
        while (current != null && depth < 10) {
            if (current instanceof IllegalArgumentException) {
                return current.getMessage();
            }
            current = current.getCause();
            depth++;
        }
        return null;
    }
}
