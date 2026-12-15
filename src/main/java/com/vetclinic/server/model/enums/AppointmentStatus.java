package com.vetclinic.server.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AppointmentStatus {
    SCHEDULED("Запланирован"),
    WAITING("В живой очереди"),
    IN_PROGRESS("Идёт приём"),
    COMPLETED("Завершён"),
    CANCELLED("Отменён"),
    NO_SHOW("Не явился");

    private final String displayName;
}