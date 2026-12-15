# Relatório de Análise de Indicadores e Descontos — Contrato 04012/2025

**Demanda:** `STRY00146860` — Análise de indicadores e descontos do contrato `04012/2025`  
**Escopo analisado:** 15 equipes do Grupo 1, 17 equipes do Grupo 2, 5 equipes do Grupo 3 e 7 equipes do Grupo 4 do contrato `04012/2025`, com base nas simulações de ajuste validadas.  
**Data:** 06/12/2026

---

## 1. Sumário Executivo

O ajuste consolidado das 15 equipes do Grupo 1 gerou **R$ -3.420.664,41** em termos de ajuste (`TMAE`), correspondendo a uma **redução líquida de 29,75%** sobre o total já pago no período (**R$ 11.497.843,69**).

A verificação direta dos registros de faturamento confirmou que **100,00% desse valor decorre exclusivamente da aplicação do Fator de Nível de Serviço (FNS)** — não há divergência no valor-base dos termos (valor previsto, acréscimos ou descontos por alocação de profissionais) em nenhuma das 15 equipes:

- **Total pago originalmente (sem desconto de FNS):** `R$ 11.497.843,69`
- **Total recalculado após aplicação do FNS:** `R$ 8.077.179,28`
- **Descontos brutos de FNS (128 faturas com `FNS < 1,00`):** `R$ -3.496.482,96`
- **Bônus brutos de FNS (11 faturas com `FNS > 1,00`):** `R$ +75.818,55`
- **Saldo líquido (Total de TMAE):** **`R$ -3.420.664,41`**

O volume dos descontos decorre da combinação de **um efeito retroativo acumulado** (meses faturados sem aplicação de FNS devido ao defeito anterior no cálculo mensal) com **lacunas na contagem de Pontos de Função (PF)** e **fatores operacionais e de parametrização** no cálculo da produtividade (`IEQPR`).

Cinco equipes concentram **79,3% (`R$ -2.712.093,94`)** do total de desconto:
1. `SPE202500051`: **R$ -896.859,82** (`-47,8%` do pago)
2. `BRE202500162`: **R$ -541.759,48** (`-33,9%` do pago)
3. `BRE202500164`: **R$ -516.945,25** (`-42,4%` do pago)
4. `BRE202500156`: **R$ -442.954,75** (`-48,5%` do pago)
5. `SPE202500020`: **R$ -313.574,64** (`-34,4%` do pago)

---

## 2. Principais Fatores dos Valores de Desconto

### 2.1. Fator Principal — Contagem e Registro de Pontos de Função (PF)

A fórmula contratual do `IEQPR` estabelece **0,53333 PF por profissional por dia útil** (PF entregue dividido pela quantidade de profissionais, pelos dias úteis trabalhados e pelo fator `0,53333`). No conjunto das 15 equipes (157 ciclos elegíveis), o total contabilizado foi de **2.448,58 PF** frente a uma meta esperada de **6.096,50 PF** — um atingimento global de **40,2% da meta**.

Foram identificados **quatro fatores ligados diretamente à contagem de PF**:

#### a) 36,1% das solicitações que compõem FNS estão com `PF = 0,00`
- Das **535 solicitações** de `Manutenção Evolutiva` (que compõem o cálculo do FNS) vinculadas aos 157 ciclos elegíveis:
  - **193 solicitações (36,1%)** estão registradas com `0,00 PF` (sem tamanho de serviço contabilizado, sem ordem de serviço, sem demanda e sem pontos de história informados).
  - **177 dessas 193 (91,7%) já estão entregues/concluídas** na ferramenta de origem (`86 Implantado`, `51 Aceito`, `27 Concluído`, `13 Pronto`) — ou seja, houve entrega efetiva pela equipe, mas sem registro de tamanho em PF no SIGCT.
  - Considerando o total de solicitações cadastradas para as 15 equipes do Grupo 1 que compõem o FNS, a taxa sem PF registrado é de **38,8%** (`245` de `632`).
  - Quanto à forma de vinculação das 193 solicitações zeradas: **133 (68,9%)** entraram por vinculação automática e **60 (31,1%)** por vinculação manual.
  - Além disso, **53 das 193** solicitações zeradas classificadas como `Manutenção Evolutiva` no SIGCT possuem, na ferramenta de origem, tipos normalmente não contados em PF evolutivo: `Serviço Técnico Especializado` (`26`), `Manutenção Adaptativa` (`25`) e `Defeito` (`2`).

#### b) 28 ciclos regulares tiveram `IEQPR = 0,00` apesar de entregarem solicitações Evolutivas
- Dos **157 ciclos** elegíveis do Grupo 1, **33 ciclos (21,0%)** resultaram em **`IEQPR = 0,00`**:
  - Apenas **4** são Sprints Fracassadas (`BRE202500162` ciclo `13`; `SPE202500036` ciclos `5`, `7` e `19`).
  - Apenas **1** é um ciclo regular sem nenhuma solicitação vinculada (`BRE202500164` ciclo `32`).
  - **28 ciclos (84,8% dos ciclos zerados)** são sprints regulares com solicitações de `Manutenção Evolutiva` entregues, porém **todas com `PF = 0,00`**.
- Exemplos representativos:
  - `SPE202500051`: **69 de 93** solicitações que compõem FNS (`74,2%`) com `PF = 0,00`; o ciclo `4` teve **22 solicitações** (`16` Evolutivas) e `PF = 0,00`; o ciclo `44` teve **24 solicitações** (`9` Evolutivas) e `PF = 0,00`.
  - `BRE202500164`: **15 de 31** solicitações que compõem FNS (`48,4%`) com `PF = 0,00`; **6 ciclos regulares** zerados (`3`, `4`, `6`, `27`, `29` e `30`).
  - `SPE202500039`: **8 ciclos** no mesmo faturamento (Agosto/2026, ciclos `16` a `22` e `24`), todos com `PF = 0,00`.

#### c) Volume reduzido de PF nas solicitações contadas (`PF > 0`)
- Entre as **342 solicitações** com `PF > 0`:
  - `48` têm entre `0,05` e `2,00 PF`;
  - `213` têm entre `2,01` e `5,00 PF` (**76,3%** das positivas têm `≤ 5 PF`);
  - Média geral das 535 solicitações que compõem FNS = **4,58 PF** (média apenas entre positivas = `7,16 PF`).
- Em **109 de 157 ciclos (69,4%)**, o `IEQPR` ficou **abaixo de 0,50** (`33` zerados + `76` entre `0,01` e `0,49`); `29` ciclos (`18,5%`) atingiram `IEQPR ≥ 1,00`.

#### d) Parametrização de serviços do contrato não inclui outros 6 tipos de serviço no FNS
No cadastro de serviços do **Grupo 1** do contrato `04012/2025`:

