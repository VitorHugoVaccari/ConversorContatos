package com.vitorvaccari.conversorcontatos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vitorvaccari.conversorcontatos.exception.PlanilhaVaziaException;
import com.vitorvaccari.conversorcontatos.model.Contato;
import com.vitorvaccari.conversorcontatos.model.ResultadoConversao;

public class ConversaoServiceTest {
    private ConversaoService servico;

    @BeforeEach
    void setUp() {
        this.servico = new ConversaoService(new LeitorPlanilhaService(), new NomeNormalizer(), new TelefoneNormalizer(),
                new VcfGeradorService());
    }

    private InputStream planilhaContatos(List<Contato> contatos) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet aba = wb.createSheet("Contatos");

            Row cabecalho = aba.createRow(0);
            cabecalho.createCell(0).setCellValue("Nome");
            cabecalho.createCell(1).setCellValue("Telefone");

            int numeroDaLinha = 1;
            for (Contato contato : contatos) {
                Row linha = aba.createRow(numeroDaLinha);
                linha.createCell(0).setCellValue(contato.nome());
                linha.createCell(1).setCellValue(contato.telefone());
                numeroDaLinha++;
            }

            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            wb.write(saida);
            return new ByteArrayInputStream(saida.toByteArray());

        }
    }

    @Test
    void deveAceitarDoisContatos() throws Exception {
        List<Contato> contatos = List.of(
                new Contato("João", "(31) 99999-0001"),
                new Contato("Maria", "(31) 99999-0002"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(2, resultado.gerados());

        assertEquals(0, resultado.duplicados());
        assertEquals(0, resultado.soSemNome());
        assertEquals(0, resultado.soTelefoneInvalido());
        assertEquals(0, resultado.semNomeETelefoneInvalido());

        assertTrue(resultado.vcf().contains("FN:João"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990001"));

        assertTrue(resultado.vcf().contains("FN:Maria"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990002"));
    }

    @Test
    void deveTratarNumeroDeContatoInvalido() throws Exception {
        List<Contato> contatos = List.of(
                new Contato("João", "(31) 99999-0001"),
                new Contato("Maria", "abc"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(1, resultado.gerados());

        assertEquals(0, resultado.duplicados());
        assertEquals(0, resultado.soSemNome());
        assertEquals(1, resultado.soTelefoneInvalido());
        assertEquals(0, resultado.semNomeETelefoneInvalido());

        assertTrue(resultado.vcf().contains("FN:João"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990001"));

        assertFalse(resultado.vcf().contains("FN:Maria"));

    }

    @Test
    void deveTratarContatoSemNome() throws Exception {
        List<Contato> contatos = List.of(
                new Contato("João", "(31) 99999-0001"),
                new Contato("", "(31) 99999-0002"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(1, resultado.gerados());

        assertEquals(0, resultado.duplicados());
        assertEquals(1, resultado.soSemNome());
        assertEquals(0, resultado.soTelefoneInvalido());
        assertEquals(0, resultado.semNomeETelefoneInvalido());

        assertTrue(resultado.vcf().contains("FN:João"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990001"));

        assertFalse(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990002"));
    }

    @Test
    void deveTratarContatoSemNomeENumeroInvalido() throws Exception {
        List<Contato> contatos = List.of(
                new Contato("João", "(31) 99999-0001"),
                new Contato("", "abc"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(1, resultado.gerados());

        assertEquals(0, resultado.duplicados());
        assertEquals(0, resultado.soSemNome());
        assertEquals(0, resultado.soTelefoneInvalido());
        assertEquals(1, resultado.semNomeETelefoneInvalido());

        assertTrue(resultado.vcf().contains("FN:João"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990001"));
    }

    @Test
    void deveTratarContatoDuplicado() throws Exception {
        List<Contato> contatos = List.of(
                new Contato("João", "(31) 99999-0001"),
                new Contato("João Silva", "31999990001"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(1, resultado.gerados());

        assertEquals(1, resultado.duplicados());
        assertEquals(0, resultado.soSemNome());
        assertEquals(0, resultado.soTelefoneInvalido());
        assertEquals(0, resultado.semNomeETelefoneInvalido());

        assertTrue(resultado.vcf().contains("FN:João"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990001"));

        assertFalse(resultado.vcf().contains("João Silva"));
    }

    @Test
    void deveManterOPrimeiroContatoCasoDuplicado() throws Exception {
        List<Contato> contatos = List.of(
                new Contato("Pedro", "(31) 99999-0001"),
                new Contato("Paulo", "31999990001"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(1, resultado.gerados());

        assertEquals(1, resultado.duplicados());
        assertEquals(0, resultado.soSemNome());
        assertEquals(0, resultado.soTelefoneInvalido());
        assertEquals(0, resultado.semNomeETelefoneInvalido());

        assertTrue(resultado.vcf().contains("FN:Pedro"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990001"));

        assertFalse(resultado.vcf().contains("FN:Paulo"));
    }

    @Test
    void deveTratarContatoDuplicadoMasSemNome() throws Exception {
        List<Contato> contatos = List.of(
                new Contato("", "(31) 99999-0001"),
                new Contato("João", "(31) 99999-0001"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(1, resultado.gerados());

        assertEquals(0, resultado.duplicados());
        assertEquals(1, resultado.soSemNome());
        assertEquals(0, resultado.soTelefoneInvalido());
        assertEquals(0, resultado.semNomeETelefoneInvalido());

        assertTrue(resultado.vcf().contains("FN:João"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990001"));

    }

    @Test
    void deveFuncionarComTodosOsTiposDeContato() throws Exception {
        List<Contato> contatos = List.of(
                new Contato("João", "(31) 99999-9999"),

                new Contato("Maria", "(31) 99999-0001"),
                new Contato("Mariana", "31999990001"),

                new Contato("", "(31) 99999-0000"),
                new Contato("Paulo", "(31) 99999-0000"),

                new Contato("Pedro", "abc"),

                new Contato("", "abc"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(3, resultado.gerados());

        assertEquals(1, resultado.duplicados());
        assertEquals(1, resultado.soSemNome());
        assertEquals(1, resultado.soTelefoneInvalido());
        assertEquals(1, resultado.semNomeETelefoneInvalido());

        assertEquals(contatos.size(), resultado.gerados() + resultado.duplicados() + resultado.soSemNome()
                + resultado.soTelefoneInvalido() + resultado.semNomeETelefoneInvalido());

        assertTrue(resultado.vcf().contains("FN:João"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999999999"));

        assertTrue(resultado.vcf().contains("FN:Maria"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990001"));

        assertTrue(resultado.vcf().contains("FN:Paulo"));
        assertTrue(resultado.vcf().contains("TEL;TYPE=CELL:+5531999990000"));

        assertFalse(resultado.vcf().contains("FN:Mariana"));
        assertFalse(resultado.vcf().contains("FN:Pedro"));

    }

    @Test
    void deveFalharQuandoNaoHaContatos() throws Exception {
        InputStream vazia = planilhaContatos(List.of());

        PlanilhaVaziaException erro = assertThrows(PlanilhaVaziaException.class, () -> servico.converter(vazia));

        assertEquals("A planilha não tem nenhum contato", erro.getMessage());
    }

    @Test
    void deveDevolverResumoComZeroGeradosQuandoNenhumContatoValido() throws Exception {
        List<Contato> contatos = List.of(
                new Contato(" ", "a"),
                new Contato("  ", "ab"),
                new Contato("   ", "abc"));

        ResultadoConversao resultado = servico.converter(planilhaContatos(contatos));

        assertEquals(0, resultado.gerados());

        assertEquals("", resultado.vcf());
        assertEquals(0, resultado.duplicados());
        assertEquals(0, resultado.soSemNome());
        assertEquals(0, resultado.soTelefoneInvalido());
        assertEquals(3, resultado.semNomeETelefoneInvalido());

    }
}
