package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Product;
import com.mlsshop.mls_shop_codefirst.entity.ProductVariant;
import com.mlsshop.mls_shop_codefirst.repository.ProductRepository;
import com.mlsshop.mls_shop_codefirst.repository.ProductVariantRepository;
import com.mlsshop.mls_shop_codefirst.web.ProductVariantForm;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.mlsshop.mls_shop_codefirst.cache.CacheNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;

import java.util.List;

/** Accessor of the product variants: reads and adds variants for the web pages. */
@Service
public class ProductVariantService {

    private final ProductVariantRepository variantRepository;
    private final ProductRepository productRepository;
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    public ProductVariantService(ProductVariantRepository variantRepository,
                                 ProductRepository productRepository) {
        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
    }

    /** Index: all the variants, with the name of their product. */
    @Transactional(readOnly = true)
    public List<ProductVariantForm> findAll() {
        return variantRepository.findAllWithProduct().stream()
                .map(ProductVariantForm::fromEntity)
                .toList();
    }

    /** Products sorted by name, for the selection list of the form. */
    @Transactional(readOnly = true)
    public List<Product> findAllProducts() {
        return productRepository.findAll(Sort.by("name"));
    }

    /** True if this product already has a variant with the same size and color. */
    @Transactional(readOnly = true)
    public boolean variantExists(Integer productId, String size, String color) {
        if (productId == null || size == null || color == null) {
            return false;
        }
        return variantRepository.existsByProductIdAndSizeIgnoreCaseAndColorIgnoreCase(
                productId, size.trim(), color.trim());
    }

    /** Create: adds a new variant to an existing product. */
    @Transactional
    @CacheEvict(cacheNames = CacheNames.VARIANTS, allEntries = true)
    public ProductVariantForm addVariant(ProductVariantForm form) {
        Product product = productRepository.findById(form.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + form.getProductId()));
        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setSize(form.getSize().trim());
        variant.setColor(form.getColor().trim());
        variant.setStock(form.getStock());
        ProductVariantForm saved = ProductVariantForm.fromEntity(variantRepository.save(variant));
        log.info("Variant created: product {}, size {}, color {}, stock {}", saved.getProductId(), saved.getSize(), saved.getColor(), saved.getStock());
        return saved;
    }

    /** The variants of a visible product (a hidden or unknown product is "not found"). */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.VARIANTS, key = "#productId")
    public List<ProductVariant> getVariantsOfProduct(Integer productId) {
        log.info("CACHE MISS: variants of product {} loaded from the database", productId);
        productRepository.findById(productId)
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return variantRepository.findByProductIdOrderBySizeAscColorAsc(productId);
    }
}