package com.vetclinic.server.repository;

import com.vetclinic.server.model.MedicationOnAppointment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicationOnAppointmentRepository extends JpaRepository<MedicationOnAppointment, Integer> {
    List<MedicationOnAppointment> findByAppointmentId(Integer appointmentId);
}