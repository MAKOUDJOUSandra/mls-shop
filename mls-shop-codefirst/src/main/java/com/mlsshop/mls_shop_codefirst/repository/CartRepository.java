package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Integer> {

    /** The cart of a user, with its lines, their variant, product and category loaded. */
    @Query("""
            SELECT DISTINCT c FROM Cart c
            LEFT JOIN FETCH c.items i
            LEFT JOIN FETCH i.variant v
            LEFT JOIN FETCH v.product p
            LEFT JOIN FETCH p.category
            WHERE c.user.id = :userId
            """)
    Optional<Cart> findDetailedByUserId(@Param("userId") Integer userId);
}