package com.daeseong.performancetest.controller;

import com.daeseong.performancetest.dto.CreateProductRequest;
import com.daeseong.performancetest.dto.ProductResponse;
import com.daeseong.performancetest.dto.UpdateProductRequest;
import com.daeseong.performancetest.service.CachedProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cached-products")
public class CachedProductController {

    private final CachedProductService cachedProductService;

    public CachedProductController(CachedProductService cachedProductService) {
        this.cachedProductService = cachedProductService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        ProductResponse product = cachedProductService.createProduct(request);
        return ResponseEntity
                .created(URI.create("/api/cached-products/" + product.id()))
                .body(product);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<ProductResponse>> bulkCreate(
            @Valid @RequestBody List<CreateProductRequest> requests) {
        List<ProductResponse> products = cachedProductService.bulkCreate(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        ProductResponse product = cachedProductService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(Pageable pageable) {
        Page<ProductResponse> products = cachedProductService.getAllProducts(pageable);
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request) {
        ProductResponse product = cachedProductService.updateProduct(id, request);
        return ResponseEntity.ok(product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        cachedProductService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
