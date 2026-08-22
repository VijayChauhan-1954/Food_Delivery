package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.AddressRequest;
import com.Project.Food_Delivery.dto.AddressResponse;
import com.Project.Food_Delivery.entity.Address;
import com.Project.Food_Delivery.entity.User;
import com.Project.Food_Delivery.repository.AddressRepository;
import com.Project.Food_Delivery.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

 private final AddressRepository addressRepository;
 private final UserRepository userRepository;

 @Transactional
 public AddressResponse create(AddressRequest r, String email) {
  User u = find(email);

  if (Boolean.TRUE.equals(r.getDefaultAddress())) {
   clearDefault(u);
  }

  Address a = Address.builder()
          .user(u)
          .fullName(r.getFullName().trim())
          .phone(r.getPhone().trim())
          .addressLine(r.getAddressLine().trim())
          .landmark(r.getLandmark())
          .city(r.getCity().trim())
          .state(r.getState().trim())
          .postalCode(r.getPostalCode().trim())
          .addressType(r.getAddressType())
          .defaultAddress(Boolean.TRUE.equals(r.getDefaultAddress()))
          .active(true)
          .build();

  return map(addressRepository.save(a));
 }

 @Transactional(readOnly = true)
 public List<AddressResponse> getAll(String email) {
  return addressRepository
          .findByUserAndActiveTrueOrderByDefaultAddressDescIdDesc(find(email))
          .stream()
          .map(this::map)
          .toList();
 }

 @Transactional(readOnly = true)
 public AddressResponse get(Long id, String email) {
  Address a = addressRepository
          .findByIdAndUser(id, find(email))
          .orElseThrow(() ->
                  new IllegalArgumentException("Address not found"));

  return map(a);
 }

 @Transactional
 public AddressResponse update(
         Long id,
         AddressRequest r,
         String email) {

  User u = find(email);

  Address a = addressRepository
          .findByIdAndUser(id, u)
          .orElseThrow(() ->
                  new IllegalArgumentException("Address not found"));

  if (Boolean.TRUE.equals(r.getDefaultAddress())) {
   clearDefault(u);
  }

  a.setFullName(r.getFullName().trim());
  a.setPhone(r.getPhone().trim());
  a.setAddressLine(r.getAddressLine().trim());
  a.setLandmark(r.getLandmark());
  a.setCity(r.getCity().trim());
  a.setState(r.getState().trim());
  a.setPostalCode(r.getPostalCode().trim());
  a.setAddressType(r.getAddressType());
  a.setDefaultAddress(Boolean.TRUE.equals(r.getDefaultAddress()));

  return map(addressRepository.save(a));
 }

 @Transactional
 public void delete(Long id, String email) {
  Address a = addressRepository
          .findByIdAndUser(id, find(email))
          .orElseThrow(() ->
                  new IllegalArgumentException("Address not found"));

  a.setActive(false);
  a.setDefaultAddress(false);

  addressRepository.save(a);
 }

 @Transactional
 public AddressResponse setDefault(Long id, String email) {
  User u = find(email);

  Address a = addressRepository
          .findByIdAndUser(id, u)
          .orElseThrow(() ->
                  new IllegalArgumentException("Address not found"));

  clearDefault(u);

  a.setDefaultAddress(true);

  return map(addressRepository.save(a));
 }

 private void clearDefault(User u) {
  addressRepository
          .findByUserAndDefaultAddressTrueAndActiveTrue(u)
          .ifPresent(a -> {
           a.setDefaultAddress(false);
           addressRepository.save(a);
          });
 }

 private User find(String email) {
  if (email == null || email.isBlank()) {
   throw new IllegalArgumentException("User email is required");
  }

  return userRepository
          .findByEmail(email.toLowerCase())
          .orElseThrow(() ->
                  new IllegalArgumentException("User not found"));
 }

 private AddressResponse map(Address a) {
  return AddressResponse.builder()
          .id(a.getId())
          .fullName(a.getFullName())
          .phone(a.getPhone())
          .addressLine(a.getAddressLine())
          .landmark(a.getLandmark())
          .city(a.getCity())
          .state(a.getState())
          .postalCode(a.getPostalCode())
          .addressType(a.getAddressType())
          .defaultAddress(a.getDefaultAddress())
          .active(a.getActive())
          .build();
 }
}