| Tipo de Serviço | Compõe FNS (`04012/2025` — Grupo 1) |
|---|:---:|
| Manutenção Evolutiva | **Sim** |
| Desenvolvimento de Novo Sistema | Não |
| Manutenção Adaptativa | Não |
| Manutenção Perfectiva | Não |
| Manutenção Corretiva | Não |
| Documentação de Sistemas | Não |
| Migração | Não |

- No contrato `04012/2025`, **somente `Manutenção Evolutiva`** está parametrizada para compor o FNS. Todos os demais serviços estão configurados para não compor.
- Em sprints mistas (que entregam tanto `Manutenção Evolutiva` quanto outros serviços), **106 solicitações** de serviços fora do FNS (`49 Perfectiva`, `31 Corretiva`, `24 Adaptativa`, `1 Novo Sistema`, `1 Documentação`) — somando **`115,68 PF` já contados** (ex.: `47,16 PF` na `SPE202500026`, `25,99 PF` na `SPE202500045`, `18,00 PF` na `SPE202500049`, `8,53 PF` na `SPE202500051`) — **não entram no total de PF entregue**, enquanto **100% da capacidade da equipe (profissionais × dias úteis) compõe a meta do `IEQPR`**.
- Na `SPE202500051`, por exemplo, `56` de `149` solicitações (`37,6%`) nos ciclos elegíveis eram de serviços fora do FNS (além de outros `24` ciclos inteiros dedicados exclusivamente a Corretiva/Perfectiva).

---

### 2.2. Efeito Retroativo de ~12 a 14 Meses Pagos Sem FNS

- Por causa do defeito original no faturamento mensal (a rotina não contemplava contratos com distribuição de profissionais por perfil, interrompendo o cálculo), os pagamentos mensais das 15 equipes ocorreram **sem desconto efetivo de FNS** durante todo o período (Setembro/2025 a Outubro/2026).
- Ao executar o ajuste retroativo, o sistema concentra em um único `TMAE` a diferença acumulada de **10 a 14 faturas mensais** por equipe.
- Nas **163 faturas** com `IEQDEP` calculado:
  - **128 faturas (78,5%)** sofreram desconto (`FNS < 1,00`), sendo **60 faturas (36,8%)** nas duas faixas inferiores (`18` em `FNS = 0,40` e `42` em `FNS = 0,50`);
  - **24 faturas (14,7%)** ficaram neutras (`FNS = 1,00`);
  - **11 faturas (6,7%)** receberam bônus (`2` em `1,09` e `9` em `1,18`).

---

### 2.3. Ausência de Avaliação do `IEQNP` (Peso 3) Aumenta o Peso Efetivo do `IEQPR`

- No contrato `04012/2025`, o indicador `IEQNP` (`Qualidade de Produto`, peso `3`) está parametrizado sem avaliação por nota nem por questionário (`0` avaliações registradas em todo o contrato).
- Sem o `IEQNP`, o `IEQDEP` é ponderado sobre **peso `7`** (`IEQVA` peso 3 + `IEQPR` peso 4) em vez de **peso `10`**, elevando o peso efetivo da Produtividade (`IEQPR`) de **40,0% para 57,14%**.
- **Efeito nas faixas inferiores:** quando uma equipe tira nota `8,0` em Valor Agregado (`IEQVA = 0,80`) e fica com `IEQPR = 0,00`:
  - **Cenário atual (sem `IEQNP`):** `IEQDEP = (0,80 × 3 + 0 × 4) / 7 = 0,34286` → enquadrado em `0,34` na tabela de faixas → resulta na **faixa mínima (`FNS = 0,40`, desconto de 60%)** — situação ocorrida em **8 faturas** exatamente nessa fronteira (`0,34` a `0,3499`).
  - **Se houvesse `IEQNP = 0,80` (peso 3):** `IEQDEP = (0,80 × 3 + 0,80 × 3 + 0 × 4) / 10 = 0,48000` → **`FNS = 0,60` (desconto de 40%)** — redução de **20 pontos percentuais** no desconto da fatura.

---

### 2.4. Múltiplas Sprints Paralelas no Mesmo Período Aumentam a Meta Considerada

A fórmula de `IEQPR` avalia cada ciclo individualmente dividindo o PF entregue na sprint pela capacidade da equipe no período (`profissionais × dias úteis do ciclo`). Quando uma equipe cria **várias sprints simultâneas cobrindo exatamente as mesmas datas** dentro da mesma fatura, **a capacidade total da equipe é considerada integralmente em cada uma das sprints**, distribuindo o PF entre ciclos e reduzindo a produtividade média:

- **`BRE202500152` (faturamento de Março/2026):** **5 sprints** com o mesmo período exato (`21/02/2026` a `20/03/2026`, ciclos `7`, `10`, `11`, `12` e `13`). Somadas, entregaram **73,16 PF** (acima da meta mensal de ~43 PF para 4 profissionais em 20 dias úteis). Porém, ao serem divididas em 5 ciclos (`53,66`, `4,00`, `4,00`, `3,50` e `8,00 PF`), os 4 ciclos menores receberam `IEQPR` entre `0,082` e `0,188`, levando a média do mês para **`0,2590`** (`FNS = 0,70` por 3 meses consecutivos). Em uma única sprint consolidada, o `IEQPR` teria atingido o teto de `1,27`.
- **`SPE202500039` (faturamento de Agosto/2026):** **8 sprints** paralelas com o mesmo período exato (`21/07/2026` a `20/08/2026`, ciclos `16` a `22` e `24`), cada uma com 1 solicitação de `PF = 0,00`, reduzindo a média da janela de 3 meses para `FNS = 0,50` e `0,40`.
- **`BRE202500162` (faturamento de Março/2026):** **3 sprints** no mesmo período (`21/02/2026` a `20/03/2026`, ciclos `10`, `13` e `14`), com `IEQPR` médio de `0,0417`.
- Ocorrências de 2 sprints simultâneas na mesma fatura também apareceram em `BRE202500164`, `SPE202500020`, `SPE202500026` e `SPE202500036`.

---

### 2.5. Equipes Maiores com Baixo Volume de PF e Durações Estendidas de Sprints

- As 3 equipes com maior alocação de profissionais respondem por **57,2% (`R$ -1.955.564,55`)** do desconto total, pois a capacidade considerada (`profissionais × dias úteis`) gera uma meta mensal proporcionalmente alta que não foi acompanhada pelo registro de PF:
  - `SPE202500051`: média de **`8,43` profissionais/ciclo** (até 9 profissionais), meta de `1.185,59 PF`, com `57,77 PF` registrados (**4,9%**).
  - `BRE202500162`: média de **`5,70` profissionais/ciclo**, meta de `885,86 PF`, com `351,91 PF` registrados (**39,7%**).
  - `BRE202500164`: média de **`4,26` profissionais/ciclo** (e média de `34,7` dias úteis/ciclo), meta de `907,19 PF`, com `125,33 PF` registrados (**13,8%**).
