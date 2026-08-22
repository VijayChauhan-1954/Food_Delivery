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

    /*
     * Customer/public restaurant listing.
     * Sirf active + approved restaurants show honge.
     */
    List<Restaurant> findByActiveTrueAndApprovedTrueOrderByNameAsc();

    /*
     * Restaurant owner dashboard.
     *
     * Removed restaurant ka active = false hota hai,
     * isliye removed restaurant owner ko dobara show nahi hoga.
     */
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

    /*
     * Owner sirf apne restaurant ko access kar sakta hai.
     */
    Optional<Restaurant> findByIdAndOwner(
            Long id,
            User owner
    );

    /*
     * Admin pending restaurants.
     *
     * Removed/inactive restaurants ko pending list me nahi dikhana.
     */
    List<Restaurant> findByActiveTrueAndApprovedFalseOrderByCreatedAtAsc();

    /*
     * Total ACTIVE restaurants.
     *
     * IMPORTANT:
     * restaurantRepository.count() use nahi karna,
     * kyunki usme soft-deleted restaurants bhi count ho jayenge.
     */
    long countByActiveTrue();

    /*
     * Total ACTIVE + APPROVED restaurants.
     */
    long countByActiveTrueAndApprovedTrue();

    /*
     * Total ACTIVE + NOT APPROVED restaurants.
     */
    long countByActiveTrueAndApprovedFalse();

    /*
     * Restaurant search.
     */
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

    /*
     * Restaurant filtering.
     */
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

    /*
     * Pagination:
     * Sirf active + approved restaurants.
     */
    Page<Restaurant> findByActiveTrueAndApprovedTrue(
            Pageable pageable
    );
}
