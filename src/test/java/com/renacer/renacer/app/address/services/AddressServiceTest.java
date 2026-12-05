package com.renacer.renacer.app.address.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.renacer.renacer.app.address.models.UserAddressModel;
import com.renacer.renacer.app.address.repository.AddressRepository;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock
    private AddressRepository addressRepository;

    @InjectMocks
    private AddressService addressService;

    @Test
    void actualizarDireccionGuardaElTelefono() {
        UUID userId = UUID.randomUUID();
        UserAddressModel guardada = new UserAddressModel();
        guardada.setTelefono("111");
        when(addressRepository.findByUser_Id(userId)).thenReturn(Optional.of(guardada));
        when(addressRepository.save(any(UserAddressModel.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAddressModel cambios = new UserAddressModel();
        cambios.setTelefono("222");

        assertEquals("222", addressService.updateAddress(userId, cambios).getTelefono());
    }
}
