package com.restaurant.orderservice.repository;

import com.restaurant.orderservice.model.Order;
import com.restaurant.orderservice.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
            select o from Order o
            where (:status is null or o.status = :status)
              and (:customerId is null or o.customerId = :customerId)
            """)
    Page<Order> search(@Param("status") OrderStatus status,
                       @Param("customerId") Long customerId,
                       Pageable pageable);
}