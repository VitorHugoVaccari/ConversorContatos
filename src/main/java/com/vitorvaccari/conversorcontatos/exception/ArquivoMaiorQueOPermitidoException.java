package com.vitorvaccari.conversorcontatos.exception;

public class ArquivoMaiorQueOPermitidoException extends RuntimeException {

    public ArquivoMaiorQueOPermitidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