- **Sprints com duração estendida** (aumentando a meta de dias úteis do ciclo):
  - `BRE202500164` ciclo `27`: **`211` dias úteis** (`21/04/2025` a `20/02/2026`), `PF = 0,00`.
  - `SPE202500051` ciclo `13`: **`41` dias úteis** (`21/12/2025` a `20/02/2026`), `IEQPR = 0,0103`.

---

### 2.6. Propagação pela Janela Móvel de 3 Meses

Como o `IEQDEP` pondera a média dos ciclos dos últimos **3 faturamentos**, um único mês com `PF = 0`, Sprint Fracassada ou lote de sprints paralelas reduz o `IEQDEP` e reflete em desconto em **até 3 faturas consecutivas** (efeito mantido quando o mês seguinte não possui sprints fechadas, preservando o histórico na janela).

---

## 3. Quadro Comparativo por Equipe (PF × Produtividade × Desconto Financeiro)

| Equipe | Pago Original | TMAE (100% FNS) | % Desc. | Prof. Méd. | Ciclos (`IEQPR = 0`) | Sol. FNS (`PF = 0`) | Sol. Fora FNS (PF desc.) | PF Entregue | PF Meta (100%) | % Meta PF | `IEQPR` Méd. |
|---|---:|---:|---:|---:|:---:|:---:|:---:|---:|---:|---:|---:|
| `SPE202500051` | R$ 1.876.838,50 | **R$ -896.859,82** | -47,8% | 8,43 | 12 (4) | 93 (**69**) | 56 (8,53) | 57,77 | 1.185,59 | **4,9%** | 0,0491 |
| `BRE202500162` | R$ 1.597.827,36 | **R$ -541.759,48** | -33,9% | 5,70 | 14 (3) | 39 (9) | 3 (0,00) | 351,91 | 885,86 | **39,7%** | 0,2539 |
| `BRE202500164` | R$ 1.220.313,04 | **R$ -516.945,25** | -42,4% | 4,26 | 13 (**7**) | 31 (**15**) | 2 (0,00) | 125,33 | 907,19 | **13,8%** | 0,1229 |
| `BRE202500156` | R$ 913.693,32 | **R$ -442.954,75** | -48,5% | 2,90 | 10 (1) | 16 (5) | 1 (4,00) | 56,76 | 321,06 | **17,7%** | 0,1454 |
| `SPE202500020` | R$ 911.726,55 | **R$ -313.574,64** | -34,4% | 3,00 | 14 (2) | 40 (**14**) | 2 (4,00) | 123,38 | 411,20 | **30,0%** | 0,2757 |
| `SPE202500036` | R$ 756.582,15 | **R$ -239.256,07** | -31,6% | 3,68 | 16 (**5**) | 34 (4) | 4 (0,00) | 133,00 | 440,00 | **30,2%** | 0,3540 |
| `BRE202500152` | R$ 1.120.558,67 | **R$ -136.247,42** | -12,2% | 3,93 | 16 (0) | 59 (9) | 0 (0,00) | 569,26 | 683,73 | **83,3%** | 0,5654 |
| `SPE202500026` | R$ 1.180.941,44 | **R$ -114.568,33** | -9,7% | 3,84 | 14 (1) | 59 (16) | 21 (**47,16**) | 494,13 | 515,73 | **95,8%** | 0,6567 |
| `SPE202500039` | R$ 456.452,34 | **R$ -87.246,39** | -19,1% | 1,98 | 16 (**9**) | 64 (**21**) | 4 (8,00) | 172,00 | 371,73 | **46,3%** | 0,3734 |
| `SPE202500049` | R$ 339.918,53 | **R$ -45.656,94** | -13,4% | 1,33 | 6 (0) | 31 (**15**) | 3 (18,00) | 60,17 | 89,07 | **67,6%** | 0,7342 |
| `BRE202500154` | R$ 290.943,09 | **R$ -41.085,54** | -14,1% | 1,00 | 8 (0) | 17 (0) | 0 (0,00) | 67,00 | 87,47 | **76,6%** | 0,5262 |
| `SPE202500058` | R$ 254.045,91 | **R$ -29.884,29** | -11,8% | 1,00 | 8 (1) | 16 (6) | 0 (0,00) | 102,52 | 88,00 | **116,5%** | 0,7809 |
| `SPE202500045` | R$ 217.024,73 | **R$ -26.603,56** | -12,3% | 1,00 | 9 (0) | 32 (10) | 10 (**25,99**) | 75,35 | 99,20 | **76,0%** | 0,6715 |
| `SPE202500040` | R$ 1.061,42 | **R$ 0,00** | 0,0% | — | 0 (0) | 0 (0) | 0 (0,00) | 0,00 | 0,00 | — | — |
| `SPE202500041` | R$ 359.916,64 | **R$ +11.978,09** | +3,3% | 1,00 | 1 (0) | 4 (0) | 0 (0,00) | 60,00 | 10,67 | **562,5%** | 1,2700 |
| **TOTAL** | **R$ 11.497.843,69** | **R$ -3.420.664,41** | **-29,75%** | — | **157 (33)** | **535 (193)** | **106 (115,68)** | **2.448,58** | **6.096,50** | **40,2%** | — |

---

## 4. Pontos de Ação e Verificação Negocial Recomendados

Antes de efetivar os ajustes em produção, recomenda-se submeter à área gestora do contrato `04012/2025` os 4 pontos abaixo — pois **os descontos refletem dados e cadastros atuais do contrato**, e não erro aritmético da rotina de cálculo corrigida:

1. **Saneamento das 193 solicitações de `Manutenção Evolutiva` com `PF = 0,00`:**
   - Maior concentração em `SPE202500051` (`69` itens zerados), `SPE202500039` (`21`), `SPE202500026` (`16`), `BRE202500164` (`15`), `SPE202500049` (`15`) e `SPE202500020` (`14`).
   - Verificar se houve atraso ou pendência na contagem de PF das entregas já marcadas como `Implantado`/`Aceito`/`Concluído` (`177` itens) ou se itens de `Serviço Técnico Especializado`/`Adaptativa`/`Defeito` (`53` itens) deveriam constar sob outra classificação em vez de `Manutenção Evolutiva`.
2. **Revisão da parametrização dos serviços do contrato `04012/2025` (Grupo 1):**
   - Confirmar contratualmente se apenas `Manutenção Evolutiva` deve compor o cálculo do FNS ou se os demais serviços (`Desenvolvimento de Novo Sistema`, `Manutenção Adaptativa`, `Perfectiva`, `Corretiva`, `Documentação` e `Migração`) também devem compor o indicador.
3. **Confirmação contratual sobre o `IEQNP` (Qualidade de Produto):**
   - Confirmar se o contrato `04012/2025` não prevê avaliação de `IEQNP` (o que eleva o peso efetivo do `IEQPR` para `57,14%` no `IEQDEP` e enquadra ciclos com `IEQPR = 0` e `IEQVA = 0,80` na faixa `0,40`).
