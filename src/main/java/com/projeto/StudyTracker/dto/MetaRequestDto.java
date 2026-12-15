package com.projeto.StudyTracker.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MetaRequestDto(
        @NotNull(message = "É necessário um id")
        @Positive(message = "O id deve não pode ser um número negativo")
        Long materiaId,
        @NotNull(message = "É necessário informar os minutos por semana da meta")
        @Positive(message = "O valor não pode ser negativo")
        Long minutosPorSemana) {
}