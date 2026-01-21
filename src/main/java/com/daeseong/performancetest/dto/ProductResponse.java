package com.daeseong.performancetest.dto;

import com.daeseong.performancetest.entity.Product;

import java.io.Serializable;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        Integer price,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) implements Serializable {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getDescription(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