4. **Revisão operacional de sprints paralelas e com duração estendida:**
   - Revisar a abertura de múltiplas sprints simultâneas na mesma fatura (`BRE202500152` com 5 sprints em Março/2026; `SPE202500039` com 8 sprints em Agosto/2026; `BRE202500162` com 3 sprints em Março/2026) e sprints com período de `211` dias úteis (`BRE202500164` ciclo `27`) e `41` dias úteis (`SPE202500051` ciclo `13`).

---

## 5. Inconsistências de Dados e Parametrização — Grupo 2 (17 Equipes)

Na validação reprocessada das **17 equipes do Grupo 2** do contrato `04012/2025` (ajustes `653728` a `653744`, executados após a reversão de `gctfn308`, `gctfn337` e `02_insere_situacoes_servico_entregues.sql`), os indicadores `IEQQL` (`193/193`), `IEQQPZ` (`193/193`) e `IEQDEP` (`23/23`) e os valores financeiros permaneceram inalterados em relação à apuração anterior (`10` equipes sem alertas de dados e `7` equipes com alerta de solicitações sem data efetiva de entrega), totalizando **`R$ -371.589,17`** em termos de ajuste (`TMAE`):

| Equipe | Ajuste | Termo | `TMAE` | Status | Observação |
|---|---:|---|---:|:---:|---|
| `SPE202500015` | `653735` | `TMAE000382` | **R$ -105.371,56** | ALERTA | `3` solicitações sem data efetiva de entrega |
| `SPE202500030` | `653738` | `TMAE000385` | **R$ -65.969,48** | ALERTA | `1` solicitação sem data efetiva de entrega |
| `BRE202500157` | `653730` | `TMAE000380` | **R$ -55.406,64** | ALERTA | `3` solicitações sem data efetiva de entrega |
| `SPE202500032` | `653739` | `TMAE000386` | **R$ -47.342,19** | ALERTA | `1` solicitação sem data efetiva de entrega |
| `SPE202500027` | `653736` | `TMAE000383` | **R$ -46.749,36** | ALERTA | `2` solicitações sem data efetiva de entrega |
| `SPE202500029` | `653737` | `TMAE000384` | **R$ -32.236,07** | ALERTA | `2` solicitações sem data efetiva de entrega |
| `SPE202500052` | `653743` | `TMAE000387` | **R$ -24.107,16** | ALERTA | `1` solicitação sem data efetiva de entrega |
| `SPE202500014` | `653734` | `TMAE000381` | **R$ +5.593,28** | OK | Sem alertas de dados |
| Demais `9` equipes (`TMAE = R$ 0,00`) | `653728`–`653744` | — | **R$ 0,00** | OK | `BRE202500153`, `BRE202500155`, `BRE202500158`, `BRE202500159`, `BRE202500166`, `SPE202500042`, `SPE202500044`, `SPE202500046`, `SPE202500073` |
| **TOTAL (17)** | — | — | **R$ -371.589,17** | **10 OK / 7 AL** | Reprocessado sem variação financeira |

Os achados de dados e parametrização do Grupo 2 estão detalhados nas subseções abaixo.

### 5.1. Solicitações Concluídas Sem Data Efetiva de Entrega (`13` de `24` itens do FNS)

Das **24 solicitações** elegíveis ao cálculo do FNS em todo o Grupo 2, **13 solicitações (`54,2%`)** — distribuídas em **7 equipes** — constam na situação **`Concluído`** e possuem **data de resolução** preenchida (entre Julho/2026 e Agosto/2026), mas estão **sem data efetiva de entrega** no sistema (12 delas tiveram atualização em `12/11/2026` e 1 em `30/10/2026`):

| Equipe | Qtd. Itens | Solicitações Afetadas | Data Prevista | Data de Resolução | Faturas Impactadas (`IEQDEP = 0,00`) | Valor-Base das Faturas | Desconto Potencial (`FNS = 0,40`) |
|---|:---:|---|:---:|:---:|:---:|---:|---:|
| `BRE202500157` | 3 | `STRY00024717`, `STRY00024808`, `STRY00056527` | 08/07 a 31/07/2026 | 11/08 a 27/08/2026 | Julho/2026, Agosto/2026 | R$ 173.145,76 | **R$ -103.887,46** |
| `SPE202500015` | 3 | `STRY00024012`, `STRY00073186`, `STRY00075342` | 08/07 a 14/08/2026 | 28/07 a 17/08/2026 | Julho/2026, Agosto/2026, Setembro/2026 | R$ 175.619,27 | **R$ -105.371,56** |
| `SPE202500027` | 2 | `STRY00043158`, `STRY00044722` | 22/07 a 23/07/2026 | 30/07 a 13/08/2026 | Agosto/2026, Setembro/2026 | R$ 77.915,59 | **R$ -46.749,35** |
| `SPE202500029` | 2 | `STRY00044179`, `STRY00044700` | 23/07/2026 | 30/07 a 05/08/2026 | Agosto/2026 | R$ 53.726,78 | **R$ -32.236,07** |
| `SPE202500030` | 1 | `STRY00027806` | 10/07/2026 | 26/08/2026 | Julho/2026 | R$ 64.929,66 | **R$ -38.957,80** |
| `SPE202500032` | 1 | `STRY00078898` | 17/08/2026 | 28/08/2026 | Agosto/2026, Setembro/2026 | R$ 78.903,65 | **R$ -47.342,19** |
| `SPE202500052` | 1 | `STRY00068965` | 11/08/2026 | 14/08/2026 | Agosto/2026, Setembro/2026 | R$ 80.357,19 | **R$ -48.214,31** |
| **TOTAL** | **13** | — | — | — | **13 faturas** | **R$ 704.597,90** | **R$ -422.758,74** |

- **Efeito nos indicadores:** sem data efetiva de entrega, essas solicitações deixam de ser contabilizadas nos indicadores de **Qualidade (`IEQQL`)** e **Prazo (`IEQQPZ`)** e são contadas como **não entregues** no indicador de **Estoque (`IEQQET = 0,00`)**, apesar de figurarem como serviços contratados.
- **Impacto financeiro:** com a correção da rotina de cálculo do `IEQDEP` (que anteriormente omitia a nota quando o resultado era `0,00`), essas 13 faturas passam a receber **`IEQDEP = 0,00` → `FNS = 0,40` (desconto de 60%)**, somando até **R$ -422.758,74** em descontos — além de refletir na janela móvel de 3 meses de faturas subsequentes (como já ocorre em `SPE202500030`, que sofreu desconto de **R$ -27.011,68** em Agosto/2026 e Setembro/2026 influenciado pelo `IEQQET = 0,00` de Julho/2026).
- **Histórico de alterações:** ajustes anteriores das equipes `BRE202500157` (`TMAE000238` de `R$ -48.480,81`) e `SPE202500052` (`TMAE000240` de `R$ -24.107,16`) haviam sido calculados quando essas entregas ainda possuíam data efetiva preenchida. A remoção da data efetiva nas cargas de `30/10/2026` e `12/11/2026` alterou o resultado do recálculo atual.

