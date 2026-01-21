package com.daeseong.performancetest.controller;

import com.daeseong.performancetest.dto.CreateProductRequest;
import com.daeseong.performancetest.dto.UpdateProductRequest;
import com.daeseong.performancetest.entity.Product;
import com.daeseong.performancetest.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DisplayName("ProductController Integration Tests")
class ProductControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ProductRepository productRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @AfterEach
    void tearDown() {
        productRepository.deleteAll();
    }

    @Test
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Nested
    @DisplayName("POST /api/products")
    class DescribePostProducts {

        @Test
        @DisplayName("creates new product and returns 201")
        void shouldCreateProductAndReturn201() throws Exception {
            setup();
            // Given
            CreateProductRequest request = new CreateProductRequest("Test Product", 10000, "Test Description");

            // When
            var result = mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            // Then
            result.andDo(print())
                    .andExpect(status().isCreated())
                    .andExpect(header().exists("Location"))
                    .andExpect(jsonPath("$.id").exists())
                    .andExpect(jsonPath("$.name").value("Test Product"))
                    .andExpect(jsonPath("$.price").value(10000))
                    .andExpect(jsonPath("$.description").value("Test Description"))
                    .andExpect(jsonPath("$.createdAt").exists())
                    .andExpect(jsonPath("$.updatedAt").exists());
        }

        @Test
        @DisplayName("returns 400 for invalid request")
        void shouldReturn400ForInvalidRequest() throws Exception {
            setup();
            // Given
            CreateProductRequest request = new CreateProductRequest("", -100, "Description");

            // When
            var result = mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            // Then
            result.andDo(print())
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/products/bulk")
    class DescribePostProductsBulk {

        @Test
        @DisplayName("creates multiple products and returns 201")
        void shouldCreateMultipleProductsAndReturn201() throws Exception {
            setup();
            // Given
            List<CreateProductRequest> requests = List.of(
                    new CreateProductRequest("Product 1", 10000, "Description 1"),
                    new CreateProductRequest("Product 2", 20000, "Description 2"),
                    new CreateProductRequest("Product 3", 30000, "Description 3")
            );

            // When
            var result = mockMvc.perform(post("/api/products/bulk")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(requests)));

            // Then
            result.andDo(print())
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[0].name").value("Product 1"))
                    .andExpect(jsonPath("$[1].name").value("Product 2"))
                    .andExpect(jsonPath("$[2].name").value("Product 3"));
        }
    }

    @Nested
    @DisplayName("GET /api/products/{id}")
    class DescribeGetProductById {

        @Test
        @DisplayName("returns product with 200")
        void shouldReturnProductAnd200() throws Exception {
            setup();
            // Given
            Product product = new Product("Test Product", 10000, "Test Description");
            Product saved = productRepository.save(product);

            // When
            var result = mockMvc.perform(get("/api/products/{id}", saved.getId()));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(saved.getId()))
                    .andExpect(jsonPath("$.name").value("Test Product"))
                    .andExpect(jsonPath("$.price").value(10000));
        }

        @Test
        @DisplayName("returns 404 when not found")
        void shouldReturn404WhenNotFound() throws Exception {
            setup();
            // When
            var result = mockMvc.perform(get("/api/products/{id}", 99999L));

            // Then
            result.andDo(print())
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/products")
    class DescribeGetAllProducts {

        @Test
        @DisplayName("returns paginated product list")
        void shouldReturnPagedProducts() throws Exception {
            setup();
            // Given
            for (int i = 1; i <= 5; i++) {
                Product product = new Product("Product " + i, 10000 * i, "Description " + i);
                productRepository.save(product);
            }

            // When
            var result = mockMvc.perform(get("/api/products")
                    .param("page", "0")
                    .param("size", "3"));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content", hasSize(3)))
                    .andExpect(jsonPath("$.totalElements").value(5))
                    .andExpect(jsonPath("$.totalPages").value(2))
                    .andExpect(jsonPath("$.number").value(0));
        }

        @Test
        @DisplayName("works with default pagination")
        void shouldWorkWithDefaultPagination() throws Exception {
            setup();
            // Given
            Product product = new Product("Test Product", 10000, "Test Description");
            productRepository.save(product);

            // When
            var result = mockMvc.perform(get("/api/products"));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }
    }

    @Nested
    @DisplayName("PUT /api/products/{id}")
    class DescribePutProductById {

        @Test
        @DisplayName("updates product and returns 200")
        void shouldUpdateProductAndReturn200() throws Exception {
            setup();
            // Given
            Product product = new Product("Original Product", 10000, "Original Description");
            Product saved = productRepository.save(product);

            UpdateProductRequest request = new UpdateProductRequest("Updated Product", 15000, "Updated Description");

            // When
            var result = mockMvc.perform(put("/api/products/{id}", saved.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(saved.getId()))
                    .andExpect(jsonPath("$.name").value("Updated Product"))
                    .andExpect(jsonPath("$.price").value(15000))
                    .andExpect(jsonPath("$.description").value("Updated Description"));
        }

        @Test
        @DisplayName("returns 404 when not found")
        void shouldReturn404WhenNotFound() throws Exception {
            setup();
            // Given
            UpdateProductRequest request = new UpdateProductRequest("Updated", 15000, "Updated");

            // When
            var result = mockMvc.perform(put("/api/products/{id}", 99999L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            // Then
            result.andDo(print())
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/products/{id}")
    class DescribeDeleteProductById {

        @Test
        @DisplayName("deletes product and returns 204")
        void shouldDeleteProductAndReturn204() throws Exception {
            setup();
            // Given
            Product product = new Product("Test Product", 10000, "Test Description");
            Product saved = productRepository.save(product);

            // When
            var result = mockMvc.perform(delete("/api/products/{id}", saved.getId()));

            // Then
            result.andDo(print())
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("returns 404 when not found")
        void shouldReturn404WhenNotFound() throws Exception {
            setup();
            // When
            var result = mockMvc.perform(delete("/api/products/{id}", 99999L));

            // Then
            result.andDo(print())
                    .andExpect(status().isNotFound());
        }
    }
}
