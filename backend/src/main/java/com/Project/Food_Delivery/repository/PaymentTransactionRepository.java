package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.CustomerOrder;
import com.Project.Food_Delivery.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Optional<PaymentTransaction> findByOrder(CustomerOrder order);
    Optional<PaymentTransaction> findByTransactionReference(String transactionReference);
}
