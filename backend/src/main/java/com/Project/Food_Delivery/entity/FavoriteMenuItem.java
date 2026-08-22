package com.Project.Food_Delivery.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "favorite_menu_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_user_menu_favorite",
                columnNames = {
                        "user_id",
                        "menu_item_id"
                }
        )
)

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteMenuItem {

 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @ManyToOne(fetch = FetchType.LAZY)
 @JoinColumn(name = "user_id", nullable = false)
 private User user;

 @ManyToOne(fetch = FetchType.LAZY)
 @JoinColumn(name = "menu_item_id", nullable = false)
 private MenuItem menuItem;
}