package com.mlsshop.mls_shop_codefirst.console;

import com.mlsshop.mls_shop_codefirst.entity.ProductVariant;
import com.mlsshop.mls_shop_codefirst.repository.ProductVariantRepository;
import com.mlsshop.mls_shop_codefirst.service.BusinessRuleException;
import com.mlsshop.mls_shop_codefirst.service.CartLineView;
import com.mlsshop.mls_shop_codefirst.service.CartService;
import com.mlsshop.mls_shop_codefirst.service.CartSummary;
import com.mlsshop.mls_shop_codefirst.service.ResourceNotFoundException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.function.Supplier;

/** Test of the cart rules, with the cart of user n° 3 (Ana). Enabled with app.cart-test=true. */
@Component
@Order(4)
@ConditionalOnProperty(name = "app.cart-test", havingValue = "true")
public class CartTestRunner implements CommandLineRunner {

    private static final int USER = 3;

    private final CartService cartService;
    private final ProductVariantRepository variantRepository;

    public CartTestRunner(CartService cartService, ProductVariantRepository variantRepository) {
        this.cartService = cartService;
        this.variantRepository = variantRepository;
    }

    @Override
    public void run(String... args) {
        System.out.println();
        System.out.println("########## CART TEST (user n° " + USER + ") ##########");

        cartService.clear(USER);   // the test can be run again and again
        int tshirt = variantId("PRD-0001", "M", "White");     // 22.90
        int jeans = variantId("PRD-0003", "30", "Blue");      // 59.90, stock 10
        int sneakers = variantId("PRD-0009", "40", "White");  // 89.90
        int outOfStock = variantId("PRD-0005", "L", "Black"); // stock 0

        step("1. Empty cart", () -> cartService.getCart(USER, null));
        step("2. Add 2 t-shirts", () -> cartService.addItem(USER, tshirt, 2));
        step("3. Add 1 more t-shirt (quantities add up: 3)", () -> cartService.addItem(USER, tshirt, 1));
        step("4. Set the t-shirt quantity to 1", () -> cartService.updateQuantity(USER, tshirt, 1));
        step("5. Add 2 jeans", () -> cartService.addItem(USER, jeans, 2));
        step("6. Add the sneakers", () -> cartService.addItem(USER, sneakers, 1));
        step("7. The same cart with the code SNEAK20", () -> cartService.getCart(USER, "SNEAK20"));
        step("8. The same cart with the code WELCOME10", () -> cartService.getCart(USER, "WELCOME10"));

        step("9. Add a quantity of 0", () -> cartService.addItem(USER, tshirt, 0));
        step("10. Add a variant without stock", () -> cartService.addItem(USER, outOfStock, 1));
        step("11. Add 100 jeans (the stock is 10)", () -> cartService.addItem(USER, jeans, 100));
        step("12. Add a variant that does not exist", () -> cartService.addItem(USER, 99999, 1));
        step("13. Add to the cart of a user that does not exist", () -> cartService.addItem(999, tshirt, 1));

        step("14. Remove the sneakers", () -> cartService.removeItem(USER, sneakers));
        step("15. Remove the sneakers again", () -> cartService.removeItem(USER, sneakers));

        cartService.clear(USER);
        step("16. Cart emptied", () -> cartService.getCart(USER, null));

        System.out.println();
        System.out.println("########## END OF CART TEST ##########");
    }

    /** The variants are found with the sku of the product, the size and the color. */
    private int variantId(String sku, String size, String color) {
        return variantRepository.findAllWithProduct().stream()
                .filter(v -> sku.equals(v.getProduct().getSku()) && size.equals(v.getSize()) && color.equals(v.getColor()))
                .map(ProductVariant::getId)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Test variant not found: " + sku + " " + size + " " + color));
    }

    private void step(String title, Supplier<CartSummary> action) {
        System.out.println();
        System.out.println(">>> " + title);
        try {
            print(action.get());
        } catch (BusinessRuleException | ResourceNotFoundException e) {
            System.out.println("  Rejected (" + e.getClass().getSimpleName() + "): " + e.getMessage());
        }
    }

    private void print(CartSummary cart) {
        if (cart.lines().isEmpty()) {
            System.out.println("  (the cart is empty)  total " + cart.total());
            return;
        }
        for (CartLineView line : cart.lines()) {
            System.out.printf(Locale.ROOT, "  %d x %-26s (%s, %s)  %6.2f  = %7.2f%n", line.quantity(),
                    line.productName(), line.size(), line.color(), line.unitPrice(), line.lineTotal());
        }
        System.out.printf(Locale.ROOT, "  Subtotal %.2f | Discount: %s | Total %.2f%n", cart.subtotal(),
                cart.discountName() == null ? "none"
                        : cart.discountName() + " -" + cart.discountAmount(), cart.total());
    }
}