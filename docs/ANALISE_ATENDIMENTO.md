# Análise de Atendimento — Demanda STRY00146860

**Demanda:** `STRY00146860: SIGCT - Defeito nos indicadores do contrato 4012/2025 e 3034/2023`  
**Fontes consolidadas:** `README.md` e documentos da pasta `anexos/` (`Análise.docx`, `Atraso - Indicadores 4012.xlsx`, `TMAE000198 - SIGCT_MemoriaCalculo_SPE202500033_deflator_500k.xlsx`, `Captura de tela 2026-10-28 133615.png` e `imagem (36).png`), cruzados com as simulações e validações realizadas no SIGCT.  
**Data:** 06/12/2026

---

## 1. Visão Geral da Demanda e Mapeamento dos Anexos

A demanda relata ocorrências no cálculo de indicadores e do Fator de Nível de Serviço (FNS), agrupadas em três cenários em `README.md` e cinco evidências em `anexos/`. Embora o título da demanda mencione os contratos `04012/2025` e `03034/2023`, o cruzamento das equipes citadas nos cenários e evidências identificou **três contratos distintos**:

| Contrato | Fornecedor | Cenários (`README.md`) | Evidências (`anexos/`) | Situação do Atendimento |
|---|---|---|---|---|
| **`04012/2025`** (`nu_contrato = 1004`) | SPREAD | Título + **Cenário 1** (`BRE202500161`, `BRE202500167`, `SPE202500033`, `SPE202500054`) | `Análise.docx`, `Atraso - Indicadores 4012.xlsx`, `TMAE000198 - SIGCT_MemoriaCalculo_SPE202500033_deflator_500k.xlsx`, `Captura de tela 2026-10-28 133615.png` | Diagnóstico concluído (G1–G4); scripts `01`/`02` de `IEQQET` criados; pendente revalidação do G2 e decisão negocial sobre parametrizações e dados (`04012_2025/RELATORIO.md`) |
| **`03034/2023`** (`nu_contrato = 849`) | FOTON | Título | *(sem anexo exclusivo)* | Validação integral concluída das `193` equipes (`G1`, `G2`, `G3` e `G4`); scripts `01`/`02`/`03` validados; pendente decisão negocial sobre saneamento de dados (`03034_2023/RELATORIO.md`) |
| **`03438/2023`** (`nu_contrato = 859`) | SPREAD | **Cenário 2** (`BRE202300169`) e **Cenário 3** (`RJE202300020` / `TMAE012392`) | `imagem (36).png` (`Relatório de Indicadores` da `BRE202300169`) | Causa raiz dos Cenários 2 e 3 identificada no banco; aguardando confirmação do gestor sobre inclusão no escopo de validação/reprocessamento (`TODO.md`) |

---

## 2. Contrato `04012/2025` (`nu_contrato = 1004` — SPREAD)

### 2.1. O Que Foi Solicitado e Evidenciado

1. **Cenário 1 (`README.md` — Indicadores não considerados no cálculo do Grupo 4):**
   - Relato de que o SIGCT calcula o SLA do Grupo 4 considerando exclusivamente o `IEQDES` (média do `IEQDEP` das equipes do Grupo 1), desconsiderando `IEQQL`, `IEQQPZ` e `IEQQET` e gerando descontos retroativos.
   - Equipes exemplificadas: `BRE202500161`, `BRE202500167`, `SPE202500033` e `SPE202500054`.
2. **Anexo `Análise.docx`:**
   - Confirma em consulta à base e à memória de cálculo que `IEQQL`, `IEQQPZ` e `IEQQET` ficam em branco/zerados, fazendo com que `IEQDEP` assuma exatamente o mesmo valor de `IEQDES` (exemplo registrado com `IEQDEP = IEQDES = 0,81477` em `21/08/2026` a `20/09/2026`).
3. **Anexo `Atraso - Indicadores 4012.xlsx`:**
   - Aba `ACIONAMENTO` com **`839` solicitações** vinculadas a **8 equipes** (`7` do Grupo 4: `BRE202500161` `50`, `BRE202500167` `199`, `SPE202500017` `161`, `SPE202500033` `140`, `SPE202500037` `75`, `SPE202500043` `195`, `SPE202500054` `16`; e `1` do Grupo 04-A: `SPE202500056` `3`).
   - Evidencia **`547` entregas `No Prazo`** e **`292` em `Atraso`**, distribuídas principalmente em `Serviço de Análise de Negócio` (`645`), `Apoio à Gestão de Projetos` (`63`), `Manutenção Evolutiva` (`51`), `Apoio a Arquitetura de Software` (`47`) e `Serviços de Scrum Master` (`21`), nas situações `Implantado` (`523`), `Aceito` (`180`), `Pronto` (`57`) e `Concluído` (`57`) — entregas que não entraram nos indicadores próprios do Grupo 4.
