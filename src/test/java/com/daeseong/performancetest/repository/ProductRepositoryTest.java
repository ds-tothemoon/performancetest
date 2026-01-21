package com.daeseong.performancetest.repository;

import com.daeseong.performancetest.entity.Product;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
@DisplayName("ProductRepository Integration Tests")
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @AfterEach
    void tearDown() {
        productRepository.deleteAll();
    }

    private Product createTestProduct(String name, Integer price, String description) {
        return new Product(name, price, description);
    }

    @Test
    @DisplayName("save: Product 저장 및 ID 생성")
    void save_product_persistsAndGeneratesId() {
        // Given
        Product product = createTestProduct("Test Product", 10000, "Description");

        // When
        Product saved = productRepository.save(product);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Test Product");
        assertThat(saved.getPrice()).isEqualTo(10000);
    }

    @Test
    @DisplayName("findById: 존재하는 ID로 조회")
    void findById_existingId_returnsProduct() {
        // Given
        Product product = createTestProduct("Find Test", 15000, "Find Description");
        Product saved = productRepository.save(product);

        // When
        Optional<Product> found = productRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Find Test");
        assertThat(found.get().getPrice()).isEqualTo(15000);
    }

    @Test
    @DisplayName("findById: 존재하지 않는 ID로 조회")
    void findById_nonExistingId_returnsEmpty() {
        // When
        Optional<Product> found = productRepository.findById(999999L);

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll: 전체 목록 조회")
    void findAll_returnsAllProducts() {
        // Given
        productRepository.save(createTestProduct("Product 1", 10000, "Desc 1"));
        productRepository.save(createTestProduct("Product 2", 20000, "Desc 2"));
        productRepository.save(createTestProduct("Product 3", 30000, "Desc 3"));

        // When
        List<Product> products = productRepository.findAll();

        // Then
        assertThat(products).hasSize(3);
        assertThat(products).extracting(Product::getName)
                .containsExactlyInAnyOrder("Product 1", "Product 2", "Product 3");
    }

    @Test
    @DisplayName("findAll(Pageable): 페이지네이션 목록 조회")
    void findAll_withPageable_returnsPagedResult() {
        // Given
        for (int i = 1; i <= 25; i++) {
            productRepository.save(createTestProduct("Product " + i, 10000 + i, "Desc " + i));
        }

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Product> page = productRepository.findAll(pageable);

        // Then
        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getNumber()).isEqualTo(0);
        assertThat(page.isFirst()).isTrue();
    }

    @Test
    @DisplayName("count: 전체 레코드 수 조회")
    void count_returnsTotalCount() {
        // Given
        productRepository.save(createTestProduct("Product 1", 10000, "Desc 1"));
        productRepository.save(createTestProduct("Product 2", 20000, "Desc 2"));

        // When
        long count = productRepository.count();

        // Then
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("deleteById: ID로 삭제")
    void deleteById_existingId_deletesProduct() {
        // Given
        Product product = productRepository.save(
                createTestProduct("Delete Test", 10000, "Delete Desc")
        );
        Long id = product.getId();

        // When
        productRepository.deleteById(id);

        // Then
        Optional<Product> deleted = productRepository.findById(id);
        assertThat(deleted).isEmpty();
    }

    @Test
    @DisplayName("existsById: 존재하는 ID 확인")
    void existsById_existingId_returnsTrue() {
        // Given
        Product product = productRepository.save(
                createTestProduct("Exists Test", 10000, "Exists Desc")
        );

        // When
        boolean exists = productRepository.existsById(product.getId());

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsById: 존재하지 않는 ID 확인")
    void existsById_nonExistingId_returnsFalse() {
        // When
        boolean exists = productRepository.existsById(999999L);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("saveAll: 대량 저장 성능 테스트")
    void saveAll_bulkInsert_persistsAllProducts() {
        // Given
        List<Product> products = List.of(
                createTestProduct("Bulk 1", 10000, "Desc 1"),
                createTestProduct("Bulk 2", 20000, "Desc 2"),
                createTestProduct("Bulk 3", 30000, "Desc 3"),
                createTestProduct("Bulk 4", 40000, "Desc 4"),
                createTestProduct("Bulk 5", 50000, "Desc 5")
        );

        // When
        List<Product> saved = productRepository.saveAll(products);

        // Then
        assertThat(saved).hasSize(5);
        assertThat(saved).allMatch(p -> p.getId() != null);
        assertThat(productRepository.count()).isEqualTo(5);
    }

    @Test
    @DisplayName("JPA Auditing: createdAt, updatedAt 자동 설정")
    void audit_dates_areAutomaticallySet() {
        // Given
        Product product = createTestProduct("Audit Test", 10000, "Audit Desc");

        // When
        Product saved = productRepository.save(product);

        // Then
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getCreatedAt()).isEqualTo(saved.getUpdatedAt());
    }
}
