package com.mlsshop.mls_shop_codefirst.console;

import com.mlsshop.mls_shop_codefirst.entity.Category;
import com.mlsshop.mls_shop_codefirst.entity.Product;
import com.mlsshop.mls_shop_codefirst.entity.Review;
import com.mlsshop.mls_shop_codefirst.repository.CategoryRepository;
import com.mlsshop.mls_shop_codefirst.repository.ProductRepository;
import com.mlsshop.mls_shop_codefirst.repository.ReviewRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.util.List;
import java.util.Locale;

/**
 * Console test application: calls the repositories and prints the results.
 * Runs automatically when Spring Boot starts.
 */
@Component
@Order(1)
@ConditionalOnProperty(name = "app.orm-test", havingValue = "true")
public class TestOrmRunner implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;

    public TestOrmRunner(CategoryRepository categoryRepository,
                         ProductRepository productRepository,
                         ReviewRepository reviewRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    public void run(String... args) {
        System.out.println();
        System.out.println("########## CODE FIRST TEST (JPA / Hibernate + Flyway) ##########");

        title("1. All categories: categoryRepository.findAll()");
        for (Category c : categoryRepository.findAll()) {
            System.out.printf("  %d - %s (%s)%n", c.getId(), c.getName(), c.getDescription());
        }

        title("2. Number of products: productRepository.count()");
        System.out.println("  " + productRepository.count() + " products");

        title("3. All products with category, sku and material: findAllWithCategory()");
        for (Product p : productRepository.findAllWithCategory()) {
            System.out.printf(Locale.ROOT, "  %-3d %-9s %-30s %-14s %8.2f  %-10s %s%n",
                    p.getId(), p.getSku(), p.getName(), p.getBrand(), p.getPrice(),
                    p.getCategory().getName(), p.getMaterial() == null ? "-" : p.getMaterial());
        }

        title("4. One product by its new sku property: findBySku(\"PRD-0001\")");
        productRepository.findBySku("PRD-0001").ifPresentOrElse(
                p -> System.out.printf("  Found: %s (%s)%n", p.getName(), p.getSku()),
                () -> System.out.println("  No product found"));

        title("5. Products made of denim: findByMaterialIgnoreCase(\"denim\")");
        printProducts(productRepository.findByMaterialIgnoreCase("denim"));

        title("6. All reviews (new model): reviewRepository.findAllWithDetails()");
        for (Review r : reviewRepository.findAllWithDetails()) {
            System.out.printf(Locale.ROOT, "  %-26s %-6s %d/5  %s%n",
                    r.getProduct().getName(), r.getUser().getFirstName(), r.getRating(), r.getContent());
        }

        title("7. Reviews of product no. 1: findByProductIdOrderByCreatedAtDesc(1)");
        for (Review r : reviewRepository.findByProductIdOrderByCreatedAtDesc(1)) {
            System.out.printf("  %d/5  %s%n", r.getRating(), r.getContent());
        }

        title("8. Reviews rated 5: findByRatingGreaterThanEqual(5)");
        for (Review r : reviewRepository.findByRatingGreaterThanEqual(5)) {
            System.out.printf("  %d/5  %s%n", r.getRating(), r.getContent());
        }

        title("9. Average rating of product no. 9: averageRatingForProduct(9)");
        System.out.printf(Locale.ROOT, "  %.1f / 5%n", reviewRepository.averageRatingForProduct(9));

        System.out.println();
        System.out.println("########## END OF TEST ##########");
    }

    private void printProducts(List<Product> products) {
        for (Product p : products) {
            System.out.printf(Locale.ROOT, "  %-3d %-30s %-14s %8.2f%n",
                    p.getId(), p.getName(), p.getBrand(), p.getPrice());
        }
    }

    private void title(String text) {
        System.out.println();
        System.out.println(">>> " + text);
    }
}