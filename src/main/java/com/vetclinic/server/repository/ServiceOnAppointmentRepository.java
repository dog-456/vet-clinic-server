package com.vetclinic.server.repository;

import com.vetclinic.server.model.ServiceOnAppointment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOnAppointmentRepository extends JpaRepository<ServiceOnAppointment, Integer> {
    List<ServiceOnAppointment> findByAppointmentId(Integer appointmentId);
}