### 5.2. Parametrização de Serviços do Grupo 2 (`95,7%` Fora do FNS)

Das **559 solicitações** vinculadas às 17 equipes do Grupo 2 no contrato `04012/2025`, **24 (`4,3%`)** estão configuradas para compor o cálculo do FNS, enquanto **535 (`95,7%`)** não entram nos indicadores:

| Tipo de Serviço | Qtd. Solicitações (`04012/2025`) | Compõe FNS (`04012/2025` — Grupo 2) |
|---|---:|:---:|
| Serviço Técnico Especializado *(singular)* | **24** (4,3%) | **Sim** |
| Manutenção Corretiva | **277** (49,6%) | Não |
| Serviços Técnicos Especializados *(plural)* | **244** (43,6%) | Não |
| Pronto Atendimento | **11** (2,0%) | Não |
| Serviços de Suporte | **3** (0,5%) | Não |
| **TOTAL** | **559 (100%)** | — |

- Observa-se a existência simultânea de **`Serviço Técnico Especializado` (singular — Sim, 24 itens)** e **`Serviços Técnicos Especializados` (plural — Não, 244 itens)**, deixando fora do cálculo mais de **91%** dos serviços técnicos especializados das equipes de Grupo 2.
- Em decorrência dessa parametrização, **7 das 17 equipes** (`BRE202500155`, `BRE202500158`, `BRE202500159`, `SPE202500042`, `SPE202500044`, `SPE202500046` e `SPE202500073`) não tiveram **nenhum indicador de FNS calculado** em todo o período contratual.

### 5.3. Pontos de Ação e Verificação Negocial Recomendados (Grupo 2)

Antes de efetivar os ajustes do Grupo 2 em produção, recomenda-se submeter à área gestora do contrato `04012/2025` os 2 pontos abaixo:

1. **Saneamento da data efetiva de entrega nas 13 solicitações `Concluído`:**
   - Restabelecer ou corrigir a data efetiva de entrega nas 13 solicitações listadas na seção 5.1 (`BRE202500157`, `SPE202500015`, `SPE202500027`, `SPE202500029`, `SPE202500030`, `SPE202500032` e `SPE202500052`), verificando a causa da ausência dessas datas após as atualizações de `30/10/2026` e `12/11/2026`, para evitar descontos de até **R$ -422.758,74** (`FNS = 0,40`) após a correção da rotina de cálculo.
2. **Revisão da parametrização de serviços do Grupo 2 no contrato `04012/2025`:**
   - Confirmar contratualmente se `Serviços Técnicos Especializados` *(plural, 244 itens)*, `Manutenção Corretiva` *(277 itens)*, `Pronto Atendimento` *(11 itens)* e `Serviços de Suporte` *(3 itens)* devem compor o cálculo do FNS ou se apenas `Serviço Técnico Especializado` *(singular, 24 itens)* deve ser avaliado.

---

## 6. Inconsistências de Dados e Parametrização — Grupo 3 (5 Equipes)

Na validação das **5 equipes do Grupo 3** (`BRE202500160`, `SPE202500016`, `SPE202500048`, `SPE202500050` e `SPE202500053`) do contrato `04012/2025` (indicadores de Qualidade `IEQQL`, Prazo `IEQQPZ`, Estoque `IEQQET` e Desempenho `IEQDEP`), as 66 faturas habilitadas ao FNS (de Setembro/2025 a Outubro/2026, somando **R$ 3.209.300,92** em termos fictícios no período habilitado e **R$ 3.334.457,59** no total pago do contrato) resultaram em **`TMAE = R$ 0,00`** em todas as equipes, sem nenhum indicador calculado. Esse resultado decorre de **duas parametrizações vigentes do Grupo 3**, acompanhadas de **um ponto de dados** relevante caso o cálculo do FNS passe a ser ativado.

### 6.1. Nenhum Serviço Parametrizado para Compor o FNS (`100%` Fora do FNS)

No contrato `04012/2025`, todos os **10 tipos de serviço** vinculados ao Grupo 3 estão parametrizados para **não compor** o cálculo do FNS, incluindo os 6 serviços típicos de testes e qualidade:

| Tipo de Serviço | Qtd. Solicitações (`04012/2025`) | Compõe FNS (`04012/2025` — Grupo 3) |
|---|---:|:---:|
| Testes Eventuais | **487** (78,9%) | Não |
| Teste Pós Integração | **65** (10,5%) | Não |
| Apoio a Homologação | **2** (0,3%) | Não |
| Geração de Indicadores | 0 (0,0%) | Não |
| Manutenção da Biblioteca de Testes | 0 (0,0%) | Não |
| Verificação de Compatibilidade | 0 (0,0%) | Não |
| Manutenção Evolutiva | 55 (8,9%) | Não |
| Serviço Técnico Especializado | 6 (1,0%) | Não |
| Manutenção Adaptativa | 2 (0,3%) | Não |
| Desenvolvimento de Novos Sistemas | 0 (0,0%) | Não |
| **TOTAL** | **617 (100%)** | — |

- Das **617 solicitações** vinculadas às 5 equipes do Grupo 3, **554 (`89,8%`)** correspondem a serviços de testes (`Testes Eventuais`, `Teste Pós Integração` e `Apoio a Homologação`), porém **0** estão habilitadas para compor o FNS.
- Como consequência direta, nas 66 faturas habilitadas (`IEQQL`, `IEQQPZ` e `IEQQET` sem entregas/contratados elegíveis), o `IEQDEP` não é gravado em nenhuma fatura das 5 equipes.

### 6.2. Indicador `IEQDEP` Configurado Sem Aplicação Financeira no Grupo 3

- Na parametrização dos indicadores do Grupo 3 no contrato `04012/2025`, o indicador de Desempenho (`IEQDEP`) está cadastrado com **aplicação financeira desabilitada**, embora possua pesos (`IEQQL = 4,0`, `IEQQPZ = 4,0`, `IEQQET = 2,0`), janela móvel de `3` faturamentos e as 7 faixas de FNS (`0,40` a `1,00`) configuradas.
- Nos demais grupos do contrato `04012/2025` (Grupo 1, Grupo 2, Grupo 4 e Grupo 4-A), o `IEQDEP` está parametrizado com aplicação financeira habilitada.
- Com essa configuração, mesmo que os serviços de testes passem a compor o FNS e o `IEQDEP` seja calculado, as rotinas de faturamento mensal e de ajuste não aplicam o fator FNS sobre os valores financeiros dos termos enquanto a aplicação financeira do indicador permanecer desabilitada.

