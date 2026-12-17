package com.projeto.StudyTracker.exception;

public class SessaoJaFinalizadaException extends RuntimeException {
    public SessaoJaFinalizadaException(String message) {
        super(message);
    }
}
