package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurantAndAvailableTrueAndActiveTrueOrderByPopularDescNameAsc(Restaurant restaurant);
    Optional<MenuItem> findByIdAndRestaurant(Long id, Restaurant restaurant);

    @Query("""
        select m from MenuItem m
        where m.restaurant.id = :restaurantId and m.active = true
          and (lower(m.name) like lower(concat('%', :keyword, '%'))
          or lower(coalesce(m.description, '')) like lower(concat('%', :keyword, '%')))
        order by m.popular desc, m.name asc
        """)
    List<MenuItem> searchByRestaurant(@Param("restaurantId") Long restaurantId,
                                      @Param("keyword") String keyword);
}