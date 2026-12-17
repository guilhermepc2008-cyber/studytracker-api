package com.projeto.StudyTracker.service;

import com.projeto.StudyTracker.dto.AnotacaoRequestDto;
import com.projeto.StudyTracker.dto.SessaoEstudoRequestDto;
import com.projeto.StudyTracker.dto.SessaoEstudoResponseDto;
import com.projeto.StudyTracker.entity.Materia;
import com.projeto.StudyTracker.entity.SessaoEstudo;
import com.projeto.StudyTracker.exception.RecursoNaoEncontradoException;
import com.projeto.StudyTracker.exception.IntervaloInvalidoException;
import com.projeto.StudyTracker.exception.SessaoJaAbertaException;
import com.projeto.StudyTracker.exception.SessaoJaFinalizadaException;
import com.projeto.StudyTracker.repository.MateriaRepository;
import com.projeto.StudyTracker.repository.SessaoEstudoRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SessaoEstudoService {

    private final SessaoEstudoRepository sessaoEstudoRepository;
    private final MateriaRepository materiaRepository;

    public SessaoEstudoService(SessaoEstudoRepository sessaoEstudoRepository,
                               MateriaRepository materiaRepository) {
        this.sessaoEstudoRepository = sessaoEstudoRepository;
        this.materiaRepository = materiaRepository;
    }

    public List<SessaoEstudoResponseDto> listarTodas() {
        return sessaoEstudoRepository.findAll().stream()
                .map(this::converterParaDto)
                .collect(Collectors.toList());
    }

    public SessaoEstudoResponseDto buscarPorId(Long id) {
        Optional<SessaoEstudo> sessaoEstudo = sessaoEstudoRepository.findById(id);
        return sessaoEstudo.map(this::converterParaDto).orElseThrow(() ->  new RecursoNaoEncontradoException("Sessão não encontrada com ID: " + id));
    }

    public SessaoEstudoResponseDto patchAnotacao(Long id, AnotacaoRequestDto anotacaoRequestDto) {
        return sessaoEstudoRepository.findById(id).map(t -> {
            t.setAnotacao(anotacaoRequestDto.anotacao());
            sessaoEstudoRepository.save(t);
            return converterParaDto(t);
        }).orElseThrow(()-> new RecursoNaoEncontradoException("Sessão não encontrada com ID: " + id));
    }

    public SessaoEstudoResponseDto iniciar(SessaoEstudoRequestDto dto) {
        if (verificaSessaoAberta()) {
            throw new SessaoJaAbertaException("Já existe uma sessão de estudo aberta");
        }
        SessaoEstudo sessao = converterParaEntidade(dto);
        try {
            sessao = sessaoEstudoRepository.saveAndFlush(sessao);
        } catch (DataIntegrityViolationException exception) {
            Throwable causa = exception;
            while (causa != null) {
                if (causa instanceof ConstraintViolationException violacao
                        && "uk_sessao_unica_aberta".equals(violacao.getConstraintName())) {
                    throw new SessaoJaAbertaException("Já existe uma sessão de estudo aberta", exception);
                }
                causa = causa.getCause();
            }
            throw exception;
        }
        return converterParaDto(sessao);
    }

    public Boolean verificaSessaoAberta() {
        Optional<SessaoEstudo> sessao = sessaoEstudoRepository.buscarPorFimNulo();
        if (sessao.isPresent()) {
            return true;
        }
        return false;
    }

    public List<SessaoEstudoResponseDto> verificaSessaoIntervalo(LocalDateTime inicio, LocalDateTime fim) {
        validarIntervalo(inicio, fim);
        return sessaoEstudoRepository.buscarPorIntervalo(inicio, fim)
                .stream()
                .map(this::converterParaDto)
                .collect(Collectors.toList());
    }

    public List<SessaoEstudoResponseDto> verificaSessaoIntervaloMateria(LocalDateTime inicio, LocalDateTime fim, Long materiaId) {
        validarIntervalo(inicio, fim);
        if (!materiaRepository.existsById(materiaId)) {
            throw new RecursoNaoEncontradoException("Matéria não encontrada com ID: " + materiaId);
        }
        return sessaoEstudoRepository.buscarPorMateriaEIntervalo(materiaId, inicio, fim)
                .stream()
                .map(this::converterParaDto)
                .collect(Collectors.toList());
    }

    private void validarIntervalo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            throw new IntervaloInvalidoException("Informe as duas datas: de e ate");
        }
        if (inicio.isAfter(fim)) {
            throw new IntervaloInvalidoException("A data de início não pode ser posterior à data de fim");
        }
    }

    public SessaoEstudoResponseDto buscarSessaoAberta() {
        Optional<SessaoEstudo> sessao = sessaoEstudoRepository.buscarPorFimNulo();
        if (sessao.isPresent()) {
            sessao.get().setQuantidadeDeMinutos((int) Duration.between(sessao.get().getInicio(), LocalDateTime.now()).toMinutes());
            return converterParaDto(sessao.get());
        }
        throw new RecursoNaoEncontradoException("Nenhuma sessão aberta");
    }

    public SessaoEstudo converterParaEntidade(SessaoEstudoRequestDto dto) {
        Materia materia = materiaRepository.findById(dto.materiaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada com ID: " + dto.materiaId()));

        SessaoEstudo sessao = new SessaoEstudo(materia, dto.anotacao());
        return sessao;
    }

    public void deletar(Long id) {
        if (!sessaoEstudoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Sessão não encontrada com ID: " + id);
        }
        sessaoEstudoRepository.deleteById(id);
    }

    public SessaoEstudoResponseDto patchFinalizar(Long id) {
        return sessaoEstudoRepository.findById(id).map(s -> {
                    if (s.getFim() != null) {
                        throw new SessaoJaFinalizadaException("A sessão ja foi finalizada com ID: " + id);
                    }
                    s.finalizar();
                    sessaoEstudoRepository.save(s);
                    return converterParaDto(s);
                }
        ).orElseThrow(() -> new RecursoNaoEncontradoException("Sessão não encontrada com ID: " + id));
    }

    private SessaoEstudoResponseDto converterParaDto(SessaoEstudo sessao) {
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
