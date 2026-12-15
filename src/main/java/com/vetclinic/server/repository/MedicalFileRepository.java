package com.vetclinic.server.repository;

import com.vetclinic.server.model.MedicalFile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalFileRepository extends JpaRepository<MedicalFile, Integer> {
    List<MedicalFile> findByConclusionId(Integer conclusionId);
}