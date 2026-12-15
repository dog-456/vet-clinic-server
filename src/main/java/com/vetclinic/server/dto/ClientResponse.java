package com.vetclinic.server.dto;

import java.util.List;

public record ClientResponse(
    Integer id,
    String firstName,
    String lastName,
    String middleName,
    String phone,
    String address,
    boolean active,
    List<PetSummaryResponse> pets
) {
    public record PetSummaryResponse(
        Integer id,
        String name,
        String animalType,
        String breed,
        String status
    ) {}
}