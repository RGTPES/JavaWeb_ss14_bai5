package org.example.javaweb_ss14_bai5.repository;

import org.example.javaweb_ss14_bai5.model.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
}