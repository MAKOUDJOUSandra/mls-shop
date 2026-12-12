package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.service.CartService;
import com.mlsshop.mls_shop_codefirst.service.CartSummary;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST API of the cart of a user. The business rules are in CartService. */
@RestController
@RequestMapping("/api/users/{userId}/cart")
public class CartApiController {

    private final CartService cartService;

    public CartApiController(CartService cartService) {
        this.cartService = cartService;
    }

    /** GET : the cart, with the best discount (a promo code may be given). */
    @GetMapping
    public CartSummary getCart(@PathVariable Integer userId,
                               @RequestParam(required = false) String promoCode) {
        return cartService.getCart(userId, promoCode);
    }

    /** POST /items : adds a variant (the quantities add up if it is already in the cart). */
    @PostMapping("/items")
    public CartSummary addItem(@PathVariable Integer userId, @Valid @RequestBody AddCartItemRequest request) {
        return cartService.addItem(userId, request.variantId(), request.quantity());
    }

    /** PUT /items/{variantId} : sets the quantity of a line. */
    @PutMapping("/items/{variantId}")
    public CartSummary updateQuantity(@PathVariable Integer userId, @PathVariable Integer variantId,
                                      @Valid @RequestBody UpdateQuantityRequest request) {
        return cartService.updateQuantity(userId, variantId, request.quantity());
    }

    /** DELETE /items/{variantId} : removes a line (returns the new cart). */
    @DeleteMapping("/items/{variantId}")
    public CartSummary removeItem(@PathVariable Integer userId, @PathVariable Integer variantId) {
        return cartService.removeItem(userId, variantId);
    }

    /** DELETE : empties the cart. */
    @DeleteMapping
    public ResponseEntity<Void> clear(@PathVariable Integer userId) {
        cartService.clear(userId);
        return ResponseEntity.noContent().build();   // 204
    }
}