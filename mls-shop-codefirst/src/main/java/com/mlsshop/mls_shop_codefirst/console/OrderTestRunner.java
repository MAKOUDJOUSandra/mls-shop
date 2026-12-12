package com.mlsshop.mls_shop_codefirst.console;

import com.mlsshop.mls_shop_codefirst.entity.ProductVariant;
import com.mlsshop.mls_shop_codefirst.repository.ProductVariantRepository;
import com.mlsshop.mls_shop_codefirst.service.BusinessRuleException;
import com.mlsshop.mls_shop_codefirst.service.CartService;
import com.mlsshop.mls_shop_codefirst.service.OrderLineView;
import com.mlsshop.mls_shop_codefirst.service.OrderService;
import com.mlsshop.mls_shop_codefirst.service.OrderSummary;
import com.mlsshop.mls_shop_codefirst.service.ResourceNotFoundException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Test of the orders, with Lucas (user 2) and Ana (user 3). Enabled with app.order-test=true.
 * It changes stocks and creates orders, then puts everything back as it was.
 */
@Component
@Order(5)
@ConditionalOnProperty(name = "app.order-test", havingValue = "true")
public class OrderTestRunner implements CommandLineRunner {

    private static final int LUCAS = 2;
    private static final int ANA = 3;

    private final OrderService orderService;
    private final CartService cartService;
    private final ProductVariantRepository variantRepository;
    private final JdbcTemplate jdbc;

    public OrderTestRunner(OrderService orderService, CartService cartService,
                           ProductVariantRepository variantRepository, JdbcTemplate jdbc) {
        this.orderService = orderService;
        this.cartService = cartService;
        this.variantRepository = variantRepository;
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        System.out.println();
        System.out.println("########## ORDER TEST ##########");

        Map<Integer, Integer> savedStocks = snapshotStocks();
        resetTestData();
        try {
            int tshirt = variantId("PRD-0001", "M", "White");
            int jeans = variantId("PRD-0003", "30", "Blue");
            int sneakers = variantId("PRD-0009", "40", "White");
            int jacket = variantId("PRD-0005", "M", "Green");

            step("1. Ana orders with an empty cart", () -> orderService.placeOrder(ANA, null));

            cartService.addItem(ANA, jeans, 2);
            cartService.addItem(ANA, sneakers, 1);
            printStocks("before", jeans, sneakers);
            step("2. Ana orders 2 jeans + the sneakers, no code", () -> orderService.placeOrder(ANA, null));
            printStocks("after ", jeans, sneakers);
            System.out.println("  Cart of Ana afterwards: " + cartService.getCart(ANA, null).itemCount() + " items");

            cartService.addItem(LUCAS, sneakers, 1);
            cartService.addItem(LUCAS, jacket, 1);
            step("3. Lucas orders the sneakers + the windbreaker with the code SNEAK20",
                    () -> orderService.placeOrder(LUCAS, "SNEAK20"));

            cartService.addItem(LUCAS, tshirt, 1);
            step("4a. Lucas orders a t-shirt with the code WELCOME10 (first time)",
                    () -> orderService.placeOrder(LUCAS, "WELCOME10"));
            cartService.addItem(LUCAS, tshirt, 1);
            step("4b. Lucas tries the code WELCOME10 again", () -> orderService.placeOrder(LUCAS, "WELCOME10"));
            cartService.clear(LUCAS);

            // Someone else buys the jeans while Ana's cart waits: the order must fail and change nothing
            cartService.addItem(ANA, sneakers, 1);
            cartService.addItem(ANA, jeans, 3);
            jdbc.update("UPDATE product_variant SET stock = 1 WHERE id = ?", jeans);
            printStocks("before", sneakers, jeans);
            step("5. Ana orders, but only 1 pair of jeans is left (she wants 3)", () -> orderService.placeOrder(ANA, null));
            printStocks("after ", sneakers, jeans);
            System.out.println("  Orders of Ana: " + orderService.getOrders(ANA).size()
                    + " | cart: " + cartService.getCart(ANA, null).itemCount() + " items");

            // A product is hidden while it waits in the cart
            cartService.removeItem(ANA, jeans);
            jdbc.update("UPDATE product SET is_active = FALSE WHERE sku = 'PRD-0009'");
            step("6. Ana orders, but the sneakers have been hidden", () -> orderService.placeOrder(ANA, null));
            jdbc.update("UPDATE product SET is_active = TRUE WHERE sku = 'PRD-0009'");

            System.out.println();
            System.out.println(">>> Uses of the discounts recorded in the database");
            jdbc.query("SELECT d.name, COUNT(*) AS uses FROM discount_usage du JOIN discount d ON d.id = du.discount_id "
                            + "GROUP BY d.name ORDER BY d.name",
                    rs -> { System.out.println("  " + rs.getString("name") + ": " + rs.getInt("uses")); });

            printHistory("Ana", ANA);
            printHistory("Lucas", LUCAS);
        } finally {
            resetTestData();
            restoreStocks(savedStocks);
            System.out.println();
            System.out.println("  (the test data has been put back as it was)");
        }

        System.out.println();
        System.out.println("########## END OF ORDER TEST ##########");
    }

