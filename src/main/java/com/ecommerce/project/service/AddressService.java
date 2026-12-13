package com.ecommerce.project.service;

import com.ecommerce.project.model.User;
import com.ecommerce.project.payLoad.AddressDTO;

import java.util.List;

public interface AddressService {
    AddressDTO createAddress(AddressDTO addressDTO, User user);

    List<AddressDTO> getAddresses();

    AddressDTO getAddressbyId(Long addressId);

    List<AddressDTO> getUserAddresses(User user);

    AddressDTO updateAddress(Long addressId, AddressDTO addressDto);

    String deleteAddress(Long addressId);
}
