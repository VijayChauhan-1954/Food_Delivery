package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.CustomerOrder;
import com.Project.Food_Delivery.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrder(CustomerOrder order);
}
