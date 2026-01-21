package com.daeseong.performancetest.service;

import com.daeseong.performancetest.dto.CreateProductRequest;
import com.daeseong.performancetest.dto.ProductResponse;
import com.daeseong.performancetest.dto.UpdateProductRequest;
import com.daeseong.performancetest.entity.Product;
import com.daeseong.performancetest.exception.ProductNotFoundException;
import com.daeseong.performancetest.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CachedProductService {

    private final ProductRepository productRepository;

    private static final String CACHE_NAME = "products";

    public CachedProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public ProductResponse createProduct(CreateProductRequest request) {
        Product product = new Product(
                request.name(),
                request.price(),
                request.description()
        );
        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    @Cacheable(value = CACHE_NAME, key = "#id")
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ProductResponse.from(product);
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(ProductResponse::from);
    }

    @Transactional
    @Caching(
            put = @CachePut(value = CACHE_NAME, key = "#id"),
            evict = @CacheEvict(value = CACHE_NAME, key = "'all'")
    )
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        Product updated = existing.withAll(
                request.name(),
                request.price(),
                request.description()
        );

        Product saved = productRepository.save(updated);
        return ProductResponse.from(saved);
    }

    @Transactional
    @CacheEvict(value = CACHE_NAME, key = "#id")
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public List<ProductResponse> bulkCreate(List<CreateProductRequest> requests) {
        List<Product> products = requests.stream()
                .map(req -> new Product(req.name(), req.price(), req.description()))
                .toList();

        List<Product> saved = productRepository.saveAll(products);
        productRepository.flush();

        return saved.stream()
                .map(ProductResponse::from)
                .toList();
    }
}
