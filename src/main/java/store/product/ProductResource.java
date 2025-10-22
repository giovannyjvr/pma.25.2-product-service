package store.product;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/products") // Added base path for products
public class ProductResource implements ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping // Changed from @Override to specific mapping
    public ResponseEntity<ProductOut> create(@RequestBody ProductIn in) { // Removed @Valid
        // Manual validation
        if (in == null || in.name() == null || in.name().isEmpty() || in.price() == null || in.price() <= 0 || in.unit() == null || in.unit().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product data");
        }

        // parser ProductIn to Product
        Product product = ProductParser.to(in);

        Product saved = productService.create(product);

        // parser Product to ProductOut and build to
        // HATEAOS standard
        return ResponseEntity
            .created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(saved.id())
                    .toUri()
            ).body(ProductParser.to(saved));
    }

    @GetMapping("/{id}") // Changed from @Override to specific mapping
    public ResponseEntity<ProductOut> findById(@PathVariable String id) { // Added @PathVariable
        return ResponseEntity
            .ok(ProductParser.to(productService.findById(id)));
    }

    /*@Override
    public ResponseEntity<ProductOut> findByEmailAndPassword(ProductIn in) {
        return ResponseEntity
            .ok()
            .body(ProductParser.to(
                productService.findByEmailAndPassword(in.email(), in.password())
            ));
    }*/

    @GetMapping // Changed from @Override to specific mapping
    public ResponseEntity<List<ProductOut>> findAll() {
        return ResponseEntity
            .ok()
            .body(ProductParser.to(productService.findAll()));
    }

    @DeleteMapping("/{id}") // Changed from @Override to specific mapping
    public ResponseEntity<Void> delete(@PathVariable String id) { // Added @PathVariable
        productService.delete(id);
        return ResponseEntity
            .noContent()
            .build();
    }

    @GetMapping("/whoami/{idProduct}") // Changed from @Override to specific mapping
    public ResponseEntity<ProductOut> whoAmI(@PathVariable String idProduct) { // Added @PathVariable
        final Product found = productService.findById(idProduct);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(ProductParser.to(found));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductOut>> searchByName(@RequestParam("name") String name) {
        List<Product> products = productService.findByNameContainingIgnoreCase(name);
        return ResponseEntity.ok(ProductParser.to(products));
    }
}