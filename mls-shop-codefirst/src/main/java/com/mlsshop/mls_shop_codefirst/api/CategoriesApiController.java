package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST API of the categories: used by the front-end to fill the selection list of the forms. */
@RestController
@RequestMapping("/api/categories")
public class CategoriesApiController {

    private final ProductService productService;
    private final CategoryMapper categoryMapper;

    public CategoriesApiController(ProductService productService, CategoryMapper categoryMapper) {
        this.productService = productService;
        this.categoryMapper = categoryMapper;
    }

    /** GET /api/categories : all the categories, sorted by name. */
    @GetMapping
    public List<CategoryDto> getAll() {
        return categoryMapper.toDtoList(productService.findAllCategories());
    }
}