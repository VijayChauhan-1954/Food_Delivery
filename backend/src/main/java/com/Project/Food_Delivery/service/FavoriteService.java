package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.FavoriteMenuItemResponse;
import com.Project.Food_Delivery.dto.FavoriteRestaurantResponse;
import com.Project.Food_Delivery.entity.FavoriteMenuItem;
import com.Project.Food_Delivery.entity.FavoriteRestaurant;
import com.Project.Food_Delivery.entity.MenuItem;
import com.Project.Food_Delivery.entity.Restaurant;
import com.Project.Food_Delivery.entity.User;
import com.Project.Food_Delivery.repository.FavoriteMenuItemRepository;
import com.Project.Food_Delivery.repository.FavoriteRestaurantRepository;
import com.Project.Food_Delivery.repository.MenuItemRepository;
import com.Project.Food_Delivery.repository.RestaurantRepository;
import com.Project.Food_Delivery.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService {

 private final FavoriteRestaurantRepository fr;
 private final FavoriteMenuItemRepository fm;
 private final RestaurantRepository rr;
 private final MenuItemRepository mr;
 private final UserRepository ur;

 @Transactional
 public void addRestaurant(Long id, String email) {
  User u = find(email);

  Restaurant r = rr.findById(id)
          .orElseThrow(() ->
                  new IllegalArgumentException("Restaurant not found"));

  if (fr.findByUserAndRestaurant(u, r).isEmpty()) {
   fr.save(
           FavoriteRestaurant.builder()
                   .user(u)
                   .restaurant(r)
                   .build()
   );
  }
 }

 @Transactional
 public void removeRestaurant(Long id, String email) {
  User u = find(email);

  Restaurant r = rr.findById(id)
          .orElseThrow(() ->
                  new IllegalArgumentException("Restaurant not found"));

  fr.findByUserAndRestaurant(u, r)
          .ifPresent(fr::delete);
 }

 @Transactional(readOnly = true)
 public List<FavoriteRestaurantResponse> getFavoriteRestaurants(
         String email) {

  return fr.findByUser(find(email))
          .stream()
          .map(f -> {
           Restaurant r = f.getRestaurant();

           return FavoriteRestaurantResponse.builder()
                   .restaurantId(r.getId())
                   .restaurantName(r.getName())
                   .imageUrl(r.getImageUrl())
                   .cuisine(r.getCuisine())
                   .averageDeliveryTime(r.getAverageDeliveryTime())
                   .deliveryFee(r.getDeliveryFee())
                   .build();
          })
          .toList();
 }

 @Transactional
 public void addMenuItem(Long id, String email) {
  User u = find(email);

  MenuItem m = mr.findById(id)
          .orElseThrow(() ->
                  new IllegalArgumentException("Menu item not found"));

  if (fm.findByUserAndMenuItem(u, m).isEmpty()) {
   fm.save(
           FavoriteMenuItem.builder()
                   .user(u)
                   .menuItem(m)
                   .build()
   );
  }
 }

 @Transactional
 public void removeMenuItem(Long id, String email) {
  User u = find(email);

  MenuItem m = mr.findById(id)
          .orElseThrow(() ->
                  new IllegalArgumentException("Menu item not found"));

  fm.findByUserAndMenuItem(u, m)
          .ifPresent(fm::delete);
 }

 @Transactional(readOnly = true)
 public List<FavoriteMenuItemResponse> getFavoriteMenuItems(
         String email) {

  return fm.findByUser(find(email))
          .stream()
          .map(f -> {
           MenuItem m = f.getMenuItem();
           Restaurant r = m.getRestaurant();

           return FavoriteMenuItemResponse.builder()
                   .menuItemId(m.getId())
                   .restaurantId(r.getId())
                   .restaurantName(r.getName())
                   .name(m.getName())
                   .description(m.getDescription())
                   .price(m.getPrice())
                   .discountPrice(m.getDiscountPrice())
                   .foodType(m.getFoodType())
                   .imageUrl(m.getImageUrl())
                   .available(m.getAvailable())
                   .popular(m.getPopular())
                   .build();
          })
          .toList();
 }

 private User find(String email) {
  if (email == null || email.isBlank()) {
   throw new IllegalArgumentException("User email is required");
  }

  return ur.findByEmail(email.toLowerCase())
          .orElseThrow(() ->
                  new IllegalArgumentException("User not found"));
 }
}