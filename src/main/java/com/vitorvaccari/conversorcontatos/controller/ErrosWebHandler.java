package com.vitorvaccari.conversorcontatos.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.vitorvaccari.conversorcontatos.exception.ArquivoInvalidoException;
import com.vitorvaccari.conversorcontatos.exception.ArquivoMaiorQueOPermitidoException;
import com.vitorvaccari.conversorcontatos.exception.PlanilhaVaziaException;

@ControllerAdvice
public class ErrosWebHandler {

    @ExceptionHandler(PlanilhaVaziaException.class)
    public String listaVazia(PlanilhaVaziaException e, Model model) {

        model.addAttribute("erro", e.getMessage());
        return "upload";
    }

    @ExceptionHandler(ArquivoInvalidoException.class)
    public String arquivoInvalido(ArquivoInvalidoException e, Model model) {

        model.addAttribute("erro", e.getMessage());
        return "upload";
    }

    @ExceptionHandler(ArquivoMaiorQueOPermitidoException.class)
    public String arquivoGrande(Model model) {

        model.addAttribute("erro", "O arquivo é grande demais. O limite é de 8MB.");
        return "upload";
    }
}
