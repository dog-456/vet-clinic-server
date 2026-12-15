package com.vetclinic.server.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PetGender {
    MALE("Самец"),
    FEMALE("Самка");

    private final String displayName;
}