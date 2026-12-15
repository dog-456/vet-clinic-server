package com.vetclinic.server.repository;

import com.vetclinic.server.model.Schedule;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {
    List<Schedule> findByDoctorIdAndScheduleDate(Integer doctorId, LocalDate scheduleDate);
}