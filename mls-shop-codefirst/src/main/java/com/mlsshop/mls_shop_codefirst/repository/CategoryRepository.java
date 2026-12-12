package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/** Accès aux données de la table category. */
public interface CategoryRepository extends JpaRepository<Category, Integer> {

    Optional<Category> findByName(String name);

    List<Category> findByNameContainingIgnoreCase(String text);

    /** Catégories avec leurs produits chargés dans la même requête (eager, choisi par la requête). */
    @Query("SELECT DISTINCT c FROM Category c LEFT JOIN FETCH c.products ORDER BY c.id")
    List<Category> findAllWithProducts();
}