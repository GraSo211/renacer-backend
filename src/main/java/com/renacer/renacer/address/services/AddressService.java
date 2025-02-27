package com.renacer.renacer.address.services;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.renacer.renacer.address.models.UserAddressModel;
import com.renacer.renacer.address.repository.AddressRepository;
import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.users.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AddressService {
    private final AddressRepository addressRepository;

    public Iterable<UserAddressModel> findAllAddress() {
        return addressRepository.findAll();
    }

    public UserAddressModel findAddressById(UUID id) {
        return addressRepository.findById(id).orElseThrow(() -> new NotFoundException("Address", id.toString()));
    }

    public UserAddressModel saveAddress(UserAddressModel address) {
        return addressRepository.save(address);

    }

    public UserAddressModel updateAddress(UUID id, UserAddressModel address) {
        UserAddressModel addressFinded = findAddressById(id);
        addressFinded.setNombre(address.getNombre());
        addressFinded.setApellido(address.getApellido());
        addressFinded.setDireccion(address.getDireccion());
        addressFinded.setCodigoPostal(address.getCodigoPostal());
        addressFinded.setCiudad(address.getCiudad());
        addressFinded.setProvincia(address.getProvincia());
        addressFinded.setPais(address.getPais());
        return addressRepository.save(addressFinded);
    }

    public void deleteAddress(UUID id) {
        addressRepository.deleteById(id);

    }

}
