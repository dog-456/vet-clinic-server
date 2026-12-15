package com.vetclinic.server.dto;

import com.vetclinic.server.model.enums.AnimalType;
import com.vetclinic.server.model.enums.PetGender;
import com.vetclinic.server.model.enums.PetStatus;
import java.time.LocalDate;

public record PetResponse(
    Integer id,
    Integer ownerId,
    String ownerFullName,
    String ownerPhone,
    String name,
    AnimalType animalType,
    String breed,
    String color,
    LocalDate birthDate,
    String chipNumber,
    PetGender gender,
    PetStatus status,
    boolean medicalHistoryReady
) {}