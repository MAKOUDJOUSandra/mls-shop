package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.service.ProductVariantService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST API of the variants of a product: what the customer can choose (size, color, stock). */
@RestController
@RequestMapping("/api/products/{productId}/variants")
public class VariantsApiController {

    private final ProductVariantService variantService;

    public VariantsApiController(ProductVariantService variantService) {
        this.variantService = variantService;
    }

    /** GET /api/products/{productId}/variants : the variants of a visible product. */
    @GetMapping
    public List<VariantDto> getAll(@PathVariable Integer productId) {
        return variantService.getVariantsOfProduct(productId).stream()
                .map(VariantDto::fromEntity)
                .toList();
    }
}