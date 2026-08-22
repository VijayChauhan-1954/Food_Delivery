package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.AdminDashboardResponse;
import com.Project.Food_Delivery.dto.RestaurantResponse;
import com.Project.Food_Delivery.entity.Restaurant;
import com.Project.Food_Delivery.entity.Role;
import com.Project.Food_Delivery.entity.OrderStatus;
import com.Project.Food_Delivery.repository.CustomerOrderRepository;
import com.Project.Food_Delivery.repository.RestaurantRepository;
import com.Project.Food_Delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final CustomerOrderRepository orderRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse dashboard() {

        return AdminDashboardResponse.builder()

                .totalUsers(
                        userRepository.count()
                )

                .totalCustomers(
                        userRepository.countByRole(Role.CUSTOMER)
                )

                .totalRestaurantOwners(
                        userRepository.countByRole(Role.RESTAURANT_OWNER)
                )

                .totalAdmins(
                        userRepository.countByRole(Role.ADMIN)
                )

                .totalRestaurants(
                        restaurantRepository.countByActiveTrue()
                )

                .pendingRestaurants(
                        restaurantRepository.countByActiveTrueAndApprovedFalse()
                )

                .approvedRestaurants(
                        restaurantRepository.countByActiveTrueAndApprovedTrue()
                )

                .totalOrders(
                        orderRepository.count()
                )

                .placedOrders(
                        orderRepository.countByStatus(OrderStatus.PLACED)
                )

                .preparingOrders(
                        orderRepository.countByStatus(OrderStatus.PREPARING)
                )

                .deliveredOrders(
                        orderRepository.countByStatus(OrderStatus.DELIVERED)
                )

                .cancelledOrders(
                        orderRepository.countByStatus(OrderStatus.CANCELLED)
                )

                .totalRevenue(
                        defaultZero(
                                orderRepository.sumTotalByStatus(
                                        OrderStatus.DELIVERED
                                )
                        )
                )

                .build();
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> pendingRestaurants() {

        return restaurantRepository
                .findByActiveTrueAndApprovedFalseOrderByCreatedAtAsc()
                .stream()
                .map(this::mapRestaurant)
                .toList();
    }

    @Transactional
    public RestaurantResponse approveRestaurant(
            Long id,
            boolean approved) {

        Restaurant restaurant =
                restaurantRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Restaurant not found"
                                )
                        );

        restaurant.setApproved(approved);

        if (!approved) {
            restaurant.setOpen(false);
        }

        return mapRestaurant(
                restaurantRepository.save(restaurant)
        );
    }

    private RestaurantResponse mapRestaurant(
            Restaurant r) {

        return RestaurantResponse.builder()
                .id(r.getId())
                .ownerId(
                        r.getOwner() == null
                                ? null
                                : r.getOwner().getId()
                )
                .name(r.getName())
                .description(r.getDescription())
                .cuisine(r.getCuisine())
                .imageUrl(r.getImageUrl())
                .averageDeliveryTime(
                        r.getAverageDeliveryTime()
                )
                .deliveryFee(r.getDeliveryFee())
                .open(r.getOpen())
                .active(r.getActive())
                .approved(r.getApproved())
                .build();
    }

    private BigDecimal defaultZero(
            BigDecimal value) {

        return value == null
                ? BigDecimal.ZERO
                : value;
    }
}