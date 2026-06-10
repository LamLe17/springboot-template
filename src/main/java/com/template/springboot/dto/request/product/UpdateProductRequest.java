package com.template.springboot.dto.request.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Update product request — all fields are optional (partial update)")
public class UpdateProductRequest {

    @Size(min = 1, max = 200, message = "Product name must be between 1 and 200 characters")
    @Schema(description = "Product name", example = "Wireless Headphones Pro")
    private String name;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    @Schema(description = "Product description")
    private String description;

    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Invalid price format")
    @Schema(description = "Product price", example = "39.99")
    private BigDecimal price;

    @Min(value = 0, message = "Stock cannot be negative")
    @Schema(description = "Stock quantity", example = "50")
    private Integer stock;

    @Size(max = 100, message = "Category must not exceed 100 characters")
    @Schema(description = "Product category", example = "Electronics")
    private String category;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    @Schema(description = "Product image URL")
    private String imageUrl;

    @Schema(description = "Product active status", example = "true")
    private Boolean active;
}
