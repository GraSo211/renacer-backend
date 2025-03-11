package com.renacer.renacer.app.users.models;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.renacer.renacer.app.address.models.UserAddressModel;
import com.renacer.renacer.app.orders.models.OrderModel;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "users")
@NoArgsConstructor
public class UserModel implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Email(message = "Email not valid.")
    @NotBlank(message = "Email is required.")
    @Column(nullable = false)
    private String email;

    @Size(min = 5, max = 300, message = "Password between 5 and 300 caracters.")
    private String password;

    @NotBlank(message = "Username is required.")
    @Column(unique = true, nullable = false)
    @Size(min = 4, max = 30, message = "Username between 4 and 30 caracters.")
    private String username;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @CreationTimestamp
    private Date created_at;

    @UpdateTimestamp
    private Date updated_at;

    @OneToMany(mappedBy = "user_id", cascade = CascadeType.MERGE, orphanRemoval = false, fetch = FetchType.EAGER)
    private List<UserProviderModel> providers = new ArrayList<>();

    @OneToOne(mappedBy = "user", optional = true, cascade = CascadeType.ALL)
    @JsonManagedReference
    private UserAddressModel userAddressModel;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<OrderModel> orders;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public UserModel(String id) {
        this.id = UUID.fromString(id);
    }
}
