package com.vetclinic.server.repository;

import com.vetclinic.server.model.Specialization;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecializationRepository extends JpaRepository<Specialization, Integer> {
    Optional<Specialization> findByName(String name);
}