### 6.3. Dados da Amostra do Grupo 3 (Cenário Caso os Serviços Passem a Compor FNS)

A inspeção das **617 solicitações** da amostra das 5 equipes identificou o seguinte ponto de dados semelhante ao observado no Grupo 2, que afetaria os indicadores caso os serviços passem a compor o FNS:

| Equipe | Faturas Hab. | Valor-Base (Faturas Hab.) | Sol. Totais | Serviços de Teste | Com Data Efetiva | `Concluído` Sem Data Efetiva | Entregas em Atraso | Devoluções |
|---|:---:|---:|---:|---:|---:|---:|---:|---:|
| `BRE202500160` | 14 | R$ 1.092.308,44 | 185 | 167 | 173 | 9 | 59 | 10 |
| `SPE202500016` | 13 | R$ 419.427,04 | 36 | 32 | 33 | 2 | 3 | 2 |
| `SPE202500048` | 13 | R$ 1.060.888,63 | 230 | 215 | 216 | 14 | 104 | 157 |
| `SPE202500050` | 13 | R$ 430.093,97 | 132 | 107 | 127 | 5 | 48 | 42 |
| `SPE202500053` | 13 | R$ 206.582,84 | 34 | 33 | 29 | 5 | 6 | 5 |
| **TOTAL** | **66** | **R$ 3.209.300,92** | **617** | **554** | **578** | **35** | **220** | **216** |

- **Solicitações `Concluído` sem data efetiva de entrega:** **35 solicitações** na situação `Concluído` possuem **data de resolução** preenchida (entre Julho/2026 e Outubro/2026), mas estão sem data efetiva de entrega — sendo `22` de `Manutenção Evolutiva`, `6` de `Testes Eventuais`, `5` de `Serviço Técnico Especializado` e `2` de `Manutenção Adaptativa`.

### 6.4. Pontos de Ação e Verificação Negocial Recomendados (Grupo 3)

Antes de efetivar os ajustes do Grupo 3 em produção, recomenda-se submeter à área gestora do contrato `04012/2025` os 3 pontos abaixo:

1. **Confirmação contratual sobre os serviços que compõem o FNS no Grupo 3:**
   - Confirmar se os serviços de testes do Grupo 3 (`Testes Eventuais`, `Teste Pós Integração`, `Apoio a Homologação`, `Geração de Indicadores`, `Manutenção da Biblioteca de Testes` e `Verificação de Compatibilidade` — `554` solicitações na amostra) devem compor o cálculo do FNS ou se devem permanecer desabilitados no contrato `04012/2025`.
2. **Confirmação contratual sobre a aplicação financeira do `IEQDEP` no Grupo 3:**
   - Confirmar se o Grupo 3 no contrato `04012/2025` deve permanecer com a aplicação financeira desabilitada (sem repercussão financeira do FNS nos termos) ou se deve passar a aplicar o FNS sobre os pagamentos (como nos demais grupos do contrato `04012/2025`).
3. **Saneamento de datas efetivas de entrega (caso o FNS seja habilitado):**
   - Caso os serviços de testes passem a compor o FNS, verificar as **35 solicitações `Concluído`** sem data efetiva de entrega (`6` em `Testes Eventuais`, além de `29` nos demais serviços).

---

## 7. Inconsistências de Dados e Parametrização — Grupo 4 (7 Equipes)

Na validação das **7 equipes do Grupo 4** (`BRE202500161`, `BRE202500167`, `SPE202500017`, `SPE202500033`, `SPE202500037`, `SPE202500043` e `SPE202500054`) do contrato `04012/2025` (indicadores de Qualidade `IEQQL`, Prazo `IEQQPZ`, Estoque `IEQQET`, Desenvolvimento `IEQDES` e Desempenho `IEQDEP`), as **92 faturas habilitadas** ao FNS (de `Setembro/2025` a `Setembro/2026` nas equipes do sítio SP e até `Outubro/2026` na `BRE202500161`) resultaram em **`R$ -1.921.537,73`** em termos de ajuste (`TMAE`).

A verificação direta dos cadastros e dos registros de apuração confirmou que, em todas as 92 faturas, os indicadores próprios da equipe (`IEQQL`, `IEQQPZ` e `IEQQET`) não foram calculados (sem nota apurada), deixando o `IEQDEP` e o FNS **condicionados exclusivamente ao indicador `IEQDES`** (média do `IEQDEP` das equipes do Grupo 1).

### 7.1. Todos os 15 Serviços Parametrizados para Não Compor o FNS (`100%` Fora do FNS)

No contrato `04012/2025`, **todos os 15 tipos de serviço** cadastrados para o Grupo 4 estão configurados para **não compor** o cálculo do FNS:

| Tipo de Serviço | Qtd. Solicitações (`04012/2025`) | Compõe FNS (`04012/2025` — Grupo 4) |
|---|---:|:---:|
| Serviço de Análise de Negócio | **648** (77,2%) | Não |
| Apoio à Gestão de Projetos | **63** (7,5%) | Não |
| Manutenção Evolutiva | 51 (6,1%) | Não |
| Apoio a Arquitetura de Software | **47** (5,6%) | Não |
| Serviços de Scrum Master | **21** (2,5%) | Não |
| Manutenção Adaptativa | 5 (0,6%) | Não |
| Serviço Técnico Especializado | 2 (0,2%) | Não |
| Serviço de Análise de Banco de Dados | **1** (0,1%) | Não |
| Desenvolvimento de Novos Sistemas | 1 (0,1%) | Não |
| Serviço de Configuração de Mudança | 0 (0,0%) | Não |
| Serviço de Manutenção de Ambiente | 0 (0,0%) | Não |
| Serviço de Coach Ágil | 0 (0,0%) | Não |
| Serviço de Apoio ao Planejamento | 0 (0,0%) | Não |
| Serviço de Apoio à Experiência do Usuário | 0 (0,0%) | Não |
| Serviço de Apoio à Segurança | 0 (0,0%) | Não |
| **TOTAL** | **839 (100%)** | — |

- Das **839 solicitações** coletadas na amostra das 7 equipes, **780 (`93,0%`)** correspondem a serviços típicos do Grupo 4 (`Serviço de Análise de Negócio`, `Apoio à Gestão de Projetos`, `Apoio a Arquitetura de Software`, `Serviços de Scrum Master` e `Serviço de Análise de Banco de Dados`), porém **0** estão habilitadas para compor o FNS.
- Como o cálculo de `IEQQL`, `IEQQPZ` e `IEQQET` considera apenas solicitações de serviços habilitados para compor o FNS no cadastro do contrato, todas as **802 entregas efetivas** (com data efetiva de entrega preenchida) são desconsideradas — por exemplo, na `BRE202500161` em `Setembro/2025` (`21/08/2025` a `20/09/2025`), houve 5 entregas de `Serviço de Análise de Negócio` no prazo, mas a apuração contabilizou `0` entregues e não gerou nota para os indicadores.
- **Serviços de Scrum Master:** no contrato `04012/2025`, constam `21` solicitações desse serviço na amostra, que também devem ser contempladas em eventual habilitação dos serviços do Grupo 4.
- **Grupo 4-A (equipe `SPE202500056`):** apresenta a mesma condição no cadastro de serviços — seu único serviço vinculado (`Serviços Técnicos Especializados`) está configurado para não compor o FNS. Diferentemente do Grupo 4, o Grupo 4-A não possui o indicador `IEQDES` configurado (possui apenas `IEQQL`, `IEQQPZ`, `IEQQET` e `IEQDEP` com aplicação financeira habilitada).

