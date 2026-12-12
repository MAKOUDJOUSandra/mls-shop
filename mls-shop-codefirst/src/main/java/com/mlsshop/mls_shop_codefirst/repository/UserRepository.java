package com.mlsshop.mls_shop_codefirst.repository;

import com.mlsshop.mls_shop_codefirst.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    /** An account by its e-mail (the case is ignored). */
    Optional<User> findByEmailIgnoreCase(String email);
}