package com.restaurant.menuinventoryservice.repository;

import com.restaurant.menuinventoryservice.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByName(String name);
}