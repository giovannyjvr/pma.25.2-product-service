package store.product;

import java.util.List;
import java.util.stream.StreamSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    public Product create(Product product) {
        // Validate product data (e.g., name, price, unit)
        if (product.name() == null || product.name().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product name is required");
        }
        if (product.price() == null || product.price() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product price must be positive");
        }
        if (product.unit() == null || product.unit().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product unit is required");
        }

        logger.info("Creating product: {}", product); // Example of using the logger

        return productRepository.save(
            new ProductModel(product)
        ).to();
    }

    public List<Product> findAll() {
        return StreamSupport.stream(
            productRepository.findAll().spliterator(), false)
            .map(ProductModel::to)
            .toList();
    }

    public Product findById(String id) {
        return productRepository.findById(id).map(ProductModel::to).orElse(null);
    }

    public void delete(String id) {
        productRepository.deleteById(id);
    }

    public List<Product> findByNameContainingIgnoreCase(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream()
            .map(ProductModel::to)
            .toList();
    }
}