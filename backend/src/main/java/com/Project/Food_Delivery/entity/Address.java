package com.Project.Food_Delivery.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {

 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @ManyToOne(fetch = FetchType.LAZY)
 @JoinColumn(name = "user_id", nullable = false)
 private User user;

 @Column(nullable = false, length = 100)
 private String fullName;

 @Column(nullable = false, length = 20)
 private String phone;

 @Column(nullable = false, length = 255)
 private String addressLine;

 @Column(length = 255)
 private String landmark;

 @Column(nullable = false, length = 100)
 private String city;

 @Column(nullable = false, length = 100)
 private String state;

 @Column(nullable = false, length = 20)
 private String postalCode;

 @Column(length = 30)
 private String addressType;

 @Builder.Default
 @Column(nullable = false)
 private Boolean defaultAddress = false;

 @Builder.Default
 @Column(nullable = false)
 private Boolean active = true;
}