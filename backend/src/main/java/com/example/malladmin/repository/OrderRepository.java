package com.example.malladmin.repository;

import com.example.malladmin.entity.Order;
import com.example.malladmin.enums.OrderDeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
    long countByDeliveryStatus(OrderDeliveryStatus status);
    long countByOrderTimeBetween(LocalDateTime start, LocalDateTime end);
    List<Order> findByOrderTimeBetweenOrderByOrderTimeAsc(LocalDateTime start, LocalDateTime end);
    List<Order> findByBuyerIdOrderByOrderTimeDescIdDesc(Long buyerId);
}
