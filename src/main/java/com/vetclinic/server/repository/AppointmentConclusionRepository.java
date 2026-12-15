package com.vetclinic.server.repository;

import com.vetclinic.server.model.AppointmentConclusion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentConclusionRepository extends JpaRepository<AppointmentConclusion, Integer> {
    Optional<AppointmentConclusion> findByAppointmentId(Integer appointmentId);
}