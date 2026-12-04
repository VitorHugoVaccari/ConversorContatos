package com.vitorvaccari.conversorcontatos.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.vitorvaccari.conversorcontatos.exception.ArquivoInvalidoException;
import com.vitorvaccari.conversorcontatos.exception.ArquivoNaoEnviadoException;
import com.vitorvaccari.conversorcontatos.exception.PlanilhaVaziaException;

@ControllerAdvice
public class ErrosWebHandler {

    private static final String UPLOAD_VIEW = "upload";

    @ExceptionHandler(PlanilhaVaziaException.class)
    public String listaVazia(PlanilhaVaziaException e, Model model) {

        model.addAttribute("erro", e.getMessage());
        return UPLOAD_VIEW;
    }

    @ExceptionHandler(ArquivoInvalidoException.class)
    public String arquivoInvalido(ArquivoInvalidoException e, Model model) {

        model.addAttribute("erro", e.getMessage());
        return UPLOAD_VIEW;
    }

    @ExceptionHandler (ArquivoNaoEnviadoException.class) 
    public String arquivoNaoEnviado(ArquivoNaoEnviadoException e, Model model) {
        model.addAttribute("erro", e.getMessage());
        return UPLOAD_VIEW;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String arquivoGrande(Model model) {

        model.addAttribute("erro", "O arquivo é grande demais. O limite é de 8MB.");
        return UPLOAD_VIEW;
    }
}
