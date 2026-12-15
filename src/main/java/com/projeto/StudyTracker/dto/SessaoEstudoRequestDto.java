package com.projeto.StudyTracker.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record SessaoEstudoRequestDto(
        @NotNull(message = "O id da matéria é obrigatorio")
        Long materiaId,
        @NotNull
        String anotacao
) {
}
