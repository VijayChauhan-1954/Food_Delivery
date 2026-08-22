package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.entity.*;
import com.Project.Food_Delivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public CartResponse getCart(String email) {
        User u = findUser(email);
        Cart c = cartRepository.findByUserAndActiveTrue(u).orElse(null);

        return c == null ? emptyCart() : mapCart(c);
    }

    @Transactional
    public CartResponse addItem(CartItemRequest r, String email) {
        User u = findUser(email);

        MenuItem m = menuItemRepository.findById(r.getMenuItemId())
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found"));

        if (!Boolean.TRUE.equals(m.getActive())) {
            throw new IllegalArgumentException("Menu item is not active");
        }

        if (!Boolean.TRUE.equals(m.getAvailable())) {
            throw new IllegalArgumentException("Menu item is currently unavailable");
        }

        Restaurant rest = m.getRestaurant();

        if (rest == null || !Boolean.TRUE.equals(rest.getActive())) {
            throw new IllegalArgumentException("Restaurant is not active");
        }

        Cart c = cartRepository.findByUserAndActiveTrue(u)
                .orElseGet(() -> createCart(u, rest));

        if (c.getRestaurant() == null) {
            c.setRestaurant(rest);
        } else if (!c.getRestaurant().getId().equals(rest.getId())) {
            throw new IllegalArgumentException(
                    "Your cart contains items from another restaurant. "
                            + "Please clear your cart before adding items from this restaurant."
            );
        }

        CartItem ci = cartItemRepository.findByCartAndMenuItem(c, m).orElse(null);
        BigDecimal p = price(m);

        if (ci == null) {
            ci = CartItem.builder()
                    .cart(c)
                    .menuItem(m)
                    .quantity(r.getQuantity())
                    .unitPrice(p)
                    .totalPrice(p.multiply(BigDecimal.valueOf(r.getQuantity())))
                    .build();
        } else {
            int q = ci.getQuantity() + r.getQuantity();

            ci.setQuantity(q);
            ci.setUnitPrice(p);
            ci.setTotalPrice(p.multiply(BigDecimal.valueOf(q)));
        }

        cartItemRepository.save(ci);
        recalc(c);

        return mapCart(c);
    }

    @Transactional
    public CartResponse updateItem(
            Long menuItemId,
            Integer quantity,
            String email
    ) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        User u = findUser(email);
        Cart c = existing(u);

        MenuItem m = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found"));

        CartItem ci = cartItemRepository.findByCartAndMenuItem(c, m)
                .orElseThrow(() ->
                        new IllegalArgumentException("Menu item is not present in cart")
                );

        BigDecimal p = price(m);

        ci.setQuantity(quantity);
        ci.setUnitPrice(p);
        ci.setTotalPrice(p.multiply(BigDecimal.valueOf(quantity)));

        cartItemRepository.save(ci);
        recalc(c);

        return mapCart(c);
    }

    @Transactional
    public CartResponse removeItem(Long menuItemId, String email) {
        User u = findUser(email);
        Cart c = existing(u);

        MenuItem m = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found"));

        CartItem ci = cartItemRepository.findByCartAndMenuItem(c, m)
                .orElseThrow(() ->
                        new IllegalArgumentException("Menu item is not present in cart")
                );

        cartItemRepository.delete(ci);
        recalc(c);

        return mapCart(c);
    }

    @Transactional
    public void clearCart(String email) {
        User u = findUser(email);

        Cart c = cartRepository.findByUserAndActiveTrue(u).orElse(null);

        if (c == null) {
            return;
        }

        cartItemRepository.deleteByCart(c);

        c.setRestaurant(null);
        c.setSubtotal(BigDecimal.ZERO);
        c.setDeliveryFee(BigDecimal.ZERO);
        c.setDiscount(BigDecimal.ZERO);
        c.setTotalAmount(BigDecimal.ZERO);

        cartRepository.save(c);
    }

    private Cart createCart(User u, Restaurant r) {
        return cartRepository.save(
                Cart.builder()
                        .user(u)
                        .restaurant(r)
                        .active(true)
                        .subtotal(BigDecimal.ZERO)
                        .deliveryFee(
                                r.getDeliveryFee() == null
                                        ? BigDecimal.ZERO
                                        : r.getDeliveryFee()
                        )
                        .discount(BigDecimal.ZERO)
                        .totalAmount(BigDecimal.ZERO)
                        .build()
        );
    }

    private Cart existing(User u) {
        return cartRepository.findByUserAndActiveTrue(u)
                .orElseThrow(() -> new IllegalArgumentException("Cart is empty"));
    }

    private void recalc(Cart c) {
        List<CartItem> items = cartItemRepository.findByCart(c);
        BigDecimal sub = BigDecimal.ZERO;

        for (CartItem i : items) {
            BigDecimal p = price(i.getMenuItem());

            i.setUnitPrice(p);

            BigDecimal t = p.multiply(BigDecimal.valueOf(i.getQuantity()));

            i.setTotalPrice(t);
            sub = sub.add(t);
        }

        if (!items.isEmpty()) {
            cartItemRepository.saveAll(items);
        }

        BigDecimal fee =
                c.getRestaurant() == null || c.getRestaurant().getDeliveryFee() == null
                        ? BigDecimal.ZERO
                        : c.getRestaurant().getDeliveryFee();

        BigDecimal dis =
                c.getDiscount() == null
                        ? BigDecimal.ZERO
                        : c.getDiscount();

        BigDecimal total = sub.add(fee).subtract(dis);

        if (total.signum() < 0) {
            total = BigDecimal.ZERO;
        }

        c.setSubtotal(sub);
        c.setDeliveryFee(fee);
        c.setTotalAmount(total);

        cartRepository.save(c);
    }

    private BigDecimal price(MenuItem m) {
        return m.getDiscountPrice() != null
                && m.getDiscountPrice().compareTo(m.getPrice()) < 0
                ? m.getDiscountPrice()
                : m.getPrice();
    }

    private CartResponse mapCart(Cart c) {
        return CartResponse.builder()
                .id(c.getId())
                .restaurantId(
                        c.getRestaurant() == null
                                ? null
                                : c.getRestaurant().getId()
                )
                .restaurantName(
                        c.getRestaurant() == null
                                ? null
                                : c.getRestaurant().getName()
                )
                .subtotal(c.getSubtotal())
                .deliveryFee(c.getDeliveryFee())
                .discount(c.getDiscount())
                .totalAmount(c.getTotalAmount())
                .items(
                        cartItemRepository.findByCart(c)
                                .stream()
                                .map(this::mapItem)
                                .toList()
                )
                .build();
    }

    private CartItemResponse mapItem(CartItem i) {
        MenuItem m = i.getMenuItem();

        return CartItemResponse.builder()
                .id(i.getId())
                .menuItemId(m.getId())
                .menuItemName(m.getName())
                .imageUrl(m.getImageUrl())
                .unitPrice(i.getUnitPrice())
                .quantity(i.getQuantity())
                .totalPrice(i.getTotalPrice())
                .build();
    }

    private CartResponse emptyCart() {
        return CartResponse.builder()
                .subtotal(BigDecimal.ZERO)
                .deliveryFee(BigDecimal.ZERO)
                .discount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.ZERO)
                .items(List.of())
                .build();
    }

    private User findUser(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("User email is required");
        }

        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}