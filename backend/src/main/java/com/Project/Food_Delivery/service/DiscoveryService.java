package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.CategoryResponse;
import com.Project.Food_Delivery.dto.DiscoveryRestaurantResponse;
import com.Project.Food_Delivery.dto.MenuItemResponse;
import com.Project.Food_Delivery.dto.PageResponse;
import com.Project.Food_Delivery.dto.RestaurantResponse;
import com.Project.Food_Delivery.entity.FoodCategory;
import com.Project.Food_Delivery.entity.MenuItem;
import com.Project.Food_Delivery.entity.Restaurant;
import com.Project.Food_Delivery.repository.FoodCategoryRepository;
import com.Project.Food_Delivery.repository.MenuItemRepository;
import com.Project.Food_Delivery.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DiscoveryService {

    private final RestaurantRepository restaurantRepository;
    private final FoodCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    @Transactional(readOnly = true)
    public PageResponse<DiscoveryRestaurantResponse> restaurants(
            String keyword,
            String cuisine,
            Integer maxDeliveryTime,
            int page,
            int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        List<Restaurant> restaurants = restaurantRepository.findAll();

        List<Restaurant> filtered = restaurants.stream()
                .filter(this::isActive)
                .filter(r -> matchesKeyword(r, keyword))
                .filter(r -> matchesCuisine(r, cuisine))
                .filter(r -> matchesDeliveryTime(r, maxDeliveryTime))

                .toList();

        int totalElements = filtered.size();

        int fromIndex = safePage * safeSize;

        if (fromIndex >= totalElements) {
            return PageResponse.<DiscoveryRestaurantResponse>builder()
                    .content(List.of())
                    .page(safePage)
                    .size(safeSize)
                    .totalElements(totalElements)
                    .totalPages(calculateTotalPages(totalElements, safeSize))
                    .first(safePage == 0)
                    .last(true)
                    .build();
        }

        int toIndex = Math.min(
                fromIndex + safeSize,
                totalElements
        );

        List<DiscoveryRestaurantResponse> content =
                filtered.subList(fromIndex, toIndex)
                        .stream()
                        .map(this::map)
                        .toList();

        int totalPages = calculateTotalPages(
                totalElements,
                safeSize
        );

        return PageResponse.<DiscoveryRestaurantResponse>builder()
                .content(content)
                .page(safePage)
                .size(safeSize)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .first(safePage == 0)
                .last(safePage >= totalPages - 1)
                .build();
    }

    @Transactional(readOnly = true)
    public DiscoveryRestaurantResponse restaurant(Long id) {

        Restaurant restaurant = activeRestaurant(id);

        return map(restaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> popularRestaurants() {

        return restaurantRepository.findAll()
                .stream()
                .filter(this::isActive)

                .limit(10)
                .map(this::mapRestaurantResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories(Long restaurantId) {

        Restaurant restaurant = activeRestaurant(restaurantId);

        return categoryRepository
                .findByRestaurantAndActiveTrueOrderByDisplayOrderAsc(
                        restaurant
                )
                .stream()
                .map(this::mapCategory)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> menu(Long restaurantId) {

        Restaurant restaurant = activeRestaurant(restaurantId);

        return menuItemRepository
                .findByRestaurantAndAvailableTrueAndActiveTrueOrderByPopularDescNameAsc(
                        restaurant
                )
                .stream()
                .map(this::mapMenuItem)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> searchMenu(
            Long restaurantId,
            String keyword) {

        activeRestaurant(restaurantId);

        if (keyword == null || keyword.isBlank()) {
            return menu(restaurantId);
        }

        return menuItemRepository
                .searchByRestaurant(
                        restaurantId,
                        keyword.trim()
                )
                .stream()
                .filter(m -> Boolean.TRUE.equals(m.getAvailable()))
                .filter(m -> Boolean.TRUE.equals(m.getActive()))
                .map(this::mapMenuItem)
                .toList();
    }

    private boolean matchesKeyword(
            Restaurant restaurant,
            String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String search =
                keyword.trim().toLowerCase(Locale.ROOT);

        return contains(
                restaurant.getName(),
                search
        )
                || contains(
                restaurant.getDescription(),
                search
        )
                || contains(
                restaurant.getCuisine(),
                search
        );
    }

    private boolean matchesCuisine(
            Restaurant restaurant,
            String cuisine) {

        if (cuisine == null || cuisine.isBlank()) {
            return true;
        }

        return contains(
                restaurant.getCuisine(),
                cuisine.trim().toLowerCase(Locale.ROOT)
        );
    }
    private boolean matchesDeliveryTime(
            Restaurant restaurant,
            Integer maxDeliveryTime) {

        if (maxDeliveryTime == null) {
            return true;
        }

        if (restaurant.getAverageDeliveryTime() == null) {
            return false;
        }

        return restaurant.getAverageDeliveryTime()
                <= maxDeliveryTime;
    }

    private boolean contains(
            String value,
            String search) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                .contains(search);
    }

    private Restaurant activeRestaurant(Long id) {

        Restaurant restaurant =
                restaurantRepository.findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Restaurant not found"
                                )
                        );

        if (!Boolean.TRUE.equals(
                restaurant.getActive())) {

            throw new IllegalArgumentException(
                    "Restaurant is not active"
            );
        }

        return restaurant;
    }

    private boolean isActive(Restaurant restaurant) {

        return Boolean.TRUE.equals(
                restaurant.getActive()
        );
    }

    private DiscoveryRestaurantResponse map(
            Restaurant restaurant) {

        return DiscoveryRestaurantResponse.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .description(restaurant.getDescription())
                .cuisine(restaurant.getCuisine())
                .imageUrl(restaurant.getImageUrl())
                .averageDeliveryTime(
                        restaurant.getAverageDeliveryTime()
                )
                .deliveryFee(
                        restaurant.getDeliveryFee()
                )
                .open(restaurant.getOpen())
                .build();
    }

    private RestaurantResponse mapRestaurantResponse(
            Restaurant restaurant) {

        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .ownerId(
                        restaurant.getOwner() == null
                                ? null
                                : restaurant.getOwner().getId()
                )
                .name(restaurant.getName())
                .description(restaurant.getDescription())
                .cuisine(restaurant.getCuisine())
                .imageUrl(restaurant.getImageUrl())
                .averageDeliveryTime(
                        restaurant.getAverageDeliveryTime()
                )
                .deliveryFee(
                        restaurant.getDeliveryFee()
                )
                .open(restaurant.getOpen())
                .active(restaurant.getActive())
                .build();
    }

    private CategoryResponse mapCategory(
            FoodCategory category) {

        return CategoryResponse.builder()
                .id(category.getId())
                .restaurantId(
                        category.getRestaurant().getId()
                )
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .displayOrder(category.getDisplayOrder())
                .active(category.getActive())
                .build();
    }

    private MenuItemResponse mapMenuItem(
            MenuItem menuItem) {

        return MenuItemResponse.builder()
                .id(menuItem.getId())
                .restaurantId(
                        menuItem.getRestaurant().getId()
                )
                .categoryId(
                        menuItem.getCategory() == null
                                ? null
                                : menuItem.getCategory().getId()
                )
                .categoryName(
                        menuItem.getCategory() == null
                                ? null
                                : menuItem.getCategory().getName()
                )
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .price(menuItem.getPrice())
                .discountPrice(
                        menuItem.getDiscountPrice()
                )
                .foodType(menuItem.getFoodType())
                .imageUrl(menuItem.getImageUrl())
                .preparationTimeMinutes(
                        menuItem.getPreparationTimeMinutes()
                )
                .available(menuItem.getAvailable())
                .active(menuItem.getActive())
                .popular(menuItem.getPopular())
                .totalOrders(menuItem.getTotalOrders())
                .build();
    }

    private int calculateTotalPages(
            int totalElements,
            int size) {

        if (totalElements == 0) {
            return 0;
        }

        return (int) Math.ceil(
                (double) totalElements / size
        );
    }
}