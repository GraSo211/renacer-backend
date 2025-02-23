package com.renacer.renacer.users.models;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserModelSafeData {

    @Email(message = "Email not valid.")
    @NotBlank(message = "Email is required.")
    @Column(nullable = false)
    private String email;

    @NotBlank(message = "Username is required.")
    @Column(unique = true, nullable = false)
    @Size(min = 4, max = 30, message = "Username between 4 and 30 caracters.")
    private String username;

    @Enumerated(EnumType.STRING)
    private Role role;

}
