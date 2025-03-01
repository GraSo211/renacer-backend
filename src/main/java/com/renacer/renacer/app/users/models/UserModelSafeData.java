package com.renacer.renacer.app.users.models;


import java.util.UUID;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

@Data
public class UserModelSafeData {
    private UUID id;
    private String email;

    private String username;

    @Enumerated(EnumType.STRING)
    private Role role;

}
