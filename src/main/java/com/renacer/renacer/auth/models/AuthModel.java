package com.renacer.renacer.auth.models;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthModel {

    @NotBlank(message="Username is required.")
    private String username;
    @NotBlank(message="Password is required.")
    private String password;
}
