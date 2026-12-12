package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DiscountRepository extends JpaRepository<Discount, Integer> {

    /** The discounts that can be applied at a given moment: active and inside their dates. */
    @Query("""
            SELECT d FROM Discount d
            LEFT JOIN FETCH d.category
            LEFT JOIN FETCH d.product
            WHERE d.active = true
              AND d.startDate <= :now
              AND (d.endDate IS NULL OR d.endDate > :now)
            ORDER BY d.id
            """)
    List<Discount> findValidAt(@Param("now") LocalDateTime now);

    /** A discount by its promo code (the case is ignored). */
    @Query("""
            SELECT d FROM Discount d
            LEFT JOIN FETCH d.category
            LEFT JOIN FETCH d.product
            WHERE LOWER(d.code) = LOWER(:code)
            """)
    Optional<Discount> findByCodeIgnoreCase(@Param("code") String code);
}