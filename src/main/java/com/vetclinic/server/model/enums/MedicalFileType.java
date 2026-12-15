package com.vetclinic.server.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MedicalFileType {
    DOCUMENT("Документ"),
    IMAGE("Изображение"),
    XRAY("Рентген-снимок"),
    LAB_RESULT("Результат анализов");

    private final String displayName;
}