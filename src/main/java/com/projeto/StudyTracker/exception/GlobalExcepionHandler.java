package com.projeto.StudyTracker.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExcepionHandler {

    @ExceptionHandler(IntervaloInvalidoException.class)
    public ResponseEntity<Map<String, String>> tratarIntervaloInvalido(
            IntervaloInvalidoException exception) {
        return ResponseEntity.badRequest()
                .body(Map.of("erro", exception.getMessage()));
    }

    @ExceptionHandler(SessaoJaAbertaException.class)
    public ResponseEntity<Map<String, String>> tratarSessaoJaAberta(
            SessaoJaAbertaException exception) {
        return ResponseEntity.status(409)
                .body(Map.of("erro", exception.getMessage()));
    }

    @ExceptionHandler(SessaoJaFinalizadaException.class)
    public ResponseEntity<Map<String, String>> tratarSessaoJaFinalizada(
            SessaoJaFinalizadaException exception) {
        return ResponseEntity.status(409)
                .body(Map.of("erro", exception.getMessage()));
    }

    @ExceptionHandler(MetaJaExistenteException.class)
    public ResponseEntity<Map<String, String>> tratarMetaJaExistente(
            MetaJaExistenteException exception) {
        return ResponseEntity.status(409)
                .body(Map.of("erro", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Map<String, List<String>>>> tratarErrosDeValidacao(
            MethodArgumentNotValidException exception) {
        Map<String, List<String>> erros = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(erro -> {
            String mensagem = erro.getDefaultMessage() != null
                    ? erro.getDefaultMessage()
                    : "Valor inválido";
            erros.computeIfAbsent(erro.getField(), campo -> new ArrayList<>()).add(mensagem);
        });

        return ResponseEntity.badRequest().body(Map.of("erros", erros));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> tratarRecursoNaoEncontrado(
            RecursoNaoEncontradoException exception) {
        return ResponseEntity.status(404)
                .body(Map.of("erro", exception.getMessage()));
    }
}