4. **Anexos `TMAE000198 - SIGCT_MemoriaCalculo_SPE202500033_deflator_500k.xlsx` e `Captura de tela 2026-10-28 133615.png`:**
   - Memória de cálculo da equipe **`SPE202500033`** (`nu_equipe = 2983`, Grupo 4): exibe `Serviços Contratados = 0`, `Serviços Entregues = 0` e `IEQQL`/`IEQQPZ`/`IEQQET = N/A` (ilustrado em `5818 - Fevereiro/2026` na captura de tela), com descontos de FNS (`0,50` em `Março/2026`; `0,80` em `Abril/2026`, `Maio/2026` e `Agosto/2026`; `0,90` em `Junho/2026` e `Julho/2026`) determinados exclusivamente pelo `IEQDES`.

### 2.2. Diagnóstico Técnico e Achados Consolidados (`04012_2025/RELATORIO.md`)

- **Grupo 4 (`7` equipes — `R$ -1.921.537,73` em TMAE; `R$ -3.002.986,43` brutos) e Grupo 04-A (`SPE202500056`):**
  - **Causa raiz do Cenário 1:** todos os **`15` serviços** do Grupo 4 (`nu_tipo_grupo = 65`) — e o serviço `2265` do Grupo 04-A (`147`) — estão cadastrados com `ic_servico_compoe_calculo_fns = 'N'` em `gcttb055_servico_contrato`. Como as rotinas de `IEQQL`, `IEQQPZ` e `IEQQET` filtram `ic_solicitacao_compoe_fns = 'S'`, todas as `802` entregas reais são desconsideradas e `IEQDES` passa a representar `100%` do peso efetivo do `IEQDEP`.
  - **Dados de apoio caso os serviços sejam habilitados:** `700` de `802` entregas (`87,3%`) estão em situações ausentes da tabela original `gcttb192_servico_contratado` (`513` `Implantado`, `178` `Aceito`), `23` solicitações `Concluído` estão sem `dh_efetiva` e `Serviços de Scrum Master` está cadastrado sob o identificador `2201`.
- **Grupo 1 (`15` equipes — `R$ -3.420.664,41` em TMAE, `-29,75%`):**
  - `100%` decorrente da aplicação retroativa do FNS (`128` de `163` faturas com desconto), impulsionada por `193` solicitações de `Manutenção Evolutiva` com `PF = 0,00` (`177` já concluídas/entregues; `28` ciclos regulares com `IEQPR = 0,00`), `6` outros tipos de serviço fora do FNS (`106` itens / `115,68 PF` já contados), ausência de avaliação de `IEQNP` (elevando o peso efetivo do `IEQPR` para `57,14%`) e sprints paralelas/estendidas. O desempenho do Grupo 1 impacta diretamente o Grupo 4 via `IEQDES`.
- **Grupo 2 (`17` equipes):**
  - `13` de `24` solicitações elegíveis ao FNS (`54,2%`, em `7` equipes) estão na situação `Concluído` com data de resolução preenchida (`Julho/2026`–`Agosto/2026`), porém sem `dh_efetiva` (exposição de até **`R$ -422.758,74`** em `FNS = 0,40`); `95,7%` (`535` de `559`) das solicitações estão fora do FNS (incluindo `244` em `Serviços Técnicos Especializados` no plural); e a situação `Implantado` estava ausente da `gcttb192` (`SPE202500014`, `STRY00067552`).
- **Grupo 3 (`5` equipes — `TMAE = R$ 0,00`):**
  - `100%` dos `10` serviços cadastrados estão com `ic_servico_compoe_calculo_fns = 'N'` (`554` solicitações de testes fora do FNS) e o `IEQDEP (21)` está com `ic_aplica_indicador = 'N'` em `gcttb115_grupo_indicador`. Na amostra, há `506` entregas fora da lista original de `IEQQET` e `35` solicitações `Concluído` sem `dh_efetiva`.

### 2.3. Artefatos Produzidos e Pendências (`04012/2025`)

- Relatório detalhado: `04012_2025/RELATORIO.md`.
- Scripts DML de `IEQQET` preparados (`88` registros cada para grupos `63`, `64`, `65` e `147`, incluindo `Implantado` e `Aceito`): `04012_2025/01_insere_situacoes_servico_contratado.sql` e `04012_2025/02_insere_situacoes_servico_entregues.sql`.
- **Pendências:** aplicar os scripts `01` e `02` e revalidar o Grupo 2 com a nova `gctfn337`; obter definição negocial sobre habilitação dos serviços em `gcttb055` (G1, G2, G3, G4 e G4-A), `ic_aplica_indicador` do Grupo 3, saneamento de PF (G1) e saneamento de `dh_efetiva` (G2/G3/G4).

