package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByOrderAndUser(CustomerOrder order, User user);
    Page<Review> findByRestaurantOrderByCreatedAtDesc(Restaurant restaurant, Pageable pageable);
    Optional<Review> findByOrderAndUser(CustomerOrder order, User user);
}
