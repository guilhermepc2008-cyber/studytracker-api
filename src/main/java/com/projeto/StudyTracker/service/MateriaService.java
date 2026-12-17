package com.projeto.StudyTracker.service;

import com.projeto.StudyTracker.dto.MateriaRequestDto;
import com.projeto.StudyTracker.dto.MateriaResponseDto;
import com.projeto.StudyTracker.dto.SessaoEstudoResponseDto;
import com.projeto.StudyTracker.entity.Materia;
import com.projeto.StudyTracker.entity.SessaoEstudo;
import com.projeto.StudyTracker.exception.RecursoNaoEncontradoException;
import com.projeto.StudyTracker.repository.MateriaRepository;
import com.projeto.StudyTracker.repository.MetaRepository;
import com.projeto.StudyTracker.repository.SessaoEstudoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MateriaService {

    private final MateriaRepository materiaRepository;
    private final MetaRepository metaRepository;
    private final SessaoEstudoRepository sessaoEstudoRepository;
    private final MetaService metaService;
    private final SessaoEstudoService sessaoEstudoService;

    public MateriaService(MateriaRepository materiaRepository,
                          MetaRepository metaRepository,
                          SessaoEstudoRepository sessaoEstudoRepository,
                          MetaService metaService,
                          SessaoEstudoService sessaoEstudoService) {
        this.materiaRepository = materiaRepository;
        this.metaRepository = metaRepository;
        this.sessaoEstudoRepository = sessaoEstudoRepository;
        this.metaService = metaService;
        this.sessaoEstudoService = sessaoEstudoService;
    }

    public List<MateriaResponseDto> listarTodas() {
        return materiaRepository.findAll().stream()
                .map(this::converterParaDto)
                .collect(Collectors.toList());
    }

    public MateriaResponseDto findById(Long id) {
        return materiaRepository.findById(id)
                .map(this::converterParaDto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada com ID: " + id));
    }

    public List<SessaoEstudoResponseDto> listarSessoesPorMateria(Long materiaId) {
        if (!materiaRepository.existsById(materiaId)) {
            throw new RecursoNaoEncontradoException("Matéria não encontrada com ID: " + materiaId);
        }
        return materiaRepository.Sessaomateria(materiaId).stream()
                .map(this::converterParaDtoSessao)
                .collect(Collectors.toList());
    }

    public MateriaResponseDto salvar(MateriaRequestDto dto) {
        Materia materia = converterParaEntidade(dto);
        materiaRepository.save(materia);
        return converterParaDto(materia);
    }

    public MateriaResponseDto atualizar(MateriaRequestDto dto, Long id) {
        return materiaRepository.findById(id).map(t -> {
                    t.setTitulo(dto.titulo());
                    t.setDescricao(dto.descricao());
                    materiaRepository.save(t);
                    return converterParaDto(t);
                }
        ).orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada com ID: " + id));
    }

    public Materia converterParaEntidade(MateriaRequestDto dto) {
        Materia materia = new Materia();
        materia.setTitulo(dto.titulo());
        materia.setDescricao(dto.descricao());
        return materia;
    }

    @Transactional
    public void deletar(Long id) {
        if (!materiaRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Matéria não encontrada com ID: " + id);
        }
        metaRepository.findByMateriaId(id).ifPresent(meta -> metaService.deletar(meta.getId()));
        List<SessaoEstudo> sessao = sessaoEstudoRepository.buscarSessoesPorMateria(id);
        for  (SessaoEstudo sessaoEstudo : sessao) {
            sessaoEstudoService.deletar(sessaoEstudo.getId());
        }
        materiaRepository.deleteById(id);
    }

    private MateriaResponseDto converterParaDto(Materia materia) {
        return new MateriaResponseDto(materia.getId(), materia.getTitulo(), materia.getDescricao());
    }

    private SessaoEstudoResponseDto converterParaDtoSessao(SessaoEstudo sessao) {
        return new SessaoEstudoResponseDto(
                sessao.getId(),
                sessao.getMateria().getId(),
                sessao.getMateria().getTitulo(),
                sessao.getInicio(),
                sessao.getFim(),
                sessao.getQuantidadeDeMinutos(),
                sessao.getAnotacao()
        );
    }
}
