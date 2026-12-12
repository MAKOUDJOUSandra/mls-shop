package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Accès aux données de la table product. */
public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findByCategoryName(String categoryName);

    List<Product> findByBrandIgnoreCase(String brand);

    List<Product> findByPriceBetweenOrderByPriceAsc(BigDecimal min, BigDecimal max);

    List<Product> findByIsActiveTrue();

    @Query("SELECT p FROM Product p JOIN FETCH p.category ORDER BY p.id")
    List<Product> findAllWithCategory();

    /** Un produit par sa référence (nouvelle propriété sku). */
    Optional<Product> findBySku(String sku);

    /** Produits d'une matière (nouvelle propriété material). */
    List<Product> findByMaterialIgnoreCase(String material);

    /** Un produit par son identifiant, avec sa catégorie chargée dans la même requête. */
    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.id = :id")
    Optional<Product> findByIdWithCategory(@Param("id") Integer id);

    /** Visible products only (not hidden by a logical delete), with their category loaded. */
    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.isActive = true ORDER BY p.id")
    List<Product> findAllActiveWithCategory();
}