---

## 3. Contrato `03034/2023` (`nu_contrato = 849` — FOTON)

### 3.1. O Que Foi Solicitado

- Incluído no título da demanda `STRY00146860` para revisão e correção do cálculo dos indicadores e ajustes em todos os grupos do contrato, assegurando aderência às fórmulas contratuais e eliminando descontos retroativos ou devoluções decorrentes de cálculo incorreto.

### 3.2. Diagnóstico Técnico e Resultados Consolidados (`03034_2023/RELATORIO.md`)

Foram simuladas e validadas integralmente todas as **193 equipes faturadas** (`2.525` faturas com `IEQDEP`), com total pago acumulado de `R$ 171.355.826,15`, recalculado de `R$ 171.052.921,46` e saldo líquido de **`R$ -302.904,69`** (`-0,18%`):

- **Grupo 1 (`55` equipes — `55/55 OK`, `TMAE = R$ +276.464,28`):**
  - Identificadas e corrigidas `8` equipes do lote `652xxx` de `Novembro/2026` nas quais `gctfn345` não havia aplicado o fator FNS sobre `61` termos fictícios (recuperação de **`R$ +373.164,54`**).
  - Principais descontos remanescentes decorrem de `6` ciclos `NF` sem solicitações vinculadas (`BRE202300200`, `BRE202300143` e `BRE202300193`: **`R$ -81.119,10`**) e revisões de PF após `Abril/2026` (`SPE202300160` e `BRE202500126`: **`R$ -37.820,02`**).
- **Grupo 2 (`48` equipes — `42 OK`, `6 ALERTA`, `0 ERRO`, `TMAE = R$ +110.930,09`):**
  - `gcttb192_servico_contratado` e `gcttb191_servico_entregue` estavam vazias (`0` registros), deixando `IEQQET = NULL`. Com o ajuste de `gctfn337`/`gctfn308` e a carga das `22` situações válidas (`scripts 01 e 02`), o `IEQQET` passou a ser apurado em `100%` das faturas (`650/650`), restabelecendo **`R$ +125.187,39`** em `8` equipes.
  - Identificadas `42` solicitações concluídas/contratadas (`41` `Concluído` com data de resolução + `1` `Pronto`) sem `dh_efetiva` em `6` equipes (impactando `SPE202300176` em `Agosto/2026` e `Setembro/2026`).
- **Grupo 3 (`38` equipes — `33 OK`, `5 ALERTA`, `0 ERRO`, `TMAE = R$ -569.200,74`):**
  - O `IEQDEP (21)` estava com `ic_aplica_indicador = 'N'` em `gcttb115_grupo_indicador` (único grupo do contrato sem indicador habilitado para aplicação). Corrigido via `03_corrige_configuracao_indicador.sql`.
  - **`158` registros na amostra (`126` solicitações distintas)** em `5` equipes estão em situação `Concluído`/`Pronto` sem `dh_efetiva`, respondendo diretamente por **`R$ -413.195,57` (`72,6%`)** dos descontos do grupo (além de `R$ -95.916,09` na `BRE202500163` por `6` itens em situações abertas em `Julho/2025`–`Agosto/2025`).
- **Grupo 4 (`52` equipes — `100%` de aderência nos cálculos, `TMAE = R$ -121.098,32`):**
  - `9` equipes com TMAE positivo (**`R$ +71.384,45`**) pela ativação do `IEQQET` e atualização de `IEQDES`; `3` equipes com TMAE negativo (**`R$ -192.482,77`**), `100%` causados por solicitações concluídas sem `dh_efetiva` (`142` registros / `131` solicitações distintas em `6` equipes).
- **Ação principal de redução de descontos no `03034/2023`:** o preenchimento de `dh_efetiva` nas **`165` solicitações distintas** compartilhadas entre G2, G3 e G4 atua diretamente sobre **`R$ -605.678,34`** em descontos simulados.

### 3.3. Artefatos Produzidos (`03034/2023`)

- Relatório consolidado: `03034_2023/RELATORIO.md`.
- Scripts DML validados: `01_insere_situacoes_servico_contratado.sql` (`110` registros em `gcttb192`), `02_insere_situacoes_servico_entregues.sql` (`110` registros em `gcttb191`) e `03_corrige_configuracao_indicador.sql` (`ic_aplica_indicador = 'S'` no Grupo 3).

---

## 4. Contrato `03438/2023` (`nu_contrato = 859` — SPREAD)

### 4.1. O Que Foi Solicitado e Evidenciado

