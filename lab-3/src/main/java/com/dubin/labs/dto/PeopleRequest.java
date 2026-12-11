package com.dubin.labs.dto;

import jakarta.validation.constraints.*;

public record PeopleRequest(

        @NotBlank(message = "Имя пользователя не может быть пустым")
        @Size(max = 256, message = "Имя пользователя не может быть длиннее 256 символов")
        String username,

        @NotNull(message = "Возраст обязателен")
        @Min(value = 0, message = "Возраст не может быть отрицательным")
        @Max(value = 150, message = "Возраст не может быть больше 150")
        Integer age
) {
}