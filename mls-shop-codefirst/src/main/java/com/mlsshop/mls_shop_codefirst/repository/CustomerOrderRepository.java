package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Integer> {

    /** The orders of a user (newest first), with their lines, variants and products loaded. */
    @Query("""
            SELECT DISTINCT o FROM CustomerOrder o
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.variant v
            LEFT JOIN FETCH v.product
            LEFT JOIN FETCH o.discount
            WHERE o.user.id = :userId
            ORDER BY o.orderDate DESC
            """)
    List<CustomerOrder> findDetailedByUserId(@Param("userId") Integer userId);
}