package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.FavoriteRestaurant;
import com.Project.Food_Delivery.entity.Restaurant;
import com.Project.Food_Delivery.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRestaurantRepository
        extends JpaRepository<FavoriteRestaurant, Long> {

    Optional<FavoriteRestaurant> findByUserAndRestaurant(
            User user,
            Restaurant restaurant
    );

    List<FavoriteRestaurant> findByUser(User user);
}