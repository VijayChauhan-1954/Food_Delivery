package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.Address;
import com.Project.Food_Delivery.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserAndActiveTrueOrderByDefaultAddressDescIdDesc(
            User user
    );

    Optional<Address> findByIdAndUser(
            Long id,
            User user
    );

    Optional<Address> findByUserAndDefaultAddressTrueAndActiveTrue(
            User user
    );
}