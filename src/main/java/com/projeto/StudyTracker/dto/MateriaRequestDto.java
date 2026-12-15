package com.projeto.StudyTracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MateriaRequestDto(
        @NotBlank(message = "O título da matéria é obrigatório")
        @Size(max = 50, message = "O título deve ter no máximo 50 caracteres")
        String titulo,
        @NotNull(message = "É necessário uma descrição da materia")
        String descricao) {
}
