package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Address;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payLoad.AddressDTO;
import com.ecommerce.project.repositories.AddressRepository;
import com.ecommerce.project.repositories.UserRepository;
import com.ecommerce.project.util.AuthUtil;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.ModelMap;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
public class AddressServiceImpl  implements AddressService{

    @Autowired
    AuthUtil authUtil;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    AddressRepository addressRepository;

    @Autowired
    UserRepository userRepository;

    @Override
    public AddressDTO createAddress(AddressDTO addressDTO, User user) {
        Address address= modelMapper.map(addressDTO,Address.class);

        List<Address> addressList=user.getAddresses();
        addressList.add(address);
        user.setAddresses(addressList);

        address.setUser(user);
        Address savedAddress=addressRepository.save(address);

        return modelMapper.map(savedAddress,AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getAddresses() {
        List<Address> addresses=addressRepository.findAll();

        return addresses.stream().map(address ->
            modelMapper.map(address,AddressDTO.class)).toList();
    }

    @Override
    public AddressDTO getAddressbyId(Long addressId) {
        Address address=addressRepository.findById(addressId)
                .orElseThrow(()-> new ResourceNotFoundException("Address","addressID",addressId));
        return modelMapper.map(address,AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getUserAddresses(User user) {
        List<Address> addresses=user.getAddresses();

        return addresses.stream().map(address ->
                modelMapper.map(address,AddressDTO.class)).toList();
    }

    @Override
    public AddressDTO updateAddress(Long addressId, AddressDTO addressDto) {
        Address addressFromDataBase=addressRepository.findById(addressId)
                .orElseThrow(()-> new ResourceNotFoundException("Address","addressID",addressId));

        addressFromDataBase.setCity(addressDto.getCity());
        addressFromDataBase.setPincode(addressDto.getPincode());
        addressFromDataBase.setCountry(addressDto.getCountry());
        addressFromDataBase.setStreet(addressDto.getStreet());
        addressFromDataBase.setState(addressDto.getState());
        addressFromDataBase.setBuildingName(addressDto.getBuildingName());

        Address updatedAddress=addressRepository.save(addressFromDataBase);
        User user=addressFromDataBase.getUser();
        user.getAddresses().removeIf(address -> address.getAddressId().equals(addressId));
        user.getAddresses().add(updatedAddress);
        userRepository.save(user);

        return modelMapper.map(updatedAddress,AddressDTO.class);
    }

    @Override
    public String deleteAddress(Long addressId) {
        Address addressFromDataBase=addressRepository.findById(addressId)
                .orElseThrow(()-> new ResourceNotFoundException("Address","addressID",addressId));
        User user=addressFromDataBase.getUser();
        user.getAddresses().removeIf(address -> address.getAddressId().equals(addressId));
        userRepository.save(user);

        addressRepository.delete(addressFromDataBase);

        return "Address deleted successfully with addressId: "+ addressId;
    }
}
