package com.mlsshop.mls_shop_codefirst.console;

import com.mlsshop.mls_shop_codefirst.entity.Discount;
import com.mlsshop.mls_shop_codefirst.repository.CartRepository;
import com.mlsshop.mls_shop_codefirst.repository.CustomerOrderRepository;
import com.mlsshop.mls_shop_codefirst.repository.DiscountRepository;
import com.mlsshop.mls_shop_codefirst.service.DiscountResult;
import com.mlsshop.mls_shop_codefirst.service.DiscountService;
import com.mlsshop.mls_shop_codefirst.service.InvalidPromoCodeException;
import com.mlsshop.mls_shop_codefirst.service.PricedLine;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Test of the shop entities, repositories and services: runs at startup. */
@Component
@Order(3)
@ConditionalOnProperty(name = "app.shop-test", havingValue = "true")
public class ShopTestRunner implements CommandLineRunner {

    private final DiscountRepository discountRepository;
    private final CartRepository cartRepository;
    private final CustomerOrderRepository orderRepository;
    private final DiscountService discountService;

    public ShopTestRunner(DiscountRepository discountRepository, CartRepository cartRepository,
                          CustomerOrderRepository orderRepository, DiscountService discountService) {
        this.discountRepository = discountRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.discountService = discountService;
    }

    @Override
    public void run(String... args) {
        System.out.println();
        System.out.println("########## SHOP TEST ##########");

        System.out.println();
        System.out.println(">>> Discounts valid now: findValidAt(now)");
        for (Discount d : discountRepository.findValidAt(LocalDateTime.now())) {
            System.out.printf(Locale.ROOT, "  %-20s %-10s %5.1f%%%n", d.getName(),
                    d.getCode() == null ? "(auto)" : d.getCode(), d.getDiscountPercent());
        }

        System.out.println();
        System.out.println(">>> Carts and orders of user n° 2");
        System.out.println("  cart: " + cartRepository.findDetailedByUserId(2).map(c -> "found").orElse("none"));
        System.out.println("  orders: " + orderRepository.findDetailedByUserId(2).size());

        // Carts built by hand: product ids and category ids come from the test data
        PricedLine tshirt3 = new PricedLine(1, 1, new BigDecimal("19.90"), 3);
        PricedLine tshirt1 = new PricedLine(1, 1, new BigDecimal("19.90"), 1);
        PricedLine jeans2 = new PricedLine(3, 2, new BigDecimal("59.90"), 2);
        PricedLine sneakers = new PricedLine(9, 5, new BigDecimal("89.90"), 1);
        PricedLine jacket = new PricedLine(5, 3, new BigDecimal("79.90"), 1);

        scenario("A. 1 t-shirt, no code", List.of(tshirt1), null);
        scenario("B. 3 t-shirts (3 x 19.90), no code", List.of(tshirt3), null);
        scenario("C. 2 jeans (2 x 59.90), no code", List.of(jeans2), null);
        scenario("D. sneakers + jacket (169.80), no code", List.of(sneakers, jacket), null);
        scenario("E. the same cart, code SNEAK20", List.of(sneakers, jacket), "SNEAK20");
        scenario("F. the same cart, code WELCOME10", List.of(sneakers, jacket), "WELCOME10");
        scenario("G. the same cart, code sneak20 (lowercase)", List.of(sneakers, jacket), "sneak20");
        scenario("H. code SUMMER25 (expired)", List.of(sneakers, jacket), "SUMMER25");
        scenario("I. unknown code NOPE", List.of(sneakers, jacket), "NOPE");
        scenario("J. code SNEAK20 with only t-shirts", List.of(tshirt3), "SNEAK20");

        System.out.println();
        System.out.println("########## END OF SHOP TEST ##########");
    }

    private void scenario(String title, List<PricedLine> lines, String code) {
        System.out.println();
        System.out.println(">>> " + title);
        try {
            DiscountResult result = discountService.findBestDiscount(2, lines, code);
            if (result.isPresent()) {
                System.out.printf(Locale.ROOT, "  Best discount: %s (%.2f off)%n",
                        result.discount().getName(), result.amount());
            } else {
                System.out.println("  No discount");
            }
        } catch (InvalidPromoCodeException e) {
            System.out.println("  Rejected: " + e.getMessage());
        }
    }
}