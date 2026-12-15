package com.vetclinic.server.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PetStatus {
    ACTIVE("Активен"),
    DECEASED("Умер");

    private final String displayName;
}