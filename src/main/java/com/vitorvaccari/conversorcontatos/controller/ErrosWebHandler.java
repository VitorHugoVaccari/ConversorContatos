package com.vitorvaccari.conversorcontatos.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.vitorvaccari.conversorcontatos.exception.ArquivoInvalidoException;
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
}
