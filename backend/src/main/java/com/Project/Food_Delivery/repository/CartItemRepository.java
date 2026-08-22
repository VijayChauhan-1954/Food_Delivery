package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CartItemRepository extends JpaRepository<CartItem,Long> {
    Optional<CartItem> findByCartAndMenuItem(Cart cart,MenuItem menuItem);
    List<CartItem> findByCart(Cart cart);
    void deleteByCart(Cart cart);
}