### 7.2. `IEQDEP` Condicionado Exclusivamente ao `IEQDES` e Impacto Financeiro

Na parametrização do Grupo 4, os pesos configurados somam `10,0` (`IEQQL = 2,5`, `IEQQPZ = 2,5`, `IEQQET = 2,0` e `IEQDES = 3,0`), e o `IEQDEP` está com aplicação financeira habilitada (diferentemente do Grupo 3, em que está desabilitada).

- Sem apuração de `IEQQL`, `IEQQPZ` e `IEQQET` nas 92 faturas, o `IEQDES` (vinculado ao `IEQDEP` do Grupo 1 na competência do faturamento) passa a compor **100% do peso efetivo (`3,0 / 3,0`)** do `IEQDEP` das equipes do Grupo 4.
- Como todas as 92 faturas do período ficaram com `IEQDES` abaixo de `0,85`, **100% das faturas habilitadas receberam desconto de FNS**: `1` fatura em `0,40`, `7` em `0,50`, `28` em `0,60`, `35` em `0,70` e `21` em `0,80` — totalizando **`R$ -3.002.986,43`** em descontos brutos de FNS nas faturas habilitadas (`R$ 6.470.374,84` recalculados sobre `R$ 9.473.361,27` de valor-base) e **`R$ -1.921.537,73`** em `TMAE` (já descontados os valores pagos e ajustes anteriores):

| Equipe | Faturas Hab. | Valor-Base (Faturas Hab.) | Recalculado c/ FNS (Faturas Hab.) | Total Pago Acumulado | Total Recalculado (Geral) | Termo | `TMAE` |
|---|:---:|---:|---:|---:|---:|---|---:|
| `BRE202500161` | 14 | R$ 2.387.943,94 | R$ 1.623.974,69 | R$ 2.331.780,91 | R$ 1.855.484,15 | `TMAE000326` | **R$ -476.296,76** |
| `BRE202500167` | 13 | R$ 2.438.356,74 | R$ 1.678.710,85 | R$ 2.277.261,63 | R$ 1.794.697,28 | `TMAE000327` | **R$ -482.564,34** |
| `SPE202500017` | 13 | R$ 618.734,70 | R$ 415.141,51 | R$ 613.733,05 | R$ 469.988,37 | `TMAE000328` | **R$ -143.744,68** |
| `SPE202500033` | 13 | R$ 1.335.600,65 | R$ 908.144,70 | R$ 1.256.081,22 | R$ 975.800,83 | `TMAE000329` | **R$ -280.280,40** |
| `SPE202500037` | 13 | R$ 820.869,69 | R$ 568.046,25 | R$ 854.697,12 | R$ 689.067,71 | `TMAE000330` | **R$ -165.629,41** |
| `SPE202500043` | 13 | R$ 1.278.237,45 | R$ 870.032,34 | R$ 1.179.870,84 | R$ 925.151,66 | `TMAE000331` | **R$ -254.719,18** |
| `SPE202500054` | 13 | R$ 593.618,10 | R$ 406.324,50 | R$ 574.232,28 | R$ 455.929,33 | `TMAE000332` | **R$ -118.302,95** |
| **TOTAL (7)** | **92** | **R$ 9.473.361,27** | **R$ 6.470.374,84** | **R$ 9.087.657,04** | **R$ 7.166.119,31** | — | **R$ -1.921.537,73** |

- **Dependência da ordem de execução e competência `Outubro/2026` no `IEQDES`:** na fatura `6448` (`Outubro/2026`, `20/10/2026`) da `BRE202500161`, apenas **2 equipes do Grupo 1** (`BRE202500152` com `0,41920` e `SPE202500036` com `0,08571`) possuíam `IEQDEP` registrado nessa competência, resultando em `IEQDES = 0,25246` (`FNS = 0,40`). Não houve reflexo financeiro porque a `BRE202500161` teve encerramento em `14/09/2026` (valor-base `R$ 0,00` em `Outubro/2026`), mas o caso evidencia que o cálculo do Grupo 4 depende da conclusão prévia do processamento/ajuste de todas as equipes do Grupo 1 na competência avaliada.
- **Registro de ajuste anterior na competência `Setembro/2025` (corrigido):** antes da atualização das rotinas de apuração de indicadores, a consolidação por equipe ainda considerava um registro anterior da `SPE202500036` (ajuste `627588`, nota `0,00000`) na competência de `Setembro/2025` (`20/09/2025`). Após a correção para não gravar nota quando não há componentes na janela e a reexecução da `SPE202500036` (ajuste `653167`), o `IEQDES` de `Setembro/2025` passou a ser calculado sobre as 8 equipes válidas de Grupo 1 (`0,63902`, `FNS = 0,70`).

### 7.3. Dados da Amostra do Grupo 4 (Cenário Caso os Serviços Passem a Compor FNS)

A inspeção das **839 solicitações** da amostra das 7 equipes identificou o mesmo ponto de dados observado nos Grupos 2 e 3, que impactará `IEQQL`, `IEQQPZ` e `IEQQET` caso os serviços passem a compor o FNS:

| Equipe | Faturas Hab. | Sol. Totais | Serviços Típicos G4 | Com Data Efetiva | `Concluído` Sem Data Efetiva | Entregas em Atraso | Devoluções |
|---|:---:|---:|---:|---:|---:|---:|---:|
| `BRE202500161` | 14 | 50 | 38 | 46 | 4 | 17 | 4 |
| `BRE202500167` | 13 | 199 | 193 | 197 | 2 | 100 | 192 |
| `SPE202500017` | 13 | 163 | 152 | 150 | 6 | 15 | 2 |
| `SPE202500033` | 13 | 140 | 131 | 132 | 5 | 4 | 7 |
| `SPE202500037` | 13 | 75 | 75 | 71 | 0 | 60 | 0 |
| `SPE202500043` | 13 | 195 | 174 | 193 | 2 | 70 | 91 |
| `SPE202500054` | 13 | 17 | 17 | 13 | 4 | 4 | 4 |
| **TOTAL (7)** | **92** | **839** | **780** | **802** | **23** | **270** | **300** |

