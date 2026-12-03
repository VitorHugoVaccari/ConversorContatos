package com.vitorvaccari.conversorcontatos.exception;

public class ArquivoInvalidoException extends RuntimeException {

    public ArquivoInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
