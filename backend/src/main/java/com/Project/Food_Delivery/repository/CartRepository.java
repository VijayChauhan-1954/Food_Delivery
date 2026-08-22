package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.Cart;
import com.Project.Food_Delivery.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;


public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserAndActiveTrue(User user);
}