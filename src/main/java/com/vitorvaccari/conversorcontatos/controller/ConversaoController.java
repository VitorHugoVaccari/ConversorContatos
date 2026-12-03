package com.vitorvaccari.conversorcontatos.controller;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.vitorvaccari.conversorcontatos.exception.ArquivoNaoEnviadoException;
import com.vitorvaccari.conversorcontatos.model.ResultadoConversao;
import com.vitorvaccari.conversorcontatos.service.ConversaoService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ConversaoController {

    private static final String CONTATOS_VCF_SESSION_ATTRIBUTE = "contatosVcf";

    private final ConversaoService conversor;

    public ConversaoController(ConversaoService conversor) {
        this.conversor = conversor;
    }

    @GetMapping("/")
    public String exibirFormulario() {
        return "upload";
    }

    @GetMapping("/ajuda")
    public String exibirAjuda() {
        return "ajuda";
    }

    @PostMapping("/converter")
    public String converter(@RequestParam("arquivo") MultipartFile arquivo, HttpSession session, Model model)
            throws IOException {

        if (arquivo.isEmpty()) {
            throw new ArquivoNaoEnviadoException("Escolha uma planilha antes de enviar.");
        }

        ResultadoConversao resultado = conversor.converter(arquivo.getInputStream());
        if (resultado.gerados() > 0) {
            session.setAttribute(CONTATOS_VCF_SESSION_ATTRIBUTE, resultado.vcf());
        } else {
            session.removeAttribute(CONTATOS_VCF_SESSION_ATTRIBUTE);
        }
        model.addAttribute("resultado", resultado);

        return "resultado";
    }

    @GetMapping("/baixar")
    public ResponseEntity<byte[]> baixar(HttpSession session) {

        String vcf = (String) session.getAttribute(CONTATOS_VCF_SESSION_ATTRIBUTE);
        if (vcf == null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create("/"))
                    .build();
        }

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=contatos.vcf")
                .header("Content-Type", "text/vcard; charset=UTF-8")
                .body(vcf.getBytes(StandardCharsets.UTF_8));
    }

}
