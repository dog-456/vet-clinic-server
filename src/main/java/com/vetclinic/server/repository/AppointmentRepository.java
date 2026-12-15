package com.vetclinic.server.repository;

import com.vetclinic.server.model.Appointment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    List<Appointment> findByPetId(Integer petId);
    List<Appointment> findByDoctorId(Integer doctorId);
}