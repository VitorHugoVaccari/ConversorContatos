package com.vitorvaccari.conversorcontatos.model;

public record ResultadoConversao(String vcf, int gerados, int duplicados, int soSemNome, int soTelefoneInvalido,
                int semNomeETelefoneInvalido) {

}
