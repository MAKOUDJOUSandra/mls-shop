package com.mlsshop.mls_shop_codefirst.service;

import com.mlsshop.mls_shop_codefirst.entity.Category;
import com.mlsshop.mls_shop_codefirst.entity.Product;
import com.mlsshop.mls_shop_codefirst.repository.CategoryRepository;
import com.mlsshop.mls_shop_codefirst.repository.ProductRepository;
import com.mlsshop.mls_shop_codefirst.web.ProductForm;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.mlsshop.mls_shop_codefirst.cache.CacheNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import com.mlsshop.mls_shop_codefirst.cache.EvictProductCaches;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/** Accessor of the products: reads, adds and updates products for the web pages. */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductForm> findAll() {
        return productRepository.findAllWithCategory().stream()
                .map(ProductForm::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ProductForm> findById(Integer id) {
        return productRepository.findByIdWithCategory(id).map(ProductForm::fromEntity);
    }

    /** Categories sorted by name, for the selection list of the forms. */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.CATEGORIES)
    public List<Category> findAllCategories() {
        log.info("CACHE MISS: categories loaded from the database");
        return categoryRepository.findAll(Sort.by("name"));
    }

    /** True if another product (not the excluded one) already uses this reference. */
    @Transactional(readOnly = true)
    public boolean isSkuTaken(String sku, Integer excludedProductId) {
        if (sku == null || sku.isBlank()) {
            return false;
        }
        return productRepository.findBySku(sku.trim())
                .map(p -> !p.getId().equals(excludedProductId))
                .orElse(false);
    }

    /** AddEntity: creates a new product. */
    @Transactional
    @EvictProductCaches
    public ProductForm addProduct(ProductForm form) {
        Product product = new Product();
        copyFields(form, product);
        return ProductForm.fromEntity(productRepository.save(product));
    }

    /** UpdateEntity: updates an existing product. */
    @Transactional
    @EvictProductCaches
    public ProductForm updateProduct(ProductForm form) {
        Product product = productRepository.findById(form.getId())
                .orElseThrow(() -> new NoSuchElementException("Product " + form.getId() + " not found"));
        copyFields(form, product);
        return ProductForm.fromEntity(product); // the change is saved when the transaction ends
    }

    private void copyFields(ProductForm form, Product product) {
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown category: " + form.getCategoryId()));
        product.setName(form.getName().trim());
        product.setBrand(emptyToNull(form.getBrand()));
        product.setSku(emptyToNull(form.getSku()));
        product.setMaterial(emptyToNull(form.getMaterial()));
        product.setPrice(form.getPrice());
        product.setCategory(category);
        product.setActive(form.isActive());
    }

    /** An empty text field arrives as "" : we store null instead (the reference is unique). */
    private static String emptyToNull(String text) {
        return (text == null || text.isBlank()) ? null : text.trim();
    }

    /** API: the products. Only the public list (without includeInactive) is cached. */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.CATALOG, key = "'visible'", condition = "!#includeInactive")
    public List<Product> getProducts(boolean includeInactive) {
        log.info("CACHE MISS: products loaded from the database (includeInactive={})", includeInactive);
        return includeInactive
                ? productRepository.findAllWithCategory()
                : productRepository.findAllActiveWithCategory();
    }

    /** API: one product. A hidden product is found only when includeInactive is true. */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.PRODUCT, key = "#id", condition = "!#includeInactive", unless = "#result == null")
    public Optional<Product> getProduct(Integer id, boolean includeInactive) {
        log.info("CACHE MISS: product {} loaded from the database (includeInactive={})", id, includeInactive);
        return productRepository.findByIdWithCategory(id)
                .filter(p -> includeInactive || Boolean.TRUE.equals(p.getActive()));
    }

    /** API: creates a product from an entity built by the mapper, in the given category. */
    @Transactional
    @EvictProductCaches
    public Product createProduct(Product product, Integer categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown category: " + categoryId));

        String sku = emptyToNull(product.getSku());
        if (isSkuTaken(sku, null)) {
            throw new DuplicateReferenceException("This reference is already used by another product");
        }

        product.setName(product.getName().trim());
        product.setBrand(emptyToNull(product.getBrand()));
        product.setSku(sku);
        product.setMaterial(emptyToNull(product.getMaterial()));
        product.setCategory(category);
        Product saved = productRepository.save(product);
        log.info("Product created: id={}, sku={}, name={}", saved.getId(), saved.getSku(), saved.getName());
        return saved;
    }

    /** API: saves a product whose fields were updated by the mapper, in the given category. */
    @Transactional
    @EvictProductCaches
    public Product updateProduct(Product product, Integer categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown category: " + categoryId));

        String sku = emptyToNull(product.getSku());
        if (isSkuTaken(sku, product.getId())) {          // the product itself is excluded
            throw new DuplicateReferenceException("This reference is already used by another product");
        }

        product.setName(product.getName().trim());
        product.setBrand(emptyToNull(product.getBrand()));
        product.setSku(sku);
        product.setMaterial(emptyToNull(product.getMaterial()));
        product.setCategory(category);
        Product saved = productRepository.save(product);
        log.info("Product updated: id={}, sku={}, name={}", saved.getId(), saved.getSku(), saved.getName());
        return saved;
    }

    /** API: logical delete. The product is hidden (active = false), not removed from the database. */
    @Transactional
    @EvictProductCaches
    public boolean deactivateProduct(Integer id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isEmpty()) {
            log.warn("Logical delete refused: product {} not found", id);
            return false;
        }
        product.get().setActive(false);   // saved when the transaction ends
        log.info("Product {} hidden (logical delete)", id);
        return true;
    }
}