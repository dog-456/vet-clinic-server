package com.vetclinic.server.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AnimalType {
    CAT("Кот"),
    DOG("Собака"),
    BIRD("Птица"),
    RODENT("Грызун"),
    REPTILE("Рептилия"),
    OTHER("Другое");

    private final String displayName;
}