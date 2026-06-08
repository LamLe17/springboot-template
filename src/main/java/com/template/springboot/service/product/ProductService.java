package com.template.springboot.service.product;

import com.template.springboot.dto.request.product.CreateProductRequest;
import com.template.springboot.dto.request.product.UpdateProductRequest;
import com.template.springboot.dto.response.PageResponse;
import com.template.springboot.dto.response.ProductResponse;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    PageResponse<ProductResponse> getAllProducts(Pageable pageable);

    PageResponse<ProductResponse> searchProducts(String keyword, Pageable pageable);

    PageResponse<ProductResponse> getProductsByCategory(String category, Pageable pageable);

    ProductResponse getProductById(Long id);

    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse updateProduct(Long id, UpdateProductRequest request);

    void deleteProduct(Long id);
}
