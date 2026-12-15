package com.projeto.StudyTracker.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record SessaoEstudoResponseDto(
        @NotNull(message = "O id da sessão de estudo é obrigatório")
        Long id,
        @NotNull(message = "O id da matéria é obrigatório")
        @Positive(message = "O id da matéria deve ser positivo")
        Long materiaId,
        @NotNull(message = "O título da matéria é obrigatório")
        @Size(min = 1, max = 50, message = "O título da matéria deve ter entre 1 e 50 caracteres")
        String materiaTitulo,
        @NotNull(message = "A data e hora de início da sessão são obrigatórias")
        LocalDateTime inicio,
        LocalDateTime fim,
        Integer quantidadeDeMinutos,
        String anotacao
) {
}
