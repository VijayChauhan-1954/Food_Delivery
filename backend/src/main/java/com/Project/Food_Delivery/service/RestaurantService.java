package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.CategoryRequest;
import com.Project.Food_Delivery.dto.CategoryResponse;
import com.Project.Food_Delivery.dto.MenuItemRequest;
import com.Project.Food_Delivery.dto.MenuItemResponse;
import com.Project.Food_Delivery.dto.RestaurantRequest;
import com.Project.Food_Delivery.dto.RestaurantResponse;
import com.Project.Food_Delivery.entity.FoodCategory;
import com.Project.Food_Delivery.entity.MenuItem;
import com.Project.Food_Delivery.entity.Restaurant;
import com.Project.Food_Delivery.entity.User;
import com.Project.Food_Delivery.exception.ResourceAlreadyExistsException;
import com.Project.Food_Delivery.repository.FoodCategoryRepository;
import com.Project.Food_Delivery.repository.MenuItemRepository;
import com.Project.Food_Delivery.repository.RestaurantRepository;
import com.Project.Food_Delivery.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final FoodCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    @Transactional
    public RestaurantResponse createRestaurant(
            RestaurantRequest x,
            String email) {

        User owner = user(email);

        Restaurant restaurant = Restaurant.builder()
                .owner(owner)
                .name(x.getName().trim())
                .description(x.getDescription())
                .cuisine(x.getCuisine())
                .imageUrl(x.getImageUrl())
                .averageDeliveryTime(x.getAverageDeliveryTime())
                .deliveryFee(x.getDeliveryFee())
                .approved(false)
                .build();

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        return mapRestaurant(savedRestaurant);
    }

    @Transactional
    public RestaurantResponse updateRestaurant(
            Long id,
            RestaurantRequest x,
            String email) {

        Restaurant restaurant = owned(id, email);

        restaurant.setName(x.getName().trim());
        restaurant.setDescription(x.getDescription());
        restaurant.setCuisine(x.getCuisine());
        restaurant.setImageUrl(x.getImageUrl());
        restaurant.setAverageDeliveryTime(
                x.getAverageDeliveryTime()
        );
        restaurant.setDeliveryFee(x.getDeliveryFee());

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        return mapRestaurant(savedRestaurant);
    }

    @Transactional
    public void deleteRestaurant(
            Long id,
            String email) {

        Restaurant restaurant = owned(id, email);

        restaurant.setActive(false);
        restaurant.setOpen(false);

        restaurantRepository.save(restaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> myRestaurants(String email) {

        User owner = user(email);

        return restaurantRepository
                .findByOwnerOrderByCreatedAtDesc(owner)
                .stream()
                .map(this::mapRestaurant)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> all() {

        return restaurantRepository.findAll()
                .stream()
                .filter(this::isActiveAndApproved)
                .map(this::mapRestaurant)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponse get(Long id) {

        Restaurant restaurant = active(id);

        return mapRestaurant(restaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> search(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return all();
        }

        String searchText =
                keyword.trim().toLowerCase(Locale.ROOT);

        return restaurantRepository.findAll()
                .stream()
                .filter(this::isActiveAndApproved)
                .filter(restaurant ->
                        contains(
                                restaurant.getName(),
                                searchText
                        )
                                || contains(
                                restaurant.getDescription(),
                                searchText
                        )
                                || contains(
                                restaurant.getCuisine(),
                                searchText
                        )
                )
                .map(this::mapRestaurant)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> filter(
            String category,
            Integer time) {

        String searchCategory =
                category == null || category.isBlank()
                        ? null
                        : category.trim()
                        .toLowerCase(Locale.ROOT);

        return restaurantRepository.findAll()
                .stream()
                .filter(this::isActiveAndApproved)
                .filter(restaurant ->
                        matchesCuisine(
                                restaurant,
                                searchCategory
                        )
                )
                .filter(restaurant ->
                        matchesDeliveryTime(
                                restaurant,
                                time
                        )
                )
                .map(this::mapRestaurant)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> myCategories(
            Long restaurantId,
            String email) {

        Restaurant restaurant = owned(
                restaurantId,
                email
        );

        return categoryRepository
                .findByRestaurantAndActiveTrueOrderByDisplayOrderAsc(
                        restaurant
                )
                .stream()
                .map(this::mapCategory)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(
            Long restaurantId,
            CategoryRequest x,
            String email) {

        Restaurant restaurant = owned(
                restaurantId,
                email
        );

        String name = x.getName().trim();

        if (categoryRepository
                .existsByRestaurantAndNameIgnoreCase(
                        restaurant,
                        name
                )) {

            throw new ResourceAlreadyExistsException(
                    "Category already exists in this restaurant"
            );
        }

        FoodCategory category = FoodCategory.builder()
                .restaurant(restaurant)
                .name(name)
                .description(x.getDescription())
                .imageUrl(x.getImageUrl())
                .displayOrder(x.getDisplayOrder())
                .build();

        FoodCategory savedCategory =
                categoryRepository.save(category);

        return mapCategory(savedCategory);
    }

    @Transactional
    public CategoryResponse updateCategory(
            Long id,
            CategoryRequest x,
            String email) {

        FoodCategory category = findCategory(id);

        ensureOwner(
                category.getRestaurant(),
                email
        );

        category.setName(x.getName().trim());
        category.setDescription(x.getDescription());
        category.setImageUrl(x.getImageUrl());
        category.setDisplayOrder(x.getDisplayOrder());

        FoodCategory savedCategory =
                categoryRepository.save(category);

        return mapCategory(savedCategory);
    }

    @Transactional
    public void deleteCategory(
            Long id,
            String email) {

        FoodCategory category = findCategory(id);

        ensureOwner(
                category.getRestaurant(),
                email
        );

        category.setActive(false);

        categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> myMenu(
            Long restaurantId,
            String email) {

        Restaurant restaurant = owned(
                restaurantId,
                email
        );

        return menuItemRepository
                .findByRestaurantAndAvailableTrueAndActiveTrueOrderByPopularDescNameAsc(
                        restaurant
                )
                .stream()
                .map(this::mapMenu)
                .toList();
    }

    @Transactional
    public MenuItemResponse createMenuItem(
            Long restaurantId,
            MenuItemRequest x,
            String email) {

        Restaurant restaurant = owned(
                restaurantId,
                email
        );

        FoodCategory category =
                categoryForRestaurant(
                        x.getCategoryId(),
                        restaurant
                );

        validatePrice(x);

        MenuItem menuItem = MenuItem.builder()
                .restaurant(restaurant)
                .category(category)
                .name(x.getName().trim())
                .description(x.getDescription())
                .price(x.getPrice())
                .discountPrice(x.getDiscountPrice())
                .foodType(x.getFoodType())
                .imageUrl(x.getImageUrl())
                .preparationTimeMinutes(
                        x.getPreparationTimeMinutes()
                )
                .available(x.getAvailable())
                .popular(x.getPopular())
                .build();

        MenuItem savedMenuItem =
                menuItemRepository.save(menuItem);

        return mapMenu(savedMenuItem);
    }

    @Transactional
    public MenuItemResponse updateMenuItem(
            Long id,
            MenuItemRequest x,
            String email) {

        MenuItem menuItem = findMenuItem(id);

        ensureOwner(
                menuItem.getRestaurant(),
                email
        );

        validatePrice(x);

        FoodCategory category =
                categoryForRestaurant(
                        x.getCategoryId(),
                        menuItem.getRestaurant()
                );

        menuItem.setCategory(category);
        menuItem.setName(x.getName().trim());
        menuItem.setDescription(x.getDescription());
        menuItem.setPrice(x.getPrice());
        menuItem.setDiscountPrice(
                x.getDiscountPrice()
        );
        menuItem.setFoodType(x.getFoodType());
        menuItem.setImageUrl(x.getImageUrl());
        menuItem.setPreparationTimeMinutes(
                x.getPreparationTimeMinutes()
        );
        menuItem.setAvailable(x.getAvailable());
        menuItem.setPopular(x.getPopular());

        MenuItem savedMenuItem =
                menuItemRepository.save(menuItem);

        return mapMenu(savedMenuItem);
    }

    @Transactional
    public void deleteMenuItem(
            Long id,
            String email) {

        MenuItem menuItem = findMenuItem(id);

        ensureOwner(
                menuItem.getRestaurant(),
                email
        );

        menuItem.setActive(false);
        menuItem.setAvailable(false);

        menuItemRepository.save(menuItem);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories(Long id) {

        Restaurant restaurant = active(id);

        return categoryRepository
                .findByRestaurantAndActiveTrueOrderByDisplayOrderAsc(
                        restaurant
                )
                .stream()
                .map(this::mapCategory)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> menu(Long id) {

        Restaurant restaurant = active(id);

        return menuItemRepository
                .findByRestaurantAndAvailableTrueAndActiveTrueOrderByPopularDescNameAsc(
                        restaurant
                )
                .stream()
                .map(this::mapMenu)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> searchMenu(
            Long id,
            String keyword) {

        active(id);

        if (keyword == null || keyword.isBlank()) {
            return menu(id);
        }

        return menuItemRepository
                .searchByRestaurant(
                        id,
                        keyword.trim()
                )
                .stream()
                .filter(menuItem ->
                        Boolean.TRUE.equals(
                                menuItem.getAvailable()
                        )
                )
                .filter(menuItem ->
                        Boolean.TRUE.equals(
                                menuItem.getActive()
                        )
                )
                .map(this::mapMenu)
                .toList();
    }

    private RestaurantResponse mapRestaurant(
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
                .approved(restaurant.getApproved())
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
                .description(
                        category.getDescription()
                )
                .imageUrl(
                        category.getImageUrl()
                )
                .displayOrder(
                        category.getDisplayOrder()
                )
                .active(
                        category.getActive()
                )
                .build();
    }

    private MenuItemResponse mapMenu(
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
                .description(
                        menuItem.getDescription()
                )
                .price(menuItem.getPrice())
                .discountPrice(
                        menuItem.getDiscountPrice()
                )
                .foodType(
                        menuItem.getFoodType()
                )
                .imageUrl(
                        menuItem.getImageUrl()
                )
                .preparationTimeMinutes(
                        menuItem.getPreparationTimeMinutes()
                )
                .available(
                        menuItem.getAvailable()
                )
                .active(
                        menuItem.getActive()
                )
                .popular(
                        menuItem.getPopular()
                )
                .totalOrders(
                        menuItem.getTotalOrders()
                )
                .build();
    }

    private Restaurant active(Long id) {

        Restaurant restaurant =
                restaurantRepository
                        .findById(id)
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

        if (!Boolean.TRUE.equals(
                restaurant.getApproved())) {

            throw new IllegalArgumentException(
                    "Restaurant is not approved"
            );
        }

        return restaurant;
    }

    private boolean isActiveAndApproved(
            Restaurant restaurant) {

        return Boolean.TRUE.equals(
                restaurant.getActive()
        )
                && Boolean.TRUE.equals(
                restaurant.getApproved()
        );
    }

    private Restaurant owned(
            Long id,
            String email) {

        User owner = user(email);

        return restaurantRepository
                .findByIdAndOwner(id, owner)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Restaurant not found or you are not the owner"
                        )
                );
    }

    private User user(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "User email is required"
            );
        }

        return userRepository
                .findByEmail(
                        email.toLowerCase(Locale.ROOT)
                )
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "User not found"
                        )
                );
    }

    private void ensureOwner(
            Restaurant restaurant,
            String email) {

        if (restaurant == null
                || restaurant.getOwner() == null
                || restaurant.getOwner().getEmail() == null
                || email == null
                || !restaurant.getOwner()
                .getEmail()
                .equalsIgnoreCase(email)) {

            throw new IllegalArgumentException(
                    "You are not the owner of this restaurant"
            );
        }
    }

    private FoodCategory findCategory(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Category id is required"
            );
        }

        return categoryRepository
                .findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Category not found"
                        )
                );
    }

    private FoodCategory categoryForRestaurant(
            Long id,
            Restaurant restaurant) {

        if (id == null) {
            return null;
        }

        return categoryRepository
                .findByIdAndRestaurant(
                        id,
                        restaurant
                )
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Category does not belong to this restaurant"
                        )
                );
    }

    private MenuItem findMenuItem(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Menu item id is required"
            );
        }

        return menuItemRepository
                .findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Menu item not found"
                        )
                );
    }

    private void validatePrice(MenuItemRequest x) {

        if (x == null) {
            throw new IllegalArgumentException(
                    "Menu item data is required"
            );
        }

        if (x.getPrice() == null) {
            throw new IllegalArgumentException(
                    "Menu item price is required"
            );
        }

        if (x.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Menu item price cannot be negative"
            );
        }

        if (x.getDiscountPrice() != null) {

            if (x.getDiscountPrice()
                    .compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "Discount price cannot be negative"
                );
            }

            if (x.getDiscountPrice()
                    .compareTo(x.getPrice()) >= 0) {

                throw new IllegalArgumentException(
                        "Discount price must be less than regular price"
                );
            }
        }
    }

    private boolean contains(
            String value,
            String search) {

        return value != null
                && value.toLowerCase(
                Locale.ROOT
        ).contains(search);
    }

    private boolean matchesCuisine(
            Restaurant restaurant,
            String category) {

        if (category == null
                || category.isBlank()) {

            return true;
        }

        return contains(
                restaurant.getCuisine(),
                category
        );
    }

    private boolean matchesDeliveryTime(
            Restaurant restaurant,
            Integer time) {

        if (time == null) {
            return true;
        }

        if (restaurant.getAverageDeliveryTime() == null) {
            return false;
        }

        return restaurant
                .getAverageDeliveryTime()
                <= time;
    }
}