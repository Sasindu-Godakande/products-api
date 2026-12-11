package uk.ac.westminster.products_api_week1.service;

import org.springframework.stereotype.Service;
import uk.ac.westminster.products_api_week1.Model.Discountable;
import uk.ac.westminster.products_api_week1.Model.Product;
import uk.ac.westminster.products_api_week1.Repository.ProductRepository;
import uk.ac.westminster.products_api_week1.exception.DuplicateProductException;
import uk.ac.westminster.products_api_week1.exception.InvalidProductException;
import uk.ac.westminster.products_api_week1.exception.ProductNotFoundException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product addProduct(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new InvalidProductException("Product name must not be blank");
        }
        if (product.getId() != null && productRepository.findById(product.getId()).isPresent()) {
            throw new DuplicateProductException(product.getId());
        }
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        getProductById(id);   // throws ProductNotFoundException, so a missing id never reaches delete()
        productRepository.delete(id);
    }

    public List<Product> findByName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidProductException("Search term 'name' must not be blank");
        }
        String term = name.toLowerCase();
        return productRepository.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(term))
                .toList();
    }

    public List<String> getAllSummaries() {
        List<String> summaries = new ArrayList<>();
        for (Product p : productRepository.findAll()) {
            summaries.add(p.getSummary());   // polymorphism: each subclass answers in its own way
        }
        return summaries;
    }

    public Product applyDiscount(Long id, double rate) {
        Product product = getProductById(id);

        if (!(product instanceof Discountable discountable)) {
            throw new InvalidProductException("Product with id " + id + " cannot be discounted");
        }

        try {
            discountable.applyDiscount(rate);
        } catch (IllegalArgumentException e) {
            throw new InvalidProductException(e.getMessage());
        }
        return productRepository.save(product);
    }
}
