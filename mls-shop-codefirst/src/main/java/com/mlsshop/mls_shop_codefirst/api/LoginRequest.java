package com.mlsshop.mls_shop_codefirst.api;

import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/auth/login (demo: the e-mail only). */
public record LoginRequest(@NotBlank(message = "The e-mail is required") String email) {
}