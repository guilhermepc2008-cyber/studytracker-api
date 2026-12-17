package com.projeto.StudyTracker.exception;

public class SessaoJaAbertaException extends RuntimeException {

    public SessaoJaAbertaException(String mensagem) {
        super(mensagem);
    }

    public SessaoJaAbertaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
