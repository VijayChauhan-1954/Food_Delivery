package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.ReviewRequest;
import com.Project.Food_Delivery.dto.ReviewResponse;
import com.Project.Food_Delivery.entity.CustomerOrder;
import com.Project.Food_Delivery.entity.OrderStatus;
import com.Project.Food_Delivery.entity.Review;
import com.Project.Food_Delivery.entity.User;
import com.Project.Food_Delivery.repository.CustomerOrderRepository;
import com.Project.Food_Delivery.repository.RestaurantRepository;
import com.Project.Food_Delivery.repository.ReviewRepository;
import com.Project.Food_Delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final UserRepository userRepository;
    private final CustomerOrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public ReviewResponse create(
            Long orderId,
            ReviewRequest request,
            String email) {

        User user = findUser(email);

        CustomerOrder order = orderRepository
                .findByIdAndUser(orderId, user)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new IllegalArgumentException(
                    "Only delivered orders can be reviewed");
        }

        if (reviewRepository.existsByOrderAndUser(order, user)) {
            throw new IllegalArgumentException(
                    "You have already reviewed this order");
        }

        Review review = Review.builder()
                .restaurant(order.getRestaurant())
                .user(user)
                .order(order)
                .comment(request.getComment())
                .build();

        review = reviewRepository.save(review);

        return map(review);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> restaurantReviews(
            Long restaurantId,
            int page,
            int size) {

        var restaurant = restaurantRepository
                .findById(restaurantId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Restaurant not found"));

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50)
        );

        return reviewRepository
                .findByRestaurantOrderByCreatedAtDesc(
                        restaurant,
                        pageable)
                .map(this::map);
    }

    private User findUser(String email) {

        return userRepository
                .findByEmail(email.toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found"));
    }

    private ReviewResponse map(Review review) {

        return ReviewResponse.builder()
                .id(review.getId())
                .restaurantId(review.getRestaurant().getId())
                .restaurantName(review.getRestaurant().getName())
                .userId(review.getUser().getId())
                .userName(review.getUser().getName())
                .orderId(review.getOrder().getId())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}