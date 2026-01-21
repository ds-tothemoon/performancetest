package com.daeseong.performancetest.service;

import com.daeseong.performancetest.dto.CreateProductRequest;
import com.daeseong.performancetest.dto.ProductResponse;
import com.daeseong.performancetest.dto.UpdateProductRequest;
import com.daeseong.performancetest.entity.Product;
import com.daeseong.performancetest.exception.ProductNotFoundException;
import com.daeseong.performancetest.repository.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService 단위 테스트")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Nested
    @DisplayName("createProduct 메서드는")
    class DescribeCreateProduct {

        @Test
        @DisplayName("새로운 제품을 생성한다")
        void shouldCreateNewProduct() {
            // Given
            CreateProductRequest request = new CreateProductRequest("Test Product", 10000, "Test Description");

            when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
                Product p = invocation.getArgument(0);
                return createProductWithId(p, 1L);
            });

            // When
            ProductResponse response = productService.createProduct(request);

            // Then
            assertThat(response.id()).isEqualTo(1L);
            assertThat(response.name()).isEqualTo("Test Product");
            assertThat(response.price()).isEqualTo(10000);
            assertThat(response.description()).isEqualTo("Test Description");
            verify(productRepository, times(1)).save(any(Product.class));
        }
    }

    @Nested
    @DisplayName("getProductById 메서드는")
    class DescribeGetProductById {

        @Test
        @DisplayName("ID로 제품을 조회한다")
        void shouldGetProductById() {
            // Given
            Long id = 1L;
            Product product = new Product("Test Product", 10000, "Test Description");
            Product productWithId = createProductWithId(product, id);

            when(productRepository.findById(id)).thenReturn(Optional.of(productWithId));

            // When
            ProductResponse response = productService.getProductById(id);

            // Then
            assertThat(response.id()).isEqualTo(id);
            assertThat(response.name()).isEqualTo("Test Product");
            verify(productRepository, times(1)).findById(id);
        }

        @Test
        @DisplayName("존재하지 않는 ID일 경우 예외를 던진다")
        void shouldThrowExceptionWhenNotFound() {
            // Given
            Long id = 999L;
            when(productRepository.findById(id)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> productService.getProductById(id))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining("Product not found: " + id);
        }
    }

    @Nested
    @DisplayName("getAllProducts 메서드는")
    class DescribeGetAllProducts {

        @Test
        @DisplayName("페이지네이션된 제품 목록을 반환한다")
        void shouldReturnPagedProducts() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Product product1 = new Product("Product 1", 10000, "Description 1");
            Product product2 = new Product("Product 2", 20000, "Description 2");
            Product product1WithId = createProductWithId(product1, 1L);
            Product product2WithId = createProductWithId(product2, 2L);

            Page<Product> productPage = new PageImpl<>(List.of(product1WithId, product2WithId));
            when(productRepository.findAll(pageable)).thenReturn(productPage);

            // When
            Page<ProductResponse> response = productService.getAllProducts(pageable);

            // Then
            assertThat(response.getContent()).hasSize(2);
            assertThat(response.getContent().get(0).name()).isEqualTo("Product 1");
            assertThat(response.getContent().get(1).name()).isEqualTo("Product 2");
            verify(productRepository, times(1)).findAll(pageable);
        }
    }

    @Nested
    @DisplayName("updateProduct 메서드는")
    class DescribeUpdateProduct {

        @Test
        @DisplayName("제품을 수정한다")
        void shouldUpdateProduct() {
            // Given
            Long id = 1L;
            UpdateProductRequest request = new UpdateProductRequest("Updated Product", 15000, "Updated Description");
            Product existing = new Product("Original Product", 10000, "Original Description");
            Product existingWithId = createProductWithId(existing, id);

            Product updated = new Product("Updated Product", 15000, "Updated Description");
            Product updatedWithId = createProductWithId(updated, id);

            when(productRepository.findById(id)).thenReturn(Optional.of(existingWithId));
            when(productRepository.save(any(Product.class))).thenReturn(updatedWithId);

            // When
            ProductResponse response = productService.updateProduct(id, request);

            // Then
            assertThat(response.name()).isEqualTo("Updated Product");
            assertThat(response.price()).isEqualTo(15000);
            verify(productRepository, times(1)).findById(id);
            verify(productRepository, times(1)).save(any(Product.class));
        }

        @Test
        @DisplayName("존재하지 않는 ID일 경우 예외를 던진다")
        void shouldThrowExceptionWhenNotFound() {
            // Given
            Long id = 999L;
            UpdateProductRequest request = new UpdateProductRequest("Updated", 15000, "Updated");
            when(productRepository.findById(id)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> productService.updateProduct(id, request))
                    .isInstanceOf(ProductNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteProduct 메서드는")
    class DescribeDeleteProduct {

        @Test
        @DisplayName("제품을 삭제한다")
        void shouldDeleteProduct() {
            // Given
            Long id = 1L;
            when(productRepository.existsById(id)).thenReturn(true);
            doNothing().when(productRepository).deleteById(id);

            // When
            productService.deleteProduct(id);

            // Then
            verify(productRepository, times(1)).existsById(id);
            verify(productRepository, times(1)).deleteById(id);
        }

        @Test
        @DisplayName("존재하지 않는 ID일 경우 예외를 던진다")
        void shouldThrowExceptionWhenNotFound() {
            // Given
            Long id = 999L;
            when(productRepository.existsById(id)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> productService.deleteProduct(id))
                    .isInstanceOf(ProductNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("bulkCreate 메서드는")
    class DescribeBulkCreate {

        @Test
        @DisplayName("여러 제품을 한번에 생성한다")
        void shouldCreateMultipleProducts() {
            // Given
            List<CreateProductRequest> requests = List.of(
                    new CreateProductRequest("Product 1", 10000, "Description 1"),
                    new CreateProductRequest("Product 2", 20000, "Description 2")
            );

            Product product1 = new Product("Product 1", 10000, "Description 1");
            Product product2 = new Product("Product 2", 20000, "Description 2");
            Product product1WithId = createProductWithId(product1, 1L);
            Product product2WithId = createProductWithId(product2, 2L);

            when(productRepository.saveAll(any(List.class))).thenReturn(List.of(product1WithId, product2WithId));

            // When
            List<ProductResponse> responses = productService.bulkCreate(requests);

            // Then
            assertThat(responses).hasSize(2);
            assertThat(responses.get(0).name()).isEqualTo("Product 1");
            assertThat(responses.get(1).name()).isEqualTo("Product 2");
            verify(productRepository, times(1)).saveAll(any(List.class));
            verify(productRepository, times(1)).flush();
        }
    }

    // 테스트 헬퍼 메서드: 리플렉션을 사용하여 ID 설정
    private Product createProductWithId(Product product, Long id) {
        try {
            java.lang.reflect.Field idField = Product.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(product, id);

            java.lang.reflect.Field createdAtField = Product.class.getDeclaredField("createdAt");
            createdAtField.setAccessible(true);
            createdAtField.set(product, java.time.LocalDateTime.now());

            java.lang.reflect.Field updatedAtField = Product.class.getDeclaredField("updatedAt");
            updatedAtField.setAccessible(true);
            updatedAtField.set(product, java.time.LocalDateTime.now());

            return product;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
