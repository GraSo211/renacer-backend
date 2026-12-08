package com.renacer.renacer.app.users.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.renacer.renacer.app.users.models.Role;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserModel admin;
    private UserModel cliente;

    @BeforeEach
    void datos() {
        admin = new UserModel();
        admin.setId(UUID.randomUUID());
        admin.setRole(Role.ADMIN);
        cliente = new UserModel();
        cliente.setId(UUID.randomUUID());
        cliente.setRole(Role.USER);
        when(userRepository.findById(admin.getId())).thenReturn(Optional.of(admin));
        when(userRepository.findById(cliente.getId())).thenReturn(Optional.of(cliente));
        when(userRepository.save(any(UserModel.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.countActiveAdmins()).thenReturn(2L);
    }

    @Test
    void cuentaSinValorGuardadoSeLeeComoActiva() {
        cliente.setActive(null);
        assertTrue(cliente.isActive());
    }

    @Test
    void desactivaUnCliente() {
        UserModel result = userService.updateUserActive(cliente.getId(), false, admin.getId());
        assertFalse(result.isActive());
    }

    @Test
    void unAdminNoPuedeDesactivarseASiMismo() {
        assertThrows(BadRequestException.class, () -> userService.updateUserActive(admin.getId(), false, admin.getId()));
        verify(userRepository, never()).save(any());
    }

    @Test
    void noSePuedeDesactivarAlUltimoAdministrador() {
        when(userRepository.countActiveAdmins()).thenReturn(1L);
        assertThrows(BadRequestException.class, () -> userService.updateUserActive(admin.getId(), false, cliente.getId()));
    }

    @Test
    void reactivarNoTieneRestricciones() {
        cliente.setActive(false);
        assertTrue(userService.updateUserActive(cliente.getId(), true, admin.getId()).isActive());
    }
}
