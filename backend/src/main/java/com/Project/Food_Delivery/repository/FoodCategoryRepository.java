package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface FoodCategoryRepository extends JpaRepository<FoodCategory, Long> {
    List<FoodCategory> findByRestaurantAndActiveTrueOrderByDisplayOrderAsc(Restaurant restaurant);
    Optional<FoodCategory> findByIdAndRestaurant(Long id, Restaurant restaurant);
    boolean existsByRestaurantAndNameIgnoreCase(Restaurant restaurant, String name);
}