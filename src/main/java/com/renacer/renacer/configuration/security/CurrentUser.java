package com.renacer.renacer.configuration.security;

import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * El usuario de la petición, sacado del JWT. El "subject" del token es el email
 * (login) o el username (token emitido al registrarse), así que se busca por
 * ambos.
 */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository userRepository;

    public UserModel get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            throw new AccessDeniedException("Debe estar autenticado.");
        }
        String subject = authentication.getName();
        UserModel user = userRepository.findByEmail(subject)
                .or(() -> userRepository.findByUsername(subject))
                .orElseThrow(() -> new AccessDeniedException("Usuario no encontrado."));
        if (!user.isActive()) {
            throw new AccessDeniedException("La cuenta está desactivada.");
        }
        return user;
    }

    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> "ADMIN".equals(a.getAuthority()));
    }

    /**
     * Deja pasar si el email o username pedido es el del usuario de la petición, o
     * si es administrador. Se comprueba antes de buscar, para no revelar qué
     * cuentas existen.
     */
    public void checkSelfOrAdmin(String emailOrUsername) {
        if (isAdmin()) {
            return;
        }
        UserModel me = get();
        if (!emailOrUsername.equalsIgnoreCase(me.getEmail()) && !emailOrUsername.equals(me.getUsername())) {
            throw new AccessDeniedException("No tiene permiso sobre este usuario.");
        }
    }

    /** Deja pasar si el recurso es del usuario de la petición o si es administrador. */
    public void checkOwnerOrAdmin(UUID ownerId) {
        if (isAdmin()) {
            return;
        }
        if (ownerId == null || !ownerId.equals(get().getId())) {
            throw new AccessDeniedException("No tiene permiso sobre este recurso.");
        }
    }
}
