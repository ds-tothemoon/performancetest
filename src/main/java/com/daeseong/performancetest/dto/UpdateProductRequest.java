package com.daeseong.performancetest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateProductRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must not exceed 255 characters")
        String name,
        
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        Integer price,
        
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description
) {}
