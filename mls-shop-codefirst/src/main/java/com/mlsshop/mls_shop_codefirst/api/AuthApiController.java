package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.entity.User;
import com.mlsshop.mls_shop_codefirst.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Demo login: finds the account of an e-mail. No password, no token: this is NOT real security. */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final UserService userService;

    public AuthApiController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public UserDto login(@Valid @RequestBody LoginRequest request) {
        User user = userService.findByEmail(request.email());
        return new UserDto(user.getId(), user.getFirstName(), user.getLastName(), String.valueOf(user.getRole()));
    }
}