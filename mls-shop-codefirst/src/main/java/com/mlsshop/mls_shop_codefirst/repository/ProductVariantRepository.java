package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Accès aux données de la table product_variant. */
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Integer> {

    /** Toutes les variantes, avec leur produit chargé dans la même requête (JOIN FETCH). */
    @Query("SELECT v FROM ProductVariant v JOIN FETCH v.product ORDER BY v.id")
    List<ProductVariant> findAllWithProduct();

    /** Vrai si ce produit a déjà une variante de cette taille et de cette couleur (casse ignorée). */
    boolean existsByProductIdAndSizeIgnoreCaseAndColorIgnoreCase(Integer productId, String size, String color);

    /** One variant with its product and the category of the product loaded. */
    @Query("SELECT v FROM ProductVariant v JOIN FETCH v.product p JOIN FETCH p.category WHERE v.id = :id")
    Optional<ProductVariant> findDetailedById(@Param("id") Integer id);

    /**
     * Decreases the stock in ONE statement, only if enough stock is left.
     * Returns the number of rows changed: 0 means "not enough stock".
     * Two customers buying the last piece at the same time cannot both succeed.
     */
    @Modifying(flushAutomatically = true)
    @Query("UPDATE ProductVariant v SET v.stock = v.stock - :quantity WHERE v.id = :id AND v.stock >= :quantity")
    int decreaseStock(@Param("id") Integer id, @Param("quantity") int quantity);

    /** The variants of a product, sorted by size then color. */
    List<ProductVariant> findByProductIdOrderBySizeAscColorAsc(Integer productId);
}