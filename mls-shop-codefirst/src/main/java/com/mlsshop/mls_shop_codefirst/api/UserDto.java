package com.mlsshop.mls_shop_codefirst.api;

/** A user, as shown in the customer menu of the demo (no e-mail, no password). */
public record UserDto(Integer id, String firstName, String lastName, String role) {
}