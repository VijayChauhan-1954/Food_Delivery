package com.Project.Food_Delivery.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter 
@Setter 
@NoArgsConstructor
@AllArgsConstructor 
@Builder
public class AdminDashboardResponse {
    private long totalUsers;
    private long totalCustomers;
    private long totalRestaurantOwners;
    private long totalAdmins;
    private long totalRestaurants;
    private long pendingRestaurants;
    private long approvedRestaurants;
    private long totalOrders;
    private long placedOrders;
    private long preparingOrders;
    private long deliveredOrders;
    private long cancelledOrders;
    private BigDecimal totalRevenue;
}