package com.renacer.renacer.auth.models;

import jakarta.validation.constraints.NotBlank;

public record AuthModel(@NotBlank(message = "Username is required.") String username,
        @NotBlank(message = "Password is required.") String password) {

}