1. **Cenário 2 (`README.md`) e Anexo `imagem (36).png` — Estoque do Serviço não aplicado (`BRE202300169`, Grupo 2):**
   - O print `imagem (36).png` (`Relatório de Indicadores` de `26/11/2026`, contrato `03438/2023 - SPREAD - 3438/2023 AGIL`) mostra o campo **`Estoque do Serviço – Vr. Média`** em branco (`-`) nas competências `Setembro/2026`, `Outubro/2026` e `Novembro/2026`, resultando em `Desempenho da Equipe = 0,83` (`FNS = 1,00` em `Setembro/2026`, `R$ 95.149,40`; e `FNS = 0,90` em `Outubro/2026` e `Novembro/2026`, `R$ 85.634,46`).
2. **Cenário 3 (`README.md`) — Devolução após aplicação dos indicadores (`RJE202300020`, Grupo 1):**
   - Relato de devolução de **`R$ 471.690,69`** por meio do **`TMAE012392`** após a aplicação/reprocessamento dos indicadores.

### 4.2. Diagnóstico Técnico Preliminar (`TODO.md`)

- **Causa raiz do Cenário 2 (`BRE202300169`):** o contrato `03438/2023` possui **`0` registros** em `gcttb192_servico_contratado` e `gcttb191_servico_entregue` em todos os `5` grupos com `IEQQET` configurado (`63`, `64`, `65`, `87` e `97`), fazendo o indicador retornar `NULL` (`-`).
- **Causa raiz do Cenário 3 (`RJE202300020` / `TMAE012392`):** o `TMAE012392` (`nu_ajuste = 652083`, executado em `18/11/2026`) ocorreu no lote `652xxx` sob o defeito já corrigido em `gctfn345_aplicar_indicador_ajuste`. Embora `gcttb172` tenha gravado corretamente `vr_faixa_fns` (`0,70` a `1,18`), o fator FNS não foi multiplicado sobre nenhum dos `40` termos fictícios (`vr_financeiro_termo == vr_financeiro_termo_original` em todas as faturas de `Setembro/2023` a `Outubro/2026`), devolvendo todos os descontos acumulados de `Março/2024` a `Outubro/2026` (além de `TMAE012405 = R$ +18.820,57` em `23/11/2026`).
- **Achado adicional no `03438/2023`:** no Grupo 3 (`nu_tipo_grupo = 64`, `34` equipes), o `IEQDEP (21)` está cadastrado com `ic_aplica_indicador = 'N'` em `gcttb115_grupo_indicador`.
- **Status:** pendente definição do gestor quanto à inclusão do contrato `03438/2023` (`213` equipes ativas/encerradas) no escopo de carga de `gcttb192`/`gcttb191`, correção de `ic_aplica_indicador` do Grupo 3 e reprocessamento das equipes afetadas pelo lote `652xxx`.

---

## 5. Alterações de Rotinas de Banco e Pendências Transversais

### 5.1. Funções SQL Alteradas (`./src`)

- **`gctfn342_indicador_desempenho_ajuste`** e **`gctfn345_aplicar_indicador_ajuste`:** correção da gravação de `IEQDEP` (inclusive quando igual a `0,00` ou `NULL` sem componentes na janela) e restabelecimento da aplicação do fator FNS sobre os termos fictícios no ajuste (elimina o defeito do lote `652xxx` observado nos Cenários 3 e no G1 do `03034/2023`).
- **`gctfn337_indicador_estoque_ajuste`** e **`gctfn308_indicador_estoque`:** inclusão do filtro por `gct.gcttb191_servico_entregue` no numerador (`qtTotalEntregaNoPeriodo`), em simetria ao filtro por `gct.gcttb192_servico_contratado` no denominador (`qtTotalContratados`).

### 5.2. Pendências Antes da Publicação em Produção (`TODO.md`)

1. **Saneamento de `gcttb191_servico_entregue` e `gcttb192_servico_contratado` nos demais contratos com `IEQQET` (`19`):** `11` contratos já possuem `gcttb192` populada mas estão com `gcttb191 = 0` (sem essa carga, o numerador do `IEQQET` zeraria após a subida de `gctfn308`/`gctfn337`), e outros `25` contratos estão com ambas as tabelas vazias.
2. **Verificação da regra de `ic_aplica_indicador = 'S'` em `gcttb115_grupo_indicador`:** levantados `10` pares contrato/grupo sem nenhum indicador habilitado para aplicação financeira (incluindo Grupo 3 de `03034/2023`, `04012/2025` e `03438/2023`).
3. **Consolidação dos scripts DML definitivos** no padrão CEPTI (`template_padrao_cepti_dml.sql`) após aprovação negocial das parametrizações por contrato.
