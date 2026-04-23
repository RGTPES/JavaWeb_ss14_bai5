package org.example.javaweb_ss14_bai5.service;

import org.example.javaweb_ss14_bai5.model.PaymentAudit;
import org.example.javaweb_ss14_bai5.repository.PaymentAuditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditService {

    private final PaymentAuditRepository paymentAuditRepository;

    public AuditService(PaymentAuditRepository paymentAuditRepository) {
        this.paymentAuditRepository = paymentAuditRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String action, String message) {
        PaymentAudit audit = new PaymentAudit(action, message, LocalDateTime.now());
        paymentAuditRepository.save(audit);
    }
}