    // ---------- helpers ----------

    private void step(String title, Supplier<OrderSummary> action) {
        System.out.println();
        System.out.println(">>> " + title);
        try {
            print(action.get());
        } catch (BusinessRuleException | ResourceNotFoundException e) {
            System.out.println("  Rejected (" + e.getClass().getSimpleName() + "): " + e.getMessage());
        }
    }

    private void print(OrderSummary order) {
        System.out.println("  Order n° " + order.orderId() + " (" + order.status() + ")");
        for (OrderLineView line : order.lines()) {
            System.out.printf(Locale.ROOT, "  %d x %-26s (%s, %s)  %6.2f  = %7.2f%n", line.quantity(),
                    line.productName(), line.size(), line.color(), line.unitPrice(), line.lineTotal());
        }
        System.out.printf(Locale.ROOT, "  Subtotal %.2f | Discount: %s | Total %.2f%n", order.subtotal(),
                order.discountName() == null ? "none" : order.discountName() + " -" + order.discountAmount(),
                order.total());
    }

    private void printHistory(String name, int userId) {
        System.out.println();
        System.out.println(">>> Orders of " + name + " (newest first)");
        for (OrderSummary o : orderService.getOrders(userId)) {
            System.out.printf(Locale.ROOT, "  order n° %d: %d items, total %.2f%n", o.orderId(), o.itemCount(), o.total());
        }
    }

    private void printStocks(String moment, int... variantIds) {
        StringBuilder text = new StringBuilder("  Stock " + moment + ":");
        for (int id : variantIds) {
            text.append(" variant ").append(id).append(" = ")
                    .append(jdbc.queryForObject("SELECT stock FROM product_variant WHERE id = ?", Integer.class, id));
        }
        System.out.println(text);
    }

    private int variantId(String sku, String size, String color) {
        return variantRepository.findAllWithProduct().stream()
                .filter(v -> sku.equals(v.getProduct().getSku()) && size.equals(v.getSize()) && color.equals(v.getColor()))
                .map(ProductVariant::getId)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Test variant not found: " + sku + " " + size + " " + color));
    }

    private Map<Integer, Integer> snapshotStocks() {
        Map<Integer, Integer> stocks = new HashMap<>();
        jdbc.query("SELECT id, stock FROM product_variant", rs -> { stocks.put(rs.getInt("id"), rs.getInt("stock")); });
        return stocks;
    }

    private void restoreStocks(Map<Integer, Integer> stocks) {
        stocks.forEach((id, stock) -> jdbc.update("UPDATE product_variant SET stock = ? WHERE id = ?", stock, id));
    }

    /** Deletes the orders of the two test users (their lines and uses of discounts go with them) and their carts. */
    private void resetTestData() {
        jdbc.update("DELETE FROM orders WHERE user_id IN (?, ?)", LUCAS, ANA);
        jdbc.update("UPDATE product SET is_active = TRUE WHERE sku = 'PRD-0009'");
        cartService.clear(LUCAS);
        cartService.clear(ANA);
    }
}