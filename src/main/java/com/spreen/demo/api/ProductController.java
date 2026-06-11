package com.spreen.demo.api;

import com.spreen.demo.application.commands.CreateProductCommand;
import com.spreen.demo.application.commands.UpdateStockCommand;
import com.spreen.demo.application.queries.ProductView;
import com.spreen.demo.application.services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductView> create(@Valid @RequestBody CreateProductCommand command) {
        ProductView created = productService.create(command);
        return ResponseEntity.created(URI.create("/api/products/" + created.id())).body(created);
    }

    @GetMapping
    public List<ProductView> findAllActive() {
        return productService.findAllActive();
    }

    @GetMapping("/{id}")
    public ProductView findById(@PathVariable String id) {
        return productService.findById(id);
    }

    @GetMapping("/sku/{sku}")
    public ProductView findBySku(@PathVariable String sku) {
        return productService.findBySku(sku);
    }

    @PatchMapping("/{id}/stock")
    public ProductView updateStock(@PathVariable String id, @Valid @RequestBody StockRequest request) {
        return productService.updateStock(new UpdateStockCommand(id, request.quantity(), request.reason()));
    }

    @PostMapping("/{id}/image")
    public ProductView uploadImage(@PathVariable String id, @RequestParam("file") MultipartFile file) throws IOException {
        return productService.uploadImage(id, file.getOriginalFilename(), file.getBytes());
    }

    @DeleteMapping("/{id}")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable String id) {
        productService.deactivate(id);
    }

    public record StockRequest(Integer quantity, String reason) {
    }
}
