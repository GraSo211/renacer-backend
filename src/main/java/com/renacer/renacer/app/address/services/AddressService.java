package com.renacer.renacer.app.address.services;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.renacer.renacer.app.address.models.UserAddressModel;
import com.renacer.renacer.app.address.repository.AddressRepository;
import com.renacer.renacer.error.exceptions.NotFoundException;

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

    public UserAddressModel findAddressByUser(UUID id) {
        return addressRepository.findByUser_Id(id)
                .orElseThrow(() -> new NotFoundException("Address with User id", id.toString()));
    }

    public UserAddressModel saveAddress(UserAddressModel address) {
        return addressRepository.save(address);

    }

    public UserAddressModel updateAddress(UUID id, UserAddressModel address) {
        UserAddressModel addressFinded = findAddressByUser(id);
        addressFinded.setNombre(address.getNombre());
        addressFinded.setApellido(address.getApellido());
        addressFinded.setDireccion(address.getDireccion());
        addressFinded.setCodigoPostal(address.getCodigoPostal());
        addressFinded.setCiudad(address.getCiudad());
        addressFinded.setProvincia(address.getProvincia());
        addressFinded.setPais(address.getPais());
        addressFinded.setTelefono(address.getTelefono());
        return addressRepository.save(addressFinded);
    }

    public void deleteAddressByUser(UUID id) {
        addressRepository.deleteByUser_Id(id);

    }

}
