package com.mlsshop.mls_shop_codefirst.web;

import com.mlsshop.mls_shop_codefirst.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** MVC controller of the products: Index, Details, Create and Edit. */
@Controller
@RequestMapping("/products")
public class ProductsController {

    private final ProductService productService;

    public ProductsController(ProductService productService) {
        this.productService = productService;
    }

    // ---------- Index and Details ----------

    @GetMapping
    public String index(Model model) {
        model.addAttribute("products", productService.findAll());
        return "products/index";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Integer id, Model model) {
        model.addAttribute("product", findOr404(id));
        return "products/details";
    }

    // ---------- Create ----------

    /** GET /products/create : shows the empty form. */
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        model.addAttribute("categories", productService.findAllCategories());
        return "products/create";
    }

    /** POST /products/create : receives the form, validates it and saves. */
    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("productForm") ProductForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        checkSkuIsFree(form, null, result);
        if (result.hasErrors()) {
            model.addAttribute("categories", productService.findAllCategories());
            return "products/create";
        }
        ProductForm saved = productService.addProduct(form);
        redirect.addFlashAttribute("message", "Product created: " + saved.getName());
        return "redirect:/products/" + saved.getId();
    }

    // ---------- Edit ----------

    /** GET /products/{id}/edit : shows the form filled with the product. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("productForm", findOr404(id));
        model.addAttribute("categories", productService.findAllCategories());
        return "products/edit";
    }

    /** POST /products/{id}/edit : receives the form, validates it and saves. */
    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Integer id, @Valid @ModelAttribute("productForm") ProductForm form,
                       BindingResult result, Model model, RedirectAttributes redirect) {
        form.setId(id);
        checkSkuIsFree(form, id, result);
        if (result.hasErrors()) {
            model.addAttribute("categories", productService.findAllCategories());
            return "products/edit";
        }
        ProductForm saved = productService.updateProduct(form);
        redirect.addFlashAttribute("message", "Product updated: " + saved.getName());
        return "redirect:/products/" + id;
    }

    // ---------- Helpers ----------

    private ProductForm findOr404(Integer id) {
        return productService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private void checkSkuIsFree(ProductForm form, Integer excludedId, BindingResult result) {
        if (productService.isSkuTaken(form.getSku(), excludedId)) {
            result.rejectValue("sku", "duplicate", "This reference is already used by another product");
        }
    }
}