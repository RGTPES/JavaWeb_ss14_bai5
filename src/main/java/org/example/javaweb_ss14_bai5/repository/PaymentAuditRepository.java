package org.example.javaweb_ss14_bai5.repository;

import org.example.javaweb_ss14_bai5.model.PaymentAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentAuditRepository extends JpaRepository<PaymentAudit, Long> {
}