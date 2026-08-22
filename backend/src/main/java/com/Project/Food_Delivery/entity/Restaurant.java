package com.Project.Food_Delivery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurants",
       indexes = {
           @Index(name = "idx_restaurant_name", columnList = "name"),
           @Index(name = "idx_restaurant_cuisine", columnList = "cuisine")
       })

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150) private String name;
    @Column(length = 1000) private String description;
    @Column(length = 150) private String cuisine;
    @Column(length = 500) private String imageUrl;
    @Column(nullable = false) @Builder.Default private Integer averageDeliveryTime = 30;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Column(nullable = false) @Builder.Default private Boolean open = true;
    @Column(nullable = false) @Builder.Default private Boolean active = true;

    @Column(nullable = false, columnDefinition = "boolean default false") @Builder.Default private Boolean approved = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false) private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }
}