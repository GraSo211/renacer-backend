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

    @NotBlank(message = "name is required")
    private String nombre;

    @NotBlank(message = "lastname is required")
    private String apellido;

    @NotBlank(message = "direccion is required")
    private String direccion;

    @NotBlank(message = "codigo postal is required")
    @Column(name = "codigopostal")
    private String codigoPostal;

    @NotBlank(message = "ciudad is required")
    private String ciudad;

    @NotBlank(message = "provincia is required")
    private String provincia;

    @NotBlank(message = "pais is required")
    private String pais;

    @NotBlank(message = "telefono is required")
    private String telefono;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private UserModel user;

}
