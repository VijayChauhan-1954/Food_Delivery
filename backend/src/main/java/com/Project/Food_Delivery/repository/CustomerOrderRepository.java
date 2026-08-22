package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.*;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    Optional<CustomerOrder> findByIdAndUser(Long id, User user);
    Optional<CustomerOrder> findByOrderNumberAndUser(String orderNumber, User user);
    List<CustomerOrder> findByUserOrderByPlacedAtDesc(User user);
    long countByStatus(OrderStatus status);

    @Query("select coalesce(sum(o.totalAmount), 0) from CustomerOrder o where o.status = :status")
    BigDecimal sumTotalByStatus(@Param("status") OrderStatus status);
}