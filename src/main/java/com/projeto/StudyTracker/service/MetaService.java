package com.projeto.StudyTracker.service;

import com.projeto.StudyTracker.dto.MetaRequestDto;
import com.projeto.StudyTracker.dto.MetaResponseDto;
import com.projeto.StudyTracker.dto.ProgressoMetaDto;
import com.projeto.StudyTracker.entity.Meta;
import com.projeto.StudyTracker.entity.Materia;
import com.projeto.StudyTracker.exception.RecursoNaoEncontradoException;
import com.projeto.StudyTracker.exception.MetaJaExistenteException;
import com.projeto.StudyTracker.repository.MateriaRepository;
import com.projeto.StudyTracker.repository.MetaRepository;
import com.projeto.StudyTracker.repository.SessaoEstudoRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

@Service
public class MetaService {

    private static final String RESTRICAO_META_POR_MATERIA = "uk75ynio6pu7a1ajy59rd03e505";

    private final MetaRepository metaRepository;
    private final MateriaRepository materiaRepository;
    private final SessaoEstudoRepository sessaoEstudoRepository;

    public MetaService(MetaRepository metaRepository, MateriaRepository materiaRepository, SessaoEstudoRepository sessaoEstudoRepository) {
        this.metaRepository = metaRepository;
        this.materiaRepository = materiaRepository;
        this.sessaoEstudoRepository = sessaoEstudoRepository;
    }

    public Meta converterParaEntidade(MetaRequestDto dto) {
        Materia materia = materiaRepository.findById(dto.materiaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada com ID: " + dto.materiaId()));

        Meta meta = new Meta();
        meta.setQtdminuto(dto.minutosPorSemana());
        meta.setMateria(materia);
        return meta;
    }

    public MetaResponseDto converterParaDto(Meta meta) {
        return new MetaResponseDto(
                meta.getId(),
                meta.getMateria().getId(),
                meta.getMateria().getTitulo(),
                meta.getQtdminuto()
        );
    }

    public MetaResponseDto salvar(MetaRequestDto dto) {
        if (existePorMateriaId(dto.materiaId())) {
            throw new MetaJaExistenteException("Já existe uma meta para essa materia");
        }
        Meta meta = converterParaEntidade(dto);
        return converterParaDto(salvarComValidacaoDeUnicidade(meta));
    }

    public void deletar(Long id) {
        if (!existePorId(id)) {
            throw new RecursoNaoEncontradoException("Meta não encontrada com ID: " + id);
        }
        metaRepository.deleteById(id);
    }

    public MetaResponseDto atualizar(MetaRequestDto dto, Long id) {
        Optional<Meta> metaExistente = metaRepository.findById(id);
        return metaExistente.map(m -> {
            Materia materia = materiaRepository.findById(dto.materiaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada com ID: " + dto.materiaId()));

            if (!m.getMateria().getId().equals(dto.materiaId())
                    && existePorMateriaId(dto.materiaId())) {
                throw new MetaJaExistenteException("Já existe uma meta para essa matéria");
            }

            m.setQtdminuto(dto.minutosPorSemana());
            m.setMateria(materia);
            return converterParaDto(salvarComValidacaoDeUnicidade(m));
        }).orElseThrow(() -> new RecursoNaoEncontradoException("Meta não encontrada com ID: " + id));
    }

    private Meta salvarComValidacaoDeUnicidade(Meta meta) {
        try {
            return metaRepository.saveAndFlush(meta);
        } catch (DataIntegrityViolationException exception) {
            Throwable causa = exception;
            while (causa != null) {
                if (causa instanceof ConstraintViolationException violacao
                        && RESTRICAO_META_POR_MATERIA.equals(violacao.getConstraintName())) {
                    throw new MetaJaExistenteException("Já existe uma meta para essa matéria", exception);
                }
                causa = causa.getCause();
            }
            throw exception;
        }
    }

    public boolean existePorId(Long id) {
        return metaRepository.existsById(id);
    }

    public boolean existePorMateriaId(Long materiaId) {
        return metaRepository.existsByMateriaId(materiaId);
    }

    public MetaResponseDto buscarPorId(Long id) {
        Optional<Meta> meta = metaRepository.findById(id);
        return meta.map(this::converterParaDto).orElseThrow(() -> new RecursoNaoEncontradoException("Meta não encontrada com id: " + id));
    }

    public List<MetaResponseDto> buscarTodos() {
        return metaRepository.findAll().stream()
                .map(this::converterParaDto)
                .toList();
    }

    public ProgressoMetaDto analisarProgresso(Long id) {
        LocalDate hoje = LocalDate.now();
        LocalDate segunda = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDateTime inicio = segunda.atStartOfDay();
        LocalDateTime fim = segunda.plusWeeks(1).atStartOfDay();



        Meta meta = metaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Meta não encontrada, ID: " + id));

        Long minutostotais = sessaoEstudoRepository.somarMinutos(meta.getMateria().getId(), inicio, fim);

        Long metaMinutos = meta.getQtdminuto();
        Long faltamMinutos = Math.max(0, metaMinutos - minutostotais);
        Double percentual = (minutostotais * 100.0) / metaMinutos;
        Boolean atingida = minutostotais >= metaMinutos;

        return new ProgressoMetaDto(
                meta.getMateria().getTitulo(),
                metaMinutos,
                minutostotais,
                faltamMinutos,
                percentual,
                atingida
        );
    }
}
