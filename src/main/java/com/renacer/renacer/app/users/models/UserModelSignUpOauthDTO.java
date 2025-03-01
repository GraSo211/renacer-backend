package com.renacer.renacer.app.users.models;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserModelSignUpOauthDTO {

    @NotBlank(message = "Username is required.")
    @Size(min = 4, max = 30, message = "Username between 4 and 30 caracters.")
    private String username;

    @Email(message = "Email not valid.")
    @NotBlank(message = "Email is required.")
    @Size(min = 2, max = 320, message = "Email between 2 and 320 caracters.")
    private String email;

    private List<UserProviderModel> providers = new ArrayList<>();

}
