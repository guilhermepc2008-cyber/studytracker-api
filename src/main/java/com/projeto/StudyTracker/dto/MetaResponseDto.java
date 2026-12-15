package com.projeto.StudyTracker.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MetaResponseDto(
        @NotNull(message = "É necessário um id")
        @Positive(message = "O id deve não pode ser um número negativo")
        Long id,
        @NotNull(message = "é necessário um id de matéria")
        @Positive(message = "O id nào pode ser negativo")
        Long materiaId,
        @NotNull(message = "É necessário um titulo")
        @Size(min = 1, max = 50, message = "O título da matéria deve ter entre 1 e 50 caracteres")
        String materiaTitulo,
        @NotNull(message = "É necessário informar os minutos por semana da meta")
        @Positive(message = "O valor não pode ser negativo")
        Long minutosPorSemana) {
}