package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Accès aux données de la table review (nouveau modèle). */
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    /** Avis d'un produit, du plus récent au plus ancien. */
    List<Review> findByProductIdOrderByCreatedAtDesc(Integer productId);

    /** Avis dont la note est supérieure ou égale à une valeur. */
    List<Review> findByRatingGreaterThanEqual(Integer rating);

    /** Note moyenne d'un produit (null si le produit n'a aucun avis). */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId")
    Double averageRatingForProduct(@Param("productId") Integer productId);

    /** Tous les avis, avec le produit et l'utilisateur chargés dans la même requête. */
    @Query("SELECT r FROM Review r JOIN FETCH r.product JOIN FETCH r.user ORDER BY r.id")
    List<Review> findAllWithDetails();

    /** The reviews of a product, newest first, with their author loaded. */
    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.product.id = :productId ORDER BY r.createdAt DESC")
    List<Review> findDetailedByProductId(@Param("productId") Integer productId);
}