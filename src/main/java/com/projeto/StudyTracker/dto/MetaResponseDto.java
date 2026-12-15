package com.projeto.StudyTracker.dto;

public record MetaResponseDto(
        Long id,
        Long materiaId,
        String materiaTitulo,
        Long minutosPorSemana) {
}
