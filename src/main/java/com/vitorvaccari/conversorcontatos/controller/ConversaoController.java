package com.vitorvaccari.conversorcontatos.controller;

import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.vitorvaccari.conversorcontatos.model.ResultadoConversao;
import com.vitorvaccari.conversorcontatos.service.ConversaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ConversaoController {

    private final ConversaoService conversor;

    public ConversaoController(ConversaoService conversor) {
        this.conversor = conversor;
    }

    @GetMapping("/")
    public String uploadDaPlanilhaDeCOntatos() {
        return "upload";
    }

    @PostMapping("/converter")
    public String converter(@RequestParam("arquivo") MultipartFile arquivo, Model model)
            throws IOException {
        ResultadoConversao resultado = conversor.converter(arquivo.getInputStream());
        model.addAttribute("resultado", resultado);
        return "resultado";
    }

}
