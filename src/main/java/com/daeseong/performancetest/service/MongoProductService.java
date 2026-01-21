package com.daeseong.performancetest.service;

import com.daeseong.performancetest.document.ProductDocument;
import com.daeseong.performancetest.dto.CreateProductRequest;
import com.daeseong.performancetest.dto.ProductResponse;
import com.daeseong.performancetest.dto.UpdateProductRequest;
import com.daeseong.performancetest.exception.ProductNotFoundException;
import com.daeseong.performancetest.repository.ProductMongoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MongoProductService {

    private final ProductMongoRepository productMongoRepository;

    public MongoProductService(ProductMongoRepository productMongoRepository) {
        this.productMongoRepository = productMongoRepository;
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        ProductDocument product = ProductDocument.of(
                request.name(),
                request.price(),
                request.description()
        );
        ProductDocument saved = productMongoRepository.save(product);
        return toResponse(saved);
    }

    public ProductResponse getProductById(String id) {
        ProductDocument product = productMongoRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(0L));
        return toResponse(product);
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productMongoRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional
    public ProductResponse updateProduct(String id, UpdateProductRequest request) {
        ProductDocument existing = productMongoRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(0L));

        existing.setName(request.name());
        existing.setPrice(request.price());
        existing.setDescription(request.description());

        ProductDocument saved = productMongoRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public void deleteProduct(String id) {
        if (!productMongoRepository.existsById(id)) {
            throw new ProductNotFoundException(0L);
        }
        productMongoRepository.deleteById(id);
    }

    @Transactional
    public List<ProductResponse> bulkCreate(List<CreateProductRequest> requests) {
        List<ProductDocument> products = requests.stream()
                .map(req -> ProductDocument.of(req.name(), req.price(), req.description()))
                .toList();

        List<ProductDocument> saved = productMongoRepository.saveAll(products);
        return saved.stream()
                .map(this::toResponse)
                .toList();
    }

    private ProductResponse toResponse(ProductDocument product) {
        return new ProductResponse(
                product.getId() != null ? (long) product.getId().hashCode() : null,
                product.getName(),
                product.getPrice(),
                product.getDescription(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
