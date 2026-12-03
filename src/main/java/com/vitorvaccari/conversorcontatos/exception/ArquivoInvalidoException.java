package com.vitorvaccari.conversorcontatos.exception;

import java.io.IOException;

public class ArquivoInvalidoException extends RuntimeException {

    public ArquivoInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
