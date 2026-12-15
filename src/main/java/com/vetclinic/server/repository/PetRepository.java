package com.vetclinic.server.repository;

import com.vetclinic.server.model.Pet;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Integer> {

    List<Pet> findByOwnerId(Integer ownerId);

    Optional<Pet> findByChipNumber(String chipNumber);

    boolean existsByChipNumber(String chipNumber);

    boolean existsByChipNumberAndIdNot(String chipNumber, Integer id);

    List<Pet> findByNameContainingIgnoreCase(String name);
}