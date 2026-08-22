package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.Restaurant;
import com.Project.Food_Delivery.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RestaurantRepository
        extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByActiveTrueAndApprovedTrueOrderByNameAsc();

    @Query("""
        select r
        from Restaurant r
        where r.owner = :owner
          and r.active = true
        order by r.createdAt desc
        """)
    List<Restaurant> findByOwnerOrderByCreatedAtDesc(
            @Param("owner") User owner
    );

    Optional<Restaurant> findByIdAndOwner(
            Long id,
            User owner
    );

    List<Restaurant> findByActiveTrueAndApprovedFalseOrderByCreatedAtAsc();

    long countByActiveTrue();

    long countByActiveTrueAndApprovedTrue();

    long countByActiveTrueAndApprovedFalse();

    @Query("""
        select r
        from Restaurant r
        where r.active = true
          and r.approved = true
          and (
              lower(r.name)
                  like lower(concat('%', :keyword, '%'))
              or lower(coalesce(r.cuisine, ''))
                  like lower(concat('%', :keyword, '%'))
          )
        order by r.name asc
        """)
    List<Restaurant> search(
            @Param("keyword") String keyword
    );

    @Query("""
        select r
        from Restaurant r
        where r.active = true
          and r.approved = true
          and (
              :category is null
              or lower(coalesce(r.cuisine, ''))
                  like lower(concat('%', :category, '%'))
          )
          and (
              :maxDeliveryTime is null
              or r.averageDeliveryTime <= :maxDeliveryTime
          )
        order by r.name asc
        """)
    List<Restaurant> filter(
            @Param("category") String category,
            @Param("maxDeliveryTime") Integer maxDeliveryTime
    );

    Page<Restaurant> findByActiveTrueAndApprovedTrue(
            Pageable pageable
    );
}