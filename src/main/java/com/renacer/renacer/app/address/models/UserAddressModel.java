package com.renacer.renacer.app.address.models;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.renacer.renacer.app.users.models.UserModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
@Table(name = "address")
public class UserAddressModel {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    UUID id;

    @NotBlank(message = "")
    private String nombre;

    @NotBlank(message = "")
    private String apellido;

    @NotBlank(message = "")
    private String direccion;

    @NotBlank(message = "")
    @Column(name = "codigopostal")
    private String codigoPostal;

    @NotBlank(message = "")
    private String ciudad;

    @NotBlank(message = "")
    private String provincia;

    @NotBlank(message = "")
    private String pais;

    @NotBlank(message = "")
    private String telefono;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private UserModel user;

}
