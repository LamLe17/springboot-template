package com.template.springboot.service.product.impl;

import com.template.springboot.dto.request.product.CreateProductRequest;
import com.template.springboot.dto.request.product.UpdateProductRequest;
import com.template.springboot.dto.response.PageResponse;
import com.template.springboot.dto.response.ProductResponse;
import com.template.springboot.entity.Product;
import com.template.springboot.exception.AppException;
import com.template.springboot.exception.ErrorCode;
import com.template.springboot.mapper.ProductMapper;
import com.template.springboot.repository.ProductRepository;
import com.template.springboot.service.product.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getAllProducts(Pageable pageable) {
        return PageResponse.of(
                productRepository.findByActiveTrue(pageable)
                        .map(productMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        if (!StringUtils.hasText(keyword)) {
            return getAllProducts(pageable);
        }
        return PageResponse.of(
                productRepository.searchByKeyword(keyword, pageable)
                        .map(productMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProductsByCategory(String category, Pageable pageable) {
        return PageResponse.of(
                productRepository.findByCategoryAndActiveTrue(category, pageable)
                        .map(productMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND,
                        "Product not found with id: " + id));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        Product product = productMapper.toEntity(request);
        product = productRepository.save(product);
        log.info("Product created: {} (id={})", product.getName(), product.getId());
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND,
                        "Product not found with id: " + id));
        productMapper.updateEntity(request, product);
        product = productRepository.save(product);
        log.info("Product updated: {} (id={})", product.getName(), product.getId());
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND,
                        "Product not found with id: " + id));
        // Soft delete
        product.setActive(false);
        productRepository.save(product);
        log.info("Product soft-deleted: {}", id);
    }
}
