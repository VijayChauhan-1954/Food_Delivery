package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.CategoryResponse;
import com.Project.Food_Delivery.dto.MenuItemResponse;
import com.Project.Food_Delivery.dto.RestaurantResponse;
import com.Project.Food_Delivery.service.RestaurantService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Validated
public class RestaurantController {

    private final RestaurantService service;

    @GetMapping
    public List<RestaurantResponse> all() {
        return service.all();
    }

    @GetMapping("/search")
    public List<RestaurantResponse> search(
            @RequestParam("keyword") String keyword) {

        return service.search(keyword);
    }

    @GetMapping("/filter")
    public List<RestaurantResponse> filter(
            @RequestParam(required = false)
            String category,

            @RequestParam(required = false)
            @Min(5)
            Integer maxDeliveryTime) {

        return service.filter(
                category,
                maxDeliveryTime
        );
    }

    @GetMapping("/{restaurantId}/categories")
    public List<CategoryResponse> categories(
            @PathVariable("restaurantId") Long restaurantId) {

        return service.categories(restaurantId);
    }

    @GetMapping("/{restaurantId}/menu")
    public List<MenuItemResponse> menu(
            @PathVariable("restaurantId") Long restaurantId) {

        return service.menu(restaurantId);
    }

    @GetMapping("/{restaurantId}/menu/search")
    public List<MenuItemResponse> searchMenu(
            @PathVariable("restaurantId") Long restaurantId,
            @RequestParam("keyword") String keyword) {

        return service.searchMenu(
                restaurantId,
                keyword
        );
    }

    @GetMapping("/{id}")
    public RestaurantResponse get(
            @PathVariable("id") Long id) {

        return service.get(id);
    }
}