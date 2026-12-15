package com.vetclinic.server.dto;

import com.vetclinic.server.model.enums.PetStatus;
import jakarta.validation.constraints.NotNull;

public record PetStatusRequest(
    @NotNull(message = "Необходимо указать статус питомца")
    PetStatus status
) {}