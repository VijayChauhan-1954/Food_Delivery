package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.FavoriteMenuItem;
import com.Project.Food_Delivery.entity.MenuItem;
import com.Project.Food_Delivery.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteMenuItemRepository
        extends JpaRepository<FavoriteMenuItem, Long> {

    Optional<FavoriteMenuItem> findByUserAndMenuItem(
            User user,
            MenuItem menuItem
    );

    List<FavoriteMenuItem> findByUser(User user);
}