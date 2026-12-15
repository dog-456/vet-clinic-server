package com.vetclinic.server.dto;

import com.vetclinic.server.model.enums.AnimalType;
import com.vetclinic.server.model.enums.PetGender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PetRequest(
    @NotNull(message = "Необходимо указать владельца")
    Integer ownerId,

    @NotBlank(message = "Кличка питомца обязательна")
    @Size(max = 50, message = "Кличка не должна превышать 50 символов")
    String name,

    @NotNull(message = "Вид животного обязателен")
    AnimalType animalType,

    @Size(max = 100, message = "Порода не должна превышать 100 символов")
    String breed,

    @Size(max = 50, message = "Окрас не должен превышать 50 символов")
    String color,

    LocalDate birthDate,

    @Size(max = 50, message = "Номер чипа не должен превышать 50 символов")
    String chipNumber,

    PetGender gender
) {}