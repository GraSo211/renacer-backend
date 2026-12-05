package com.renacer.renacer.app.address.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.renacer.renacer.app.address.models.UserAddressModel;
import com.renacer.renacer.app.address.services.AddressService;
import com.renacer.renacer.configuration.security.CurrentUser;

import lombok.AllArgsConstructor;

@Controller
@RequestMapping("/api/address")
@AllArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final CurrentUser currentUser;

    @GetMapping("/")
    public ResponseEntity<Iterable<UserAddressModel>> getAddress() {
        Iterable<UserAddressModel> addressList = addressService.findAllAddress();
        return new ResponseEntity<>(addressList, HttpStatus.OK);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<UserAddressModel> getAddressById(@PathVariable UUID id) {
        UserAddressModel address = addressService.findAddressById(id);
        currentUser.checkOwnerOrAdmin(address.getUser().getId());
        return new ResponseEntity<>(address, HttpStatus.OK);
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<UserAddressModel> getAddressByUserId(@PathVariable UUID id) {
        currentUser.checkOwnerOrAdmin(id);
        UserAddressModel address = addressService.findAddressByUser(id);
        return new ResponseEntity<>(address, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<UserAddressModel> postAddress(@RequestBody UserAddressModel userAddressModel) {
        // La dirección siempre se guarda para quien hace la petición, no para el usuario del cuerpo.
        userAddressModel.setUser(currentUser.get());
        UserAddressModel address = addressService.saveAddress(userAddressModel);
        return new ResponseEntity<>(address, HttpStatus.CREATED);

    }

    @PutMapping("/{id}")
    public ResponseEntity<UserAddressModel> putAddress(@PathVariable UUID id,
            @RequestBody UserAddressModel userAddressModel) {
        currentUser.checkOwnerOrAdmin(id);
        UserAddressModel address = addressService.updateAddress(id, userAddressModel);
        return new ResponseEntity<>(address, HttpStatus.OK);

    }

    @DeleteMapping("/user/{id}")

    public ResponseEntity<UserAddressModel> deleteAddressByUser(@PathVariable UUID id) {
        currentUser.checkOwnerOrAdmin(id);
        addressService.deleteAddressByUser(id);
        return ResponseEntity.ok().build();
    }

}
