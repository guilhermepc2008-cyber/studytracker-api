package com.projeto.StudyTracker.exception;

public class MetaJaExistenteException extends RuntimeException {

    public MetaJaExistenteException(String mensagem) {
        super(mensagem);
    }

    public MetaJaExistenteException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
