package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.DiscountUsage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscountUsageRepository extends JpaRepository<DiscountUsage, Integer> {

    /** How many times a discount has been used (for its usage limit). */
    long countByDiscountId(Integer discountId);

    /** Whether a customer has already used a discount (for "one per customer"). */
    boolean existsByDiscountIdAndUserId(Integer discountId, Integer userId);
}