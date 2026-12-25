package com.restaurant.menuinventoryservice.repository;

import com.restaurant.menuinventoryservice.model.Food;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FoodRepository extends JpaRepository<Food, Long> {

    @Query("""
            select f from Food f
            where (:name is null or lower(f.name) like lower(concat('%', :name, '%')))
              and (:categoryId is null or f.category.id = :categoryId)
              and (:available is null or f.available = :available)
            """)
    Page<Food> search(@Param("name") String name,
                      @Param("categoryId") Long categoryId,
                      @Param("available") Boolean available,
                      Pageable pageable);

    boolean existsByCategoryId(Long categoryId);
}