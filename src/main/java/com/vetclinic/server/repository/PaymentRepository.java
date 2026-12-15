package com.vetclinic.server.repository;

import com.vetclinic.server.model.Payment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    Optional<Payment> findByAppointmentId(Integer appointmentId);
}