package com.Project.Food_Delivery.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "food_categories",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_category_restaurant_name",
                columnNames = {
                        "restaurant_id",
                        "name"
                }
        )
)

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}