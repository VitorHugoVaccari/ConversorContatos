# Conversor de Contatos (Excel → vCard)

Aplicação web em Java e Spring Boot que converte a planilha de clientes exportada pelo sistema de uma barbearia em um arquivo de contatos (`.vcf`), pronto para importar na agenda do celular.

Desenvolvido como projeto freelance para a Barbearia Teles (Nova Lima, MG).

## O problema

O sistema usado pela barbearia exporta os clientes em uma planilha Excel com milhares de linhas. Salvar cada um como contato para usar no WhatsApp era um trabalho manual de dias. Com o conversor, o fluxo leva poucos minutos: subir a planilha, baixar o `.vcf` e importar.

## O que o projeto faz

- Lê a planilha `.xlsx` (primeira aba, ignorando a linha de cabeçalho).
- Normaliza os telefones para o formato internacional (`+55...`).
- Limpa os nomes (espaços repetidos, aspas nas pontas).
- Remove telefones duplicados, mantendo o primeiro contato.
- Descarta contatos sem nome ou com telefone inválido e mostra quantos foram descartados e por quê.
- Gera um arquivo vCard 3.0 em UTF-8, com acentos preservados.
- Mostra mensagens de erro claras para arquivo que não é planilha, planilha sem contatos, envio sem arquivo e arquivo acima do limite.

## Como usar

1. Prepare a planilha em Excel (`.xlsx`). O programa lê por posição de coluna: o **nome na primeira coluna** e o **celular na segunda**. Veja as [limitações](#o-que-o-projeto-não-faz).
2. Abra a tela inicial, escolha a planilha e clique em **Enviar planilha**.
3. Confira o resumo da conversão: contatos convertidos, duplicados, só sem nome, só com telefone inválido e com os dois problemas.
4. Se houver contatos convertidos, clique em **Baixar** para obter o `contatos.vcf`.
5. Importe o arquivo no celular.

## Como os dados são tratados

### Telefones

| Entrada (exemplo fictício) | Resultado |
|---|---|
| `(31) 99999-1111` (11 dígitos) | `+5531999991111` |
| `3133334444` (10 dígitos) | `+553133334444` |
| `5531999991111` (13 dígitos, com 55) | `+5531999991111` |
| `99999-1111` (sem DDD) | inválido |

Regras: remove tudo que não é dígito; 10 ou 11 dígitos recebem `+55`; 12 ou 13 dígitos começando com `55` recebem `+`; qualquer outro tamanho é inválido.

### Nomes

Espaços repetidos viram um só, aspas simples e duplas são removidas das pontas, e apóstrofos internos são preservados (`D'Avila`). A capitalização **não** é alterada. Nome que fica vazio depois da limpeza é descartado.

### Resumo

Cada contato da planilha cai em **uma única categoria**: convertido, duplicado, só sem nome, só telefone inválido, ou sem nome e com telefone inválido. A soma dos cinco números é igual ao total de linhas com dados.

## O que o projeto não faz

Limitações conhecidas, em ordem de importância:

1. **Não lê as colunas pelo cabeçalho.** A leitura é por posição: coluna 1 = nome, coluna 2 = celular. Se a planilha tiver outra ordem de colunas, o resultado sai errado, sem erro. O texto do cabeçalho nunca é consultado.
2. **Lê só a primeira aba** da planilha.
3. **Não valida o DDD.** Um DDD inexistente (por exemplo `01`) é aceito se o tamanho do número estiver certo. Número com zero antes do DDD é rejeitado.
4. **Não força o nono dígito.** Números com 10 dígitos são mantidos como vieram.
5. **Não verifica se o número existe no WhatsApp.** O arquivo apenas cria contatos na agenda.
6. **Limite de 8 MB** por arquivo.
7. **O download depende da sessão.** O `.vcf` fica em memória, ligado à sessão do navegador. Se a sessão expirar ou o servidor reiniciar, é preciso converter de novo.
8. **Não guarda histórico.** Toda conversão gera todos os contatos, sem saber quais já foram importados antes.
9. **Roda localmente.** Não há versão hospedada.
10. **Testes da camada web ainda não existem.** Os serviços têm testes automatizados; controller e tratamento de erros foram validados manualmente.

## Tecnologias

| Item | Uso |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 4.2.0 | Aplicação web, injeção de dependência, tratamento de erros |
| Thymeleaf | Telas (upload, resumo, ajuda) |
| Apache POI 6.0.0 | Leitura da planilha Excel |
| JUnit | Testes automatizados |
| Maven (wrapper) | Build e dependências |

## Como rodar

Requisito: JDK 21.

```bash
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Abra `http://localhost:8080`.

Para rodar os testes:

```bash
.\mvnw.cmd test
```

## Estrutura

```
src/main/java/com/vitorvaccari/conversorcontatos/
├── controller/   ConversaoController, ErrosWebHandler
├── service/      LeitorPlanilhaService, NomeNormalizer, TelefoneNormalizer,
│                 VcfGeradorService, ConversaoService
├── model/        Contato, ResultadoConversao
└── exception/    PlanilhaVaziaException, ArquivoInvalidoException, ArquivoNaoEnviadoException
src/main/resources/
├── templates/    upload.html, resultado.html, ajuda.html
└── static/css/
```

## Decisões de design

- **Telefone como `String`, não número.** O telefone é manipulado como texto (limpeza, prefixo) e nunca entra em cálculo. Número também perderia zeros e viraria notação científica na leitura do Excel.
- **Categorias de contato mutuamente exclusivas.** Evita contadores que se sobrepõem e resumos que não fecham a conta.
- **Nenhum contato válido devolve o resumo, não um erro.** O usuário precisa ver os números para saber o que corrigir. Só planilha sem nenhuma linha de dados lança exceção.
- **Em duplicado, o primeiro fica.** A planilha vem em ordem alfabética, então o critério é previsível.
- **`VcfGeradorService` confia em quem chama.** Ele recebe contatos já normalizados; a limpeza e a contagem ficam no `ConversaoService`.
- **Download pela sessão, sem banco.** Para o escopo atual, é a opção mais simples.
- **Exceções próprias com mensagens em português.** Erros técnicos (por exemplo, do Apache POI) são traduzidos e tratados em um `@ControllerAdvice`; a causa original fica no log, e o usuário vê só a mensagem.

## Privacidade

A aplicação não grava os dados da planilha em disco nem em banco de dados; o `.vcf` fica apenas na memória da sessão. O repositório não contém dados reais de clientes: os testes usam planilhas e contatos fictícios, e arquivos `.xlsx` e `.vcf` estão no `.gitignore`.

## Próximos passos

- Ler as colunas pelo cabeçalho (`Nome` e `Celular`), ignorando as demais.
- Testes `MockMvc` para o controller e o tratamento de erros.
- Evolução futura: guardar os números já processados para gerar `.vcf` só com os contatos novos, validar DDD e gerar relatório das linhas rejeitadas.
