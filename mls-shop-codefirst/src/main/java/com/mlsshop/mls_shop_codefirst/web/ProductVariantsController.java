package com.mlsshop.mls_shop_codefirst.web;

import com.mlsshop.mls_shop_codefirst.service.ProductVariantService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** MVC controller of the product variants: Index and Create. */
@Controller
@RequestMapping("/variants")
public class ProductVariantsController {

    private final ProductVariantService variantService;

    public ProductVariantsController(ProductVariantService variantService) {
        this.variantService = variantService;
    }

    // ---------- Index ----------

    /** GET /variants : list of all the variants, with the name of their product. */
    @GetMapping
    public String index(Model model) {
        model.addAttribute("variants", variantService.findAll());
        return "variants/index";
    }

    // ---------- Create ----------

    /** GET /variants/create : shows the empty form. */
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("variantForm", new ProductVariantForm());
        model.addAttribute("products", variantService.findAllProducts());
        return "variants/create";
    }

    /** POST /variants/create : receives the form, validates it and saves. */
    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("variantForm") ProductVariantForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {

        // Rule of the database: one variant per product, size and color
        boolean fieldsAreValid = !result.hasFieldErrors("productId")
                && !result.hasFieldErrors("size")
                && !result.hasFieldErrors("color");
        if (fieldsAreValid && variantService.variantExists(form.getProductId(), form.getSize(), form.getColor())) {
            result.rejectValue("size", "duplicate",
                    "This product already has a variant with this size and color");
        }

        if (result.hasErrors()) {
            model.addAttribute("products", variantService.findAllProducts());
            return "variants/create";
        }

        ProductVariantForm saved = variantService.addVariant(form);
        redirect.addFlashAttribute("message", "Variant created: " + saved.getProductName()
                + " (" + saved.getSize() + ", " + saved.getColor() + ")");
        return "redirect:/variants";
    }
}