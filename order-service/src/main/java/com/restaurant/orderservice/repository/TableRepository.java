package com.restaurant.orderservice.repository;

import com.restaurant.orderservice.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TableRepository extends JpaRepository<RestaurantTable, Long> {
    boolean existsByNumber(int number);
}