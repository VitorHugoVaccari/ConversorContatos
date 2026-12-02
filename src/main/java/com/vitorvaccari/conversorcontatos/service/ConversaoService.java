package com.vitorvaccari.conversorcontatos.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.vitorvaccari.conversorcontatos.exception.PlanilhaVaziaException;
import com.vitorvaccari.conversorcontatos.model.Contato;
import com.vitorvaccari.conversorcontatos.model.ResultadoConversao;

@Service
public class ConversaoService {
    private final LeitorPlanilhaService leitorPlanilha;
    private final NomeNormalizer nomeNormalizer;
    private final TelefoneNormalizer telefoneNormalizer;
    private final VcfGeradorService vcfGerador;

    public ConversaoService(LeitorPlanilhaService leitorPlanilha, NomeNormalizer nomeNormalizer,
            TelefoneNormalizer telefoneNormalizer, VcfGeradorService vcfGerador) {

        this.leitorPlanilha = leitorPlanilha;
        this.nomeNormalizer = nomeNormalizer;
        this.telefoneNormalizer = telefoneNormalizer;
        this.vcfGerador = vcfGerador;

    }

    public ResultadoConversao converter(InputStream arquivo) throws IOException {

        List<Contato> contatosBrutos = leitorPlanilha.ler(arquivo);

        if (contatosBrutos.isEmpty()) {
            throw new PlanilhaVaziaException("A planilha não tem nenhum contato");
        }

        List<Contato> contatosLimpos = new ArrayList<>();

        int duplicados = 0;
        int semNome = 0;
        int telefoneInvalido = 0;
        int semNomeETelefoneInvalido = 0;

        Set<String> telefonesVistos = new HashSet<>();

        for (Contato contatoBruto : contatosBrutos) {
            Optional<String> nome = nomeNormalizer.normalizar(contatoBruto.nome());
            Optional<String> telefone = telefoneNormalizer.normalizar(contatoBruto.telefone());

            if (nome.isEmpty() && telefone.isEmpty()) {
                semNome++;
                telefoneInvalido++;
                semNomeETelefoneInvalido++;

            } else if (nome.isEmpty()) {
                semNome++;

            } else if (telefone.isEmpty()) {
                telefoneInvalido++;

            } else if (!telefonesVistos.add(telefone.get())) {
                duplicados++;

            } else {
                contatosLimpos.add(new Contato(nome.get(), telefone.get()));
            }
        }

        if (contatosLimpos.isEmpty()) {
            throw new PlanilhaVaziaException("Nenhum contato válido foi encontrado na planilha");
        }

        String vcfs = vcfGerador.gerar(contatosLimpos);
        int gerados = contatosLimpos.size();

        return new ResultadoConversao(vcfs, gerados, duplicados, semNome, telefoneInvalido,
                semNomeETelefoneInvalido);
    }

}
