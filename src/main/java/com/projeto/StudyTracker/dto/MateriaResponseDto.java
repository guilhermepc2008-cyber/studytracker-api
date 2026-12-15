package com.projeto.StudyTracker.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MateriaResponseDto(
        @NotNull(message = "É necessário um id")
        @Positive(message = "O id deve não pode ser um número negativo")
        Long id,
        @Size(min = 1, max = 50, message = "O título da matéria deve ter entre 1 e 50 caracteres")
        @NotNull(message = "É necessário um titulo")
        String titulo,
        @NotNull(message = "É necessário uma descrição da materia")
        String descricao) {
}
