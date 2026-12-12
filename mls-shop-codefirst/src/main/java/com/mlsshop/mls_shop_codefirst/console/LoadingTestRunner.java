package com.mlsshop.mls_shop_codefirst.console;

import com.mlsshop.mls_shop_codefirst.entity.Category;
import com.mlsshop.mls_shop_codefirst.repository.CategoryRepository;
import org.hibernate.LazyInitializationException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Eager / Lazy loading test on Category (its primary key is used as a foreign key in Product).
 * Enabled with app.loading-test=true in application.properties.
 * The SQL lines printed by Hibernate show WHEN the products are loaded.
 */
@Component
@Order(2)
@ConditionalOnProperty(name = "app.loading-test", havingValue = "true")
public class LoadingTestRunner implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final TransactionTemplate transaction;

    public LoadingTestRunner(CategoryRepository categoryRepository,
                             PlatformTransactionManager transactionManager) {
        this.categoryRepository = categoryRepository;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    @Override
    public void run(String... args) {
        System.out.println();
        System.out.println("########## EAGER / LAZY LOADING TEST ##########");

        title("1. Read the products of a category OUTSIDE a transaction");
        Category jeans = categoryRepository.findByName("Jeans").orElseThrow();
        System.out.println("  Category loaded: " + jeans.getName());
        try {
            System.out.println("  Number of products: " + jeans.getProducts().size());
        } catch (LazyInitializationException e) {
            System.out.println("  LazyInitializationException: the products were not loaded");
        }

        title("2. Read the products of a category INSIDE a transaction");
        transaction.executeWithoutResult(status -> {
            Category c = categoryRepository.findByName("Jeans").orElseThrow();
            System.out.println("  Category loaded: " + c.getName() + " (now reading its products...)");
            System.out.println("  Number of products: " + c.getProducts().size());
        });

        title("3. Number of products per category (findAll, one by one)");
        transaction.executeWithoutResult(status -> {
            for (Category c : categoryRepository.findAll()) {
                System.out.printf("  %-10s %d products%n", c.getName(), c.getProducts().size());
            }
        });

        title("4. Same result with one query: findAllWithProducts() (JOIN FETCH)");
        for (Category c : categoryRepository.findAllWithProducts()) {
            System.out.printf("  %-10s %d products%n", c.getName(), c.getProducts().size());
        }

        System.out.println();
        System.out.println("########## END OF LOADING TEST ##########");
    }

    private void title(String text) {
        System.out.println();
        System.out.println(">>> " + text);
    }
}