- **Solicitações `Concluído` sem data efetiva de entrega:** **23 solicitações** na situação `Concluído` possuem **data de resolução** preenchida (entre `Julho/2026` e `Outubro/2026`), mas estão sem data efetiva de entrega (`13` em `Manutenção Evolutiva`, `4` em `Serviço de Análise de Negócio`, `3` em `Apoio à Gestão de Projetos`, `1` em `Manutenção Adaptativa`, `1` em `Serviço Técnico Especializado` e `1` em `Desenvolvimento de Novos Sistemas`).

### 7.4. Pontos de Ação e Verificação Negocial Recomendados (Grupo 4)

Antes de efetivar os ajustes do Grupo 4 em produção, recomenda-se submeter à área gestora do contrato `04012/2025` os 4 pontos abaixo:

1. **Revisão da parametrização dos serviços do Grupo 4 no contrato `04012/2025`:**
   - Confirmar contratualmente quais dos 15 serviços do Grupo 4 devem compor o cálculo do FNS no contrato `04012/2025` (incluindo `Serviços de Scrum Master`), para que `IEQQL`, `IEQQPZ` e `IEQQET` passem a ser considerados em conjunto com o `IEQDES`.
2. **Saneamento de datas efetivas de entrega (caso o FNS seja habilitado):**
   - Caso os serviços do Grupo 4 passem a compor o FNS, verificar as **23 solicitações `Concluído`** sem data efetiva de entrega (`7` delas em `Serviço de Análise de Negócio` e `Apoio à Gestão de Projetos`).
3. **Ordem de processamento entre Grupo 1 e Grupo 4 (`IEQDES`):**
   - Garantir que o faturamento/ajuste das equipes do Grupo 1 esteja concluído para todas as competências antes da execução dos ajustes do Grupo 4, evitando médias de `IEQDES` calculadas sobre amostras parciais do Grupo 1 (como ocorrido em `Outubro/2026`, com apenas 2 equipes de G1).
4. **Verificação do Grupo 4-A (equipe `SPE202500056`):**
   - Confirmar se a equipe `SPE202500056` integra o escopo de revisão contratual do `04012/2025`, uma vez que seu único serviço vinculado (`Serviços Técnicos Especializados`) também está configurado para não compor o FNS e o grupo não possui `IEQDES` configurado.

---

## 8. Síntese das Ações para Redução dos Descontos (Contrato 04012/2025)

A consolidação das análises dos quatro grupos — já incorporando o reprocessamento das `17` equipes do Grupo 2 (ajustes `653728` a `653744`, sem alteração nos valores financeiros) — indica que a maior parcela dos descontos apurados no contrato `04012/2025` — **`R$ -3.420.664,41`** no Grupo 1, **`R$ -1.921.537,73`** no Grupo 4 e **`R$ -371.589,17`** no Grupo 2 (com exposição de até **`R$ -422.758,74`** nas `13` faturas sem data efetiva) — concentra-se em lacunas de dados e parametrização cadastral passíveis de saneamento prévio à efetivação dos ajustes:

| Ação Recomendada | Grupos / Equipes Afetadas | Exposição / Desconto Associado | Efeito Esperado na Redução de Descontos |
|---|---|---:|---|
| **1. Saneamento das `193` solicitações de `Manutenção Evolutiva` com `PF = 0,00`** | Grupo 1 (`15` equipes; concentração em `SPE202500051`, `SPE202500039`, `SPE202500026`, `BRE202500164`, `SPE202500049` e `SPE202500020`) + reflexo indireto no Grupo 4 (`IEQDES`) | **Principal componente de `R$ -3.420.664,41`** (G1) e reflexo em **`R$ -1.921.537,73`** (G4) | Regularizar a contagem das `177` entregas já concluídas sem PF e reclassificar os `53` itens não evolutivos elimina grande parte dos `28` ciclos regulares zerados (`IEQPR = 0,00`), eleva o `IEQDEP` do Grupo 1 e, por consequência, eleva o `IEQDES` das `7` equipes do Grupo 4. |
| **2. Habilitação dos serviços típicos do Grupo 4 no cadastro do contrato** | Grupo 4 (`7` equipes — `780` de `839` solicitações, `93,0%`, incluindo `Serviços de Scrum Master`) | **Atuação direta sobre `R$ -1.921.537,73`** (`R$ -3.002.986,43` brutos) | Passa a contabilizar `IEQQL`, `IEQQPZ` e `IEQQET` (peso `7,0` de `10,0`) em conjunto com `IEQDES` (atualmente em `100%` do peso efetivo), retirando o grupo da dependência exclusiva do resultado do Grupo 1. |
| **3. Preenchimento da data efetiva de entrega nas `13` solicitações `Concluído` do Grupo 2** | Grupo 2 (`7` equipes: `BRE202500157`, `SPE202500015`, `SPE202500027`, `SPE202500029`, `SPE202500030`, `SPE202500032` e `SPE202500052`) | **Até `R$ -422.758,74`** (`13` faturas em `FNS = 0,40`, além de reflexo na janela móvel) | Restabelece a avaliação dessas entregas em `IEQQL`, `IEQQPZ` e `IEQQET`, evitando `IEQDEP = 0,00` (`FNS = 0,40`) após a correção da rotina. |
| **4. Revisão da parametrização de serviços do Grupo 1 e do Grupo 2** | Grupo 1 (`6` outros serviços fora do FNS, `106` itens / `115,68 PF` já contados); Grupo 2 (`535` itens / `95,7%` fora do FNS, incluindo `244` em `Serviços Técnicos Especializados`) | **Redução adicional no Grupo 1 e cobertura efetiva no Grupo 2** | Permite que entregas efetivas já contabilizadas entrem no cálculo do FNS em vez de comporem apenas a meta de capacidade da equipe. |
| **5. Revisão de sprints paralelas/estendidas e confirmação sobre `IEQNP` (Grupo 1)** | Grupo 1 (`BRE202500152`, `SPE202500039`, `BRE202500162`, `BRE202500164`, `SPE202500051`; `8` faturas na fronteira `0,34` em `FNS = 0,40`) | **Mitigação de quedas de `FNS` de até `20` p.p. por fatura** | Evita a multiplicação da meta de capacidade em sprints simultâneas no mesmo período e reavalia o impacto do peso efetivo do `IEQPR` (`57,14%` sem `IEQNP` contra `40,0%` com `IEQNP`). |
| **6. Saneamento de datas efetivas de entrega nos Grupos 3 e 4 (caso habilitados)** | Grupo 3 (`35` itens `Concluído`) e Grupo 4 (`23` itens `Concluído`) sem data efetiva de entrega | **Prevenção de descontos por ausência de data efetiva ao habilitar o FNS** | Evita que entregas já concluídas sejam contabilizadas como não entregues no `IEQQET` e deixem de compor `IEQQL` e `IEQQPZ`. |
