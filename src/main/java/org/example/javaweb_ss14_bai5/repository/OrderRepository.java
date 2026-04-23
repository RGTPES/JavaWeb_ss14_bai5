package org.example.javaweb_ss14_bai5.repository;

import org.example.javaweb_ss14_bai5.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}