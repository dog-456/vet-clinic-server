package com.vetclinic.server.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRequest(
    @NotBlank(message = "Имя обязательно")
    @Size(max = 50, message = "Имя не должно превышать 50 символов")
    String firstName,

    @NotBlank(message = "Фамилия обязательна")
    @Size(max = 50, message = "Фамилия не должна превышать 50 символов")
    String lastName,

    @Size(max = 50, message = "Отчество не должно превышать 50 символов")
    String middleName,

    @NotBlank(message = "Телефон обязателен")
    @Size(max = 25, message = "Телефон не должен превышать 25 символов")
    @Pattern(
        regexp = "^[+0-9()\\s-]{7,25}$",
        message = "Некорректный формат номера телефона"
    )
    String phone,

    @Size(max = 255, message = "Адрес не должен превышать 255 символов")
    String address
) {}