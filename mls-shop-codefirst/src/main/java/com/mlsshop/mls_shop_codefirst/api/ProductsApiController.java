package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.mlsshop.mls_shop_codefirst.entity.Product;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

import java.util.List;

/** REST API of the products: returns JSON data, not web pages. */
@RestController
@RequestMapping("/api/products")
public class ProductsApiController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductsApiController(ProductService productService, ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    /** GET /api/products : the visible products (all the products with includeInactive=true). */
    @GetMapping
    public List<ProductDto> getAll(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return productMapper.toDtoList(productService.getProducts(includeInactive));
    }

    /** GET /api/products/{id} : one product, or 404 (a hidden product is found only with includeInactive=true). */
    @GetMapping("/{id}")
    public ProductDto getById(@PathVariable Integer id,
                              @RequestParam(defaultValue = "false") boolean includeInactive) {
        return productService.getProduct(id, includeInactive)
                .map(productMapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    /** POST /api/products : creates a product from the JSON body of the request. */
    @PostMapping
    public ResponseEntity<ProductDto> create(@Valid @RequestBody ProductRequest request) {
        Product created = productService.createProduct(productMapper.toEntity(request), request.categoryId());
        ProductDto dto = productMapper.toDto(created);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(dto.id()).toUri();
        return ResponseEntity.created(location).body(dto);   // 201 Created + Location header
    }

    /** PUT /api/products/{id} : replaces the data of an existing product. */
    @PutMapping("/{id}")
    public ProductDto update(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
        Product product = productService.getProduct(id, true)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        productMapper.updateEntity(request, product);     // request values copied onto the loaded entity
        Product saved = productService.updateProduct(product, request.categoryId());
        return productMapper.toDto(saved);
    }

    /** DELETE /api/products/{id} : logical delete (the product becomes inactive). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!productService.deactivateProduct(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return ResponseEntity.noContent().build();   // 204 No Content
    }
}