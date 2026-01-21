package com.daeseong.performancetest.controller;

import com.daeseong.performancetest.dto.CreateProductRequest;
import com.daeseong.performancetest.dto.ProductResponse;
import com.daeseong.performancetest.dto.UpdateProductRequest;
import com.daeseong.performancetest.service.MongoProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/mongo-products")
public class MongoProductController {

    private final MongoProductService mongoProductService;

    public MongoProductController(MongoProductService mongoProductService) {
        this.mongoProductService = mongoProductService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        ProductResponse product = mongoProductService.createProduct(request);
        return ResponseEntity
                .created(URI.create("/api/mongo-products/" + product.id()))
                .body(product);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<ProductResponse>> bulkCreate(
            @Valid @RequestBody List<CreateProductRequest> requests) {
        List<ProductResponse> products = mongoProductService.bulkCreate(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable String id) {
        ProductResponse product = mongoProductService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(Pageable pageable) {
        Page<ProductResponse> products = mongoProductService.getAllProducts(pageable);
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody UpdateProductRequest request) {
        ProductResponse product = mongoProductService.updateProduct(id, request);
        return ResponseEntity.ok(product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        mongoProductService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
