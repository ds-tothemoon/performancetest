package com.daeseong.performancetest.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Product Entity Unit Tests")
class ProductTest {

    @Test
    @DisplayName("생성자: 모든 필드로 Product 생성")
    void createProductWithAllFields() {
        // Given
        String name = "Test Product";
        Integer price = 10000;
        String description = "Test Description";

        // When
        Product product = new Product(name, price, description);

        // Then
        assertThat(product.getName()).isEqualTo(name);
        assertThat(product.getPrice()).isEqualTo(price);
        assertThat(product.getDescription()).isEqualTo(description);
    }

    @Test
    @DisplayName("withName: 새로운 이름으로 불변 객체 생성")
    void withName_createsNewProductWithNewName() {
        // Given
        Product original = new Product("Original Name", 10000, "Description");

        // When
        Product updated = original.withName("Updated Name");

        // Then
        assertThat(updated.getName()).isEqualTo("Updated Name");
        assertThat(updated.getPrice()).isEqualTo(original.getPrice());
        assertThat(updated.getDescription()).isEqualTo(original.getDescription());
        assertThat(original.getName()).isEqualTo("Original Name"); // 원본 unchanged
    }

    @Test
    @DisplayName("withPrice: 새로운 가격으로 불변 객체 생성")
    void withPrice_createsNewProductWithNewPrice() {
        // Given
        Product original = new Product("Product", 10000, "Description");

        // When
        Product updated = original.withPrice(20000);

        // Then
        assertThat(updated.getPrice()).isEqualTo(20000);
        assertThat(updated.getName()).isEqualTo(original.getName());
        assertThat(updated.getDescription()).isEqualTo(original.getDescription());
        assertThat(original.getPrice()).isEqualTo(10000); // 원본 unchanged
    }

    @Test
    @DisplayName("withDescription: 새로운 설명으로 불변 객체 생성")
    void withDescription_createsNewProductWithNewDescription() {
        // Given
        Product original = new Product("Product", 10000, "Original Description");

        // When
        Product updated = original.withDescription("Updated Description");

        // Then
        assertThat(updated.getDescription()).isEqualTo("Updated Description");
        assertThat(updated.getName()).isEqualTo(original.getName());
        assertThat(updated.getPrice()).isEqualTo(original.getPrice());
        assertThat(original.getDescription()).isEqualTo("Original Description"); // 원본 unchanged
    }

    @Test
    @DisplayName("withAll: 모든 필드를 업데이트한 불변 객체 생성")
    void withAll_createsNewProductWithAllFieldsUpdated() {
        // Given
        Product original = new Product("Original", 10000, "Original Desc");

        // When
        Product updated = original.withAll("Updated", 20000, "Updated Desc");

        // Then
        assertThat(updated.getName()).isEqualTo("Updated");
        assertThat(updated.getPrice()).isEqualTo(20000);
        assertThat(updated.getDescription()).isEqualTo("Updated Desc");
        assertThat(original.getName()).isEqualTo("Original");
        assertThat(original.getPrice()).isEqualTo(10000);
        assertThat(original.getDescription()).isEqualTo("Original Desc");
    }

    @Test
    @DisplayName("불변성: with 메서드 연쇄 호출")
    void chainWithMethods_maintainsImmutability() {
        // Given
        Product original = new Product("Product", 10000, "Description");

        // When
        Product updated = original
                .withName("New Name")
                .withPrice(25000)
                .withDescription("New Description");

        // Then
        assertThat(updated.getName()).isEqualTo("New Name");
        assertThat(updated.getPrice()).isEqualTo(25000);
        assertThat(updated.getDescription()).isEqualTo("New Description");

        // 원본은 변경되지 않음
        assertThat(original.getName()).isEqualTo("Product");
        assertThat(original.getPrice()).isEqualTo(10000);
        assertThat(original.getDescription()).isEqualTo("Description");
    }
}
