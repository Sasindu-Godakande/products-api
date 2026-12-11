package uk.ac.westminster.products_api_week1.exception;

public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException(Long id) {
        super("A product with id " + id + " already exists");
    }
}
