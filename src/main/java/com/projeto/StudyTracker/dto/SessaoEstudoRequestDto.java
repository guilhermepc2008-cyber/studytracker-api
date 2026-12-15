package com.projeto.StudyTracker.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SessaoEstudoRequestDto(
        @NotNull(message = "O id da matéria é obrigatório")
        @Positive(message = "O id da matéria deve ser maior que zero")
        Long materiaId,
        String anotacao
) {
}
