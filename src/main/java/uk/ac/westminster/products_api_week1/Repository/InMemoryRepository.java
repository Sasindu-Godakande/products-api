package uk.ac.westminster.products_api_week1.Repository;

import org.springframework.stereotype.Repository;
import uk.ac.westminster.products_api_week1.Model.BundleProduct;
import uk.ac.westminster.products_api_week1.Model.DigitalProduct;
import uk.ac.westminster.products_api_week1.Model.PhysicalProduct;
import uk.ac.westminster.products_api_week1.Model.Product;

import java.util.*;

@Repository
public class InMemoryRepository implements ProductRepository {

    private final Map<Long, Product> store = new LinkedHashMap<>();
    private Long nextId = 1L;

    public InMemoryRepository() {

        save(new DigitalProduct(null, "Clean Code (E-book)", 29.99,
                "/downloads/clean-code.pdf", 4.2));

        save(new PhysicalProduct(null, "27-inch Monitor", 249.99,
                5.4, "61cm x 41cm x 18cm"));

        save(new DigitalProduct(null, "Printer Software", 99.49,
                "downloads/3dprinter/software", 50.5));

        save(new PhysicalProduct(null, "Printer", 200.50,
                10.5, "50cm x 75cm x 20cm"));

        // Tutorial 5 stretch task: a bundle that holds other products
        List<Product> bundle = new ArrayList<>();
        bundle.add(new DigitalProduct(null, "Printer Software", 99.49,
                "downloads/3dprinter/software", 50.5));
        bundle.add(new PhysicalProduct(null, "Printer", 200.50,
                10.5, "50cm x 75cm x 20cm"));

        save(new BundleProduct(null, "Printer Package", 250.00, bundle));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void delete(Long id) {
        store.remove(id);
    }

    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(nextId++);
        } else if (product.getId() >= nextId) {
            // a product saved with its own id must not be overwritten by a later generated id
            nextId = product.getId() + 1;
        }
        store.put(product.getId(), product);
        return product;
    }
}
