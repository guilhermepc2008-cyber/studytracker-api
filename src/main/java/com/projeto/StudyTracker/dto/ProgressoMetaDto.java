package com.projeto.StudyTracker.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProgressoMetaDto(
    @NotNull(message = "É necessáriuo o titulo de uma matéria")
    String materiaTitulo,
    @NotNull(message = "É necessário uma meta em minutos")
    @Positive(message = "O valor não pode ser negativo")
    Long metaMinutos,
    @NotNull(message = "É necessário mostrar quantos minutos ja foram estudados")
    @PositiveOrZero(message = "O valor não pode ser negativo")
    Long estudadoMinutos,
    @NotNull(message = "É necessário mostrar quantos minutos falta para bater a meta")
    @PositiveOrZero(message = "O valor não pode ser negativo")
    Long faltamMinutos,
    @NotNull(message = "é necessário mostrar quantos porcentos de concluido nós temos")
    @PositiveOrZero(message = "O valor não pode ser negativo")
    Double percentual,
    @NotNull(message = "É necessário mostrar um valor booleano para saber se concluiu ou não")
    Boolean atingida
) {
}
