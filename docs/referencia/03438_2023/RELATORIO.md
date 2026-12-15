# Relatório de Análise de Indicadores e Ajustes — Contrato 03438/2023

**Demanda:** `STRY00146860` — Análise de indicadores e ajustes do contrato `03438/2023` (`SPREAD - 3438/2023 AGIL`)  
**Escopo analisado:** todas as **212 equipes** com faturamento no contrato `03438/2023` — **89 do Grupo 1**, **43 do Grupo 2**, **34 do Grupo 3** e **46 do Grupo 4** *(as 9 equipes adicionais cadastradas — `3` no G1, `1` no G2, `3` no G4, `1` no G4-A Dados e `1` no G4-B UX — não possuem termos emitidos)*.  
**Data:** 06/12/2026

---

## 1. Sumário Executivo — Grupo 1 (89 Equipes)

A validação consolidada das **89 equipes do Grupo 1** (ajustes `654230` a `654318`, `Julho/2023` a `Novembro/2026`, `957` faturas com `IEQDEP` calculado e `3.059` registros de indicadores por ciclo conferidos, com **85/89 `OK`**, `3` alertas de `IEQVA` sem avaliação em ciclos `SF` e `1` erro pontual de vigência na `RJE202400014` sem impacto financeiro) gerou saldo líquido de **`R$ -6.626.331,03`** em termos de ajuste (`TMAE`), correspondendo a uma variação líquida de **`-10,55%`** sobre o total pago acumulado no período (**`R$ 62.781.654,54`**):

- **Total pago acumulado (antes da simulação):** `R$ 62.781.654,54`
- **Total recalculado após aplicação do FNS (geral):** `R$ 56.155.323,51`
- **Valor-base das 957 faturas habilitadas com FNS:** `R$ 56.716.490,78`
- **Recalculado das 957 faturas habilitadas com FNS:** `R$ 47.184.844,79`
  - **Bônus brutos de FNS (145 faturas com `FNS > 1,00`):** `R$ +540.292,90`
  - **Descontos brutos de FNS (463 faturas com `FNS < 1,00`):** `R$ -10.071.938,89`
  - **Faturas neutras (`FNS = 1,00`):** `349` faturas (`36,5%`)
- **Saldo líquido (Total de `TMAE` nas 89 equipes):** **`R$ -6.626.331,03`** (`5` equipes com TMAE positivo somando `R$ +115.769,86`; `39` equipes com TMAE negativo somando `R$ -6.742.100,89`; `45` equipes com `TMAE = R$ 0,00`).

No comparativo de regressão frente ao último ajuste anterior de cada equipe:
- **38 de 89 equipes** ficaram **idênticas** ao ajuste anterior nas faturas comuns (`TMAE = R$ 0,00`).
- **7 equipes** (`BRE202300213`, `BRE202300217`, `BRE202300269`, `BRE202300286`, `BRE202300376`, `BRE202500294` e `SPE202300122`) apresentaram variação de `IEQDEP` sem alteração de faixa FNS (`ΔFNS = 0`, `TMAE = R$ 0,00`).
- **44 equipes** geraram `TMAE` (`R$ -6.626.331,03`), distribuídos integralmente em **três grupos de causas verificadas na apuração**:
  1. **15 equipes com `PF = 0,00` em 100% dos ciclos contabilizados:** **`R$ -3.543.228,26`** (`53,5%` do saldo líquido do grupo)
  2. **10 equipes com ajustes de `Novembro/2026` (`652xxx`) sem aplicação do FNS nos termos fictícios (`124` faturas):** **`R$ -2.607.211,54`**
  3. **19 equipes com ciclos `IEQPR = 0,00` (`RTC 24444623` / `PF = 0,00`) e atualizações de PF:** **`R$ -475.891,23`**

---

## 2. Principais Fatores dos Valores de Ajuste (Grupo 1)

### 2.1. Equipes com `PF = 0,00` em Todos os Ciclos Contabilizados (`15` Equipes — `R$ -3.543.228,26`)

Quinze equipes do Grupo 1 (`13` iniciadas em `2026` e `2` em `2025`) apresentam **`PF = 0,00` em 100% das solicitações** vinculadas aos ciclos elegíveis, resultando em `IEQPR = 0,00` em todos os ciclos contabilizados. Em `13` dessas equipes, os ajustes anteriores de `Novembro/2026` não haviam refletido integralmente as faixas de desconto resultantes da ausência de contagem de PF; nas `2` equipes de `2025` (`BRE202500071` e `BRE202500072`), o ciclo regular com `PF = 0,00` passou a contabilizar `IEQPR = 0,00` conforme a regra vigente:

| Equipe | Pago Acumulado | Ajuste Anterior | Ciclos (`IEQPR = 0`) | Sol. FNS (`PF = 0`) | PF Mín. Zerar | Termo Simulado | TMAE Simulado | % Var. |
|---|---:|---|:---:|:---:|---:|---|---:|---:|
| `BRE202600245` | R$ 1.281.626,67 | `651298` (11/11/2026) | 7 (7) | 17 (17) | 640,66 | `TMAE012568` | **R$ -626.559,99** | -48,9% |
| `BRE202600243` | R$ 1.027.460,99 | `651289` (11/11/2026) | 8 (8) | 22 (22) | 666,05 | `TMAE012567` | **R$ -528.080,63** | -51,4% |
| `BRE202600339` | R$ 597.242,92 | `652589` (24/11/2026) | 5 (5) | 5 (5) | 448,37 | `TMAE012572` | **R$ -333.955,56** | -55,9% |
| `BRE202600412` | R$ 528.038,40 | `652585` (24/11/2026) | 3 (3) | 7 (7) | 383,04 | `TMAE012574` | **R$ -316.823,04** | -60,0% |
| `BRE202600411` | R$ 402.719,71 | `652583` (24/11/2026) | 3 (3) | 19 (19) | 292,69 | `TMAE012573` | **R$ -241.631,83** | -60,0% |
| `BRE202600434` | R$ 486.451,01 | `652085` (18/11/2026) | 3 (3) | 4 (4) | 460,69 | `TMAE012579` | **R$ -237.837,36** | -48,9% |
| `BRE202600300` | R$ 635.244,81 | `652582` (24/11/2026) | 6 (6) | 12 (12) | 341,36 | `TMAE012569` | **R$ -221.293,47** | -34,8% |
| `BRE202600431` | R$ 339.984,48 | `652584` (24/11/2026) | 3 (3) | 3 (3) | 246,40 | `TMAE012576` | **R$ -203.990,69** | -60,0% |
| `BRE202600435` | R$ 328.854,04 | `652587` (24/11/2026) | 3 (3) | 4 (4) | 238,93 | `TMAE012580` | **R$ -197.312,42** | -60,0% |
| `BRE202600338` | R$ 357.654,61 | `652588` (24/11/2026) | 5 (5) | 5 (5) | 269,68 | `TMAE012571` | **R$ -196.894,04** | -55,1% |
| `BRE202600427` | R$ 339.326,77 | `651293` (11/11/2026) | 3 (3) | 5 (5) | 301,65 | `TMAE012575` | **R$ -172.997,46** | -51,0% |
| `BRE202600432` | R$ 242.643,69 | `651295` (11/11/2026) | 3 (3) | 14 (14) | 231,47 | `TMAE012577` | **R$ -120.815,91** | -49,8% |
| `BRE202600433` | R$ 127.494,18 | `652586` (24/11/2026) | 3 (3) | 3 (3) | 92,59 | `TMAE012578` | **R$ -76.496,51** | -60,0% |
| `BRE202500071` | R$ 132.768,30 | `644232` (03/06/2026) | 1 (1) | 2 (2) | 10,67 | `TMAE012557` | **R$ -36.366,81** | -27,4% |
| `BRE202500072` | R$ 118.787,45 | `644233` (03/06/2026) | 1 (1) | 2 (2) | 8,80 | `TMAE012558` | **R$ -32.172,55** | -27,1% |
| **TOTAL (15)** | **R$ 6.946.298,02** | — | — | — | **4.633,05** | — | **R$ -3.543.228,26** | **-51,0%** |

---

### 2.2. Reaplicação do FNS em `10` Equipes com Ajustes de `Novembro/2026` (`R$ -2.607.211,54`)

Em **10 equipes** com produção de PF registrada cujo último ajuste anterior ocorreu entre `18/11/2026` e `27/11/2026` (lote `652xxx`), os registros de apuração já apresentavam a faixa FNS calculada, porém o fator FNS **não havia sido multiplicado** sobre o valor dos termos fictícios em **`124` faturas**. Com a execução das rotinas corrigidas, o FNS voltou a ser aplicado sobre essas faturas (gerando créditos nas 4 equipes com faixas predominantes de bônus e descontos nas 6 equipes com faixas predominantes abaixo de `1,00`):

| Equipe | Ajuste Anterior | Fat. s/ FNS Aplicado | Termo Anterior | TMAE Anterior | Termo Simulado | TMAE Simulado |
|---|---|:---:|---|---:|---|---:|
| `BRE202300205` | `652618` (26/11/2026) | 23 | `TMAE012419` | R$ +1.097.094,70 | `TMAE012545` | **R$ -1.286.724,20** |
| `RJE202300020` | `652311` (23/11/2026) | 31 | `TMAE012405` | R$ +18.820,57 | `TMAE012581` | **R$ -508.038,80** |
| `BRE202600308` | `652065` (18/11/2026) | 14 | `TMAE012394` | R$ -50.997,67 | `TMAE012570` | **R$ -307.356,45** |
| `BRE202500170` | `652080` (18/11/2026) | 8 | `—` | R$ 0,00 | `TMAE012561` | **R$ -247.984,76** |
| `BRE202500169` | `652075` (18/11/2026) | 9 | `TMAE012390` | R$ +166.033,23 | `TMAE012560` | **R$ -234.223,98** |
| `BRE202500113` | `652175` (19/11/2026) | 5 | `TMAE012400` | R$ +136.528,32 | `TMAE012559` | **R$ -136.528,32** |
| `BRE202600173` | `652642` (27/11/2026) | 3 | `TMAE012422` | R$ +1.219,51 | `TMAE012565` | **R$ +1.699,92** |
| `BRE202300285` | `652643` (27/11/2026) | 16 | `TMAE012423` | R$ -19.803,74 | `TMAE012553` | **R$ +22.636,95** |
| `BRE202600205` | `652067` (18/11/2026) | 10 | `TMAE012393` | R$ -32.319,77 | `TMAE012566` | **R$ +32.319,77** |
| `BRE202500634` | `652264` (23/11/2026) | 5 | `TMAE012406` | R$ -52.576,61 | `TMAE012564` | **R$ +56.988,31** |
| **TOTAL (10)** | — | **124** | — | **R$ +1.263.998,53** | — | **R$ -2.607.211,54** |

---

### 2.3. Ciclos `IEQPR = 0,00` (`RTC 24444623` / `PF = 0,00`) e Atualizações de PF em `19` Equipes (`R$ -475.891,23`)

As demais **19 equipes** com `TMAE ≠ R$ 0,00` (`18` negativas somando `R$ -478.016,13` e `1` positiva — `BRE202300167`, `R$ +2.124,90`) tiveram suas variações associadas principalmente à contabilização de `IEQPR = 0,00` em ciclos sem solicitações ou com `PF = 0,00` (`RTC 24444623`) e a atualizações posteriores de contagem de PF em relação aos ajustes de `Junho/2026` a `Novembro/2026`:

| Equipe | Ajuste Anterior | Ciclos (`IEQPR = 0`) | Regressão (`ΔFNS`) | Termo Simulado | TMAE Simulado |
|---|---|:---:|:---:|---|---:|
| `BRE202300278` | `644163` (03/06/2026) | 8 (1) | `ΔFNS=3 (R$ -102.465,94)` | `TMAE012551` | **R$ -102.465,94** |
| `BRE202300271` | `644161` (03/06/2026) | 21 (3) | `ΔFNS=8 (R$ -75.666,69)` | `TMAE012550` | **R$ -75.666,69** |
| `BRE202300306` | `644178` (03/06/2026) | 18 (6) | `ΔFNS=11 (R$ -71.975,19)` | `TMAE012554` | **R$ -71.975,19** |
| `RJE202300093` | `651116` (28/10/2026) | 13 (9) | `ΔFNS=8 (R$ -44.622,96)` | `TMAE012583` | **R$ -44.622,96** |
| `BRE202300265` | `644155` (03/06/2026) | 22 (1) | `ΔFNS=2 (R$ -41.109,85)` | `TMAE012549` | **R$ -41.109,85** |
| `BRE202300378` | `644185` (03/06/2026) | 17 (5) | `ΔFNS=9 (R$ -39.045,56)` | `TMAE012555` | **R$ -39.045,56** |
| `SPE202400046` | `644207` (03/06/2026) | 22 (1) | `ΔFNS=2 (R$ -19.020,73)` | `TMAE012584` | **R$ -19.020,73** |
| `BRE202300248` | `644153` (03/06/2026) | 19 (2) | `ΔFNS=1 (R$ -17.651,09)` | `TMAE012548` | **R$ -17.651,09** |
| `BRE202300280` | `644164` (03/06/2026) | 8 (1) | `ΔFNS=2 (R$ -11.745,67)` | `TMAE012552` | **R$ -11.745,67** |
| `BRE202500350` | `652268` (23/11/2026) | 3 (1) | `ΔFNS=2 (R$ -11.332,82)` | `TMAE012562` | **R$ -11.332,82** |
| `RJE202300077` | `645921` (17/06/2026) | 27 (4) | `ΔFNS=1 (R$ -8.396,81)` | `TMAE012582` | **R$ -8.396,81** |
| `BRE202300119` | `644082` (03/06/2026) | 14 (1) | `ΔFNS=1 (R$ -7.539,09)` | `TMAE012541` | **R$ -7.539,09** |
| `BRE202500447` | `648521` (16/07/2026) | 13 (0) | `ΔFNS=2 (R$ -6.539,84)` | `TMAE012563` | **R$ -6.539,84** |
| `BRE202300134` | `648838` (20/07/2026) | 30 (1) | `ΔFNS=2 (R$ -6.297,61)` | `TMAE012542` | **R$ -6.297,61** |
| `BRE202300234` | `644145` (03/06/2026) | 11 (2) | `ΔFNS=4 (R$ -6.005,69)` | `TMAE012546` | **R$ -6.005,69** |
| `BRE202400053` | `644215` (03/06/2026) | 9 (1) | `ΔFNS=2 (R$ -3.941,23)` | `TMAE012556` | **R$ -3.941,23** |
| `BRE202300168` | `651136` (29/10/2026) | 45 (1) | `ΔFNS=1 (R$ -3.399,84)` | `TMAE012544` | **R$ -3.399,84** |
| `BRE202300246` | `644151` (03/06/2026) | 19 (3) | `ΔFNS=1 (R$ -1.259,52)` | `TMAE012547` | **R$ -1.259,52** |
| `BRE202300167` | `651077` (26/10/2026) | 44 (0) | `ΔFNS=1 (R$ 2.124,90)` | `TMAE012543` | **R$ +2.124,90** |
| **TOTAL (19)** | — | — | — | — | **R$ -475.891,23** |

---

### 2.4. Perfil de Produtividade (`IEQPR`), Parametrização, Faixas FNS e Ocorrências no Grupo 1

No Grupo 1 do contrato `03438/2023`, todos os **7 tipos de serviço** cadastrados na amostra compõem o cálculo do FNS (`100,0%` das `6.363` solicitações), porém `30,7%` das solicitações apresentam `PF = 0,00` (`1.952` itens):

- **Volume de PF nas faturas:** nos **`1.035` ciclos** com `IEQPR` calculado, foram contabilizados **`22.191,14 PF`** produzidos frente a **`21.830,16 PF`** mínimos para zerar (`FNS = 1,00`).
  - **`365` ciclos (`35,3%`)** atingiram `IEQPR ≥ 1,00`, sendo **`268` ciclos (`25,9%`)** no teto contratual de `1,28`.
  - **`426` ciclos (`41,2%`)** ficaram abaixo de `0,50`, incluindo **`145` ciclos (`14,0%`)** com `IEQPR = 0,00` (`26` ciclos sem solicitações vinculadas e `119` ciclos com solicitações FNS todas com `PF = 0,00`).
- **Indicadores componentes do `IEQDEP` (peso total `10`):**
  - `IEQVA` (peso `3`, `1.010` ciclos avaliados): média **`0,8445`**.
  - `IEQNP` (peso `3`, `1.008` ciclos avaliados): média **`0,9062`**.
  - `IEQPR` (peso `4`, `1.035` ciclos calculados): média **`0,6679`** (teto `1,28`).
- **Solicitações por tipo de serviço na amostra (`6.363` solicitações — `100,0%` no FNS):**

| Tipo de Serviço | Compõe FNS (`03438/2023`) | Qtd. Solicitações | Com `PF = 0,00` | % `PF = 0,00` | PF Total |
|---|:---:|---:|---:|---:|---:|
| Manutenção Evolutiva | **Sim** | 5.423 | 1.406 | 25,9% | 21.869,65 |
| Manutenção Perfectiva | **Sim** | 343 | 103 | 30,0% | 1.006,61 |
| Manutenção Corretiva | **Sim** | 215 | 211 | 98,1% | 17,96 |
| Manutenção Adaptativa | **Sim** | 211 | 128 | 60,7% | 670,92 |
| Desenvolvimento de Novo Sistema | **Sim** | 159 | 94 | 59,1% | 281,49 |
| Documentação de Sistemas | **Sim** | 9 | 8 | 88,9% | 0,80 |
| Migração | **Sim** | 3 | 2 | 66,7% | 4,00 |
| **TOTAL FNS** | **Sim** | **6.363** | **1.952** | **30,7%** | **23.851,43** |

- **Distribuição das `957` faturas com `IEQDEP` calculado por faixa de FNS:**
  - **Descontos (`FNS < 1,00`):** **`463` faturas (`48,4%`)** — `151` em `0,90`, `107` em `0,80`, `122` em `0,70`, `13` em `0,60`, `15` em `0,50`, `55` em `0,40`.
  - **Faixa neutra (`FNS = 1,00`):** **`349` faturas (`36,5%`)**.
  - **Bônus (`FNS > 1,00`):** **`145` faturas (`15,2%`)** — `102` em `1,09`, `36` em `1,18`, `7` em `1,27`.
- **Ocorrências registradas na validação técnica do Grupo 1:**
  - **1 erro pontual (`RJE202400014`, ajuste `654308`):** no ciclo `21` (fatura `5217`, `Maio/2024`), ocorreu dízima em vigência integral (`qt_membros=1`, `vig=0/0`, `efetiva=0`) e `IEQPR` ficou ausente/`NULL` em `gcttb171`; a regressão nas `6` faturas comuns ficou idêntica ao ajuste anterior (`644203`), com `TMAE = R$ 0,00`.
  - **3 alertas de `IEQVA` sem avaliação em ciclos `SF` (`5` ciclos):** `BRE202500113` (ciclo `18`, fatura `6447`), `BRE202600173` (ciclo `9`, fatura `6447`) e `SPE202400052` (ciclos `2`, `8` e `12`, faturas `5798`, `5797` e `5807`).

---

## 3. Quadro Comparativo por Equipe — Grupo 1 (89 Equipes)

*(Ordenado inicialmente pelas 44 equipes com `TMAE ≠ R$ 0,00`, do maior crédito para o maior desconto, seguido pelas 45 equipes com `TMAE = R$ 0,00` em ordem alfabética.)*

| Equipe | Pago Acumulado | TMAE Simulado | % Var. | Prof. Méd. | Ciclos (`IEQPR = 0`) | Sol. FNS (`PF = 0`) | PF Prod. | PF Mín. Zerar | `IEQPR` Méd. | Origem da Variação |
|---|---:|---:|---:|---:|:---:|:---:|---:|---:|---:|---|
| `BRE202500634` | R$ 769.063,80 | **R$ +56.988,31** | 7,4% | 2,61 | 14 (0) | 148 (49) | 568,81 | 157,76 | 1,0418 | FNS Novembro/2026 (5 fat.) |
| `BRE202600205` | R$ 258.600,70 | **R$ +32.319,77** | 12,5% | 1,00 | 13 (0) | 72 (25) | 229,50 | 61,47 | 1,1991 | FNS Novembro/2026 (10 fat.) |
| `BRE202300285` | R$ 743.551,26 | **R$ +22.636,95** | 3,0% | 1,06 | 41 (2) | 161 (14) | 679,85 | 240,08 | 1,0408 | FNS Novembro/2026 (16 fat.) |
| `BRE202300167` | R$ 1.293.628,82 | **R$ +2.124,90** | 0,2% | 1,90 | 44 (0) | 379 (103) | 583,95 | 368,14 | 0,8278 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202600173` | R$ 177.383,21 | **R$ +1.699,92** | 1,0% | 1,00 | 11 (1) | 40 (7) | 226,86 | 60,67 | 0,9764 | FNS Novembro/2026 (3 fat.) |
| `BRE202300246` | R$ 706.889,49 | **R$ -1.259,52** | -0,2% | 1,90 | 19 (3) | 65 (15) | 226,54 | 179,37 | 0,6954 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300168` | R$ 1.552.089,21 | **R$ -3.399,84** | -0,2% | 2,11 | 45 (1) | 354 (126) | 535,27 | 433,47 | 0,6976 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202400053` | R$ 241.007,04 | **R$ -3.941,23** | -1,6% | 1,00 | 9 (1) | 17 (4) | 99,76 | 53,96 | 0,8055 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300234` | R$ 422.532,74 | **R$ -6.005,69** | -1,4% | 1,50 | 11 (2) | 30 (9) | 56,40 | 108,17 | 0,3899 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300134` | R$ 685.567,17 | **R$ -6.297,61** | -0,9% | 0,98 | 30 (1) | 138 (30) | 344,70 | 163,48 | 1,0163 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202500447` | R$ 327.081,67 | **R$ -6.539,84** | -2,0% | 2,09 | 13 (0) | 92 (36) | 184,79 | 117,44 | 0,8187 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300119` | R$ 975.547,62 | **R$ -7.539,09** | -0,8% | 3,86 | 14 (1) | 86 (5) | 338,08 | 363,02 | 0,5527 | Ciclo(s) IEQPR=0 / atualização PF |
| `RJE202300077` | R$ 1.213.586,17 | **R$ -8.396,81** | -0,7% | 3,56 | 27 (4) | 216 (112) | 345,83 | 694,50 | 0,3341 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202500350` | R$ 415.311,17 | **R$ -11.332,82** | -2,7% | 1,25 | 3 (1) | 55 (23) | 14,66 | 21,41 | 0,6108 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300280` | R$ 383.455,21 | **R$ -11.745,67** | -3,1% | 2,84 | 8 (1) | 40 (1) | 199,19 | 168,85 | 0,4927 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300248` | R$ 1.756.675,19 | **R$ -17.651,09** | -1,0% | 4,68 | 19 (2) | 127 (16) | 522,00 | 483,76 | 0,7034 | Ciclo(s) IEQPR=0 / atualização PF |
| `SPE202400046` | R$ 1.268.388,33 | **R$ -19.020,73** | -1,5% | 3,25 | 22 (1) | 233 (20) | 888,00 | 449,31 | 0,9030 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202500072` | R$ 118.787,45 | **R$ -32.172,55** | -27,1% | 1,41 | 1 (1) | 2 (2) | 0,00 | 8,80 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202500071` | R$ 132.768,30 | **R$ -36.366,81** | -27,4% | 1,58 | 1 (1) | 2 (2) | 0,00 | 10,67 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202300378` | R$ 462.465,45 | **R$ -39.045,56** | -8,4% | 1,44 | 17 (5) | 30 (12) | 71,00 | 203,60 | 0,2614 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300265` | R$ 1.011.955,27 | **R$ -41.109,85** | -4,1% | 2,90 | 22 (1) | 95 (8) | 521,00 | 528,42 | 0,6115 | Ciclo(s) IEQPR=0 / atualização PF |
| `RJE202300093` | R$ 718.340,56 | **R$ -44.622,96** | -6,2% | 1,00 | 13 (9) | 90 (78) | 62,00 | 90,16 | 0,3806 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300306` | R$ 482.143,47 | **R$ -71.975,19** | -14,9% | 1,31 | 18 (6) | 22 (0) | 108,00 | 182,84 | 0,4362 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202300271` | R$ 1.066.452,68 | **R$ -75.666,69** | -7,1% | 3,15 | 21 (3) | 62 (15) | 406,28 | 546,17 | 0,5043 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202600433` | R$ 127.494,18 | **R$ -76.496,51** | -60,0% | 2,00 | 3 (3) | 3 (3) | 0,00 | 92,59 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202300278` | R$ 998.331,26 | **R$ -102.465,94** | -10,3% | 7,81 | 8 (1) | 60 (0) | 204,00 | 535,78 | 0,3069 | Ciclo(s) IEQPR=0 / atualização PF |
| `BRE202600432` | R$ 242.643,69 | **R$ -120.815,91** | -49,8% | 5,00 | 3 (3) | 14 (14) | 0,00 | 231,47 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202500113` | R$ 1.772.550,21 | **R$ -136.528,32** | -7,7% | 4,60 | 3 (1) | 253 (141) | 8,38 | 96,03 | 0,0491 | FNS Novembro/2026 (5 fat.) |
| `BRE202600427` | R$ 339.326,77 | **R$ -172.997,46** | -51,0% | 6,52 | 3 (3) | 5 (5) | 0,00 | 301,65 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202600338` | R$ 357.654,61 | **R$ -196.894,04** | -55,1% | 3,64 | 5 (5) | 5 (5) | 0,00 | 269,68 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202600435` | R$ 328.854,04 | **R$ -197.312,42** | -60,0% | 5,16 | 3 (3) | 4 (4) | 0,00 | 238,93 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202600431` | R$ 339.984,48 | **R$ -203.990,69** | -60,0% | 5,33 | 3 (3) | 3 (3) | 0,00 | 246,40 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202600300` | R$ 635.244,81 | **R$ -221.293,47** | -34,8% | 4,15 | 6 (6) | 12 (12) | 0,00 | 341,36 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202500169` | R$ 1.339.808,24 | **R$ -234.223,98** | -17,5% | 4,00 | 14 (6) | 89 (54) | 67,88 | 307,42 | 0,0980 | FNS Novembro/2026 (9 fat.) |
| `BRE202600434` | R$ 486.451,01 | **R$ -237.837,36** | -48,9% | 9,95 | 3 (3) | 4 (4) | 0,00 | 460,69 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202600411` | R$ 402.719,71 | **R$ -241.631,83** | -60,0% | 6,32 | 3 (3) | 19 (19) | 0,00 | 292,69 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202500170` | R$ 1.308.685,96 | **R$ -247.984,76** | -18,9% | 4,00 | 14 (6) | 110 (70) | 98,62 | 305,33 | 0,1475 | FNS Novembro/2026 (8 fat.) |
| `BRE202600308` | R$ 1.481.615,72 | **R$ -307.356,45** | -20,7% | 4,51 | 25 (5) | 168 (94) | 175,66 | 483,25 | 0,2565 | FNS Novembro/2026 (14 fat.) |
| `BRE202600412` | R$ 528.038,40 | **R$ -316.823,04** | -60,0% | 8,28 | 3 (3) | 7 (7) | 0,00 | 383,04 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202600339` | R$ 597.242,92 | **R$ -333.955,56** | -55,9% | 6,05 | 5 (5) | 5 (5) | 0,00 | 448,37 | 0,0000 | PF = 0,00 em todos os ciclos |
| `RJE202300020` | R$ 4.717.029,99 | **R$ -508.038,80** | -10,8% | 6,05 | 38 (1) | 216 (59) | 1.315,33 | 1.464,21 | 0,5376 | FNS Novembro/2026 (31 fat.) |
| `BRE202600243` | R$ 1.027.460,99 | **R$ -528.080,63** | -51,4% | 6,34 | 8 (8) | 22 (22) | 0,00 | 666,05 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202600245` | R$ 1.281.626,67 | **R$ -626.559,99** | -48,9% | 7,68 | 7 (7) | 17 (17) | 0,00 | 640,66 | 0,0000 | PF = 0,00 em todos os ciclos |
| `BRE202300205` | R$ 8.163.954,16 | **R$ -1.286.724,20** | -15,8% | 10,57 | 55 (8) | 809 (239) | 1.891,81 | 2.771,36 | 0,4444 | FNS Novembro/2026 (23 fat.) |
| `BRE202300127` | R$ 819.618,86 | R$ 0,00 | 0,0% | 3,82 | 2 (0) | 70 (26) | 72,76 | 25,97 | 1,0926 | Idêntico |
| `BRE202300135` | R$ 804.507,88 | R$ 0,00 | 0,0% | 1,79 | 21 (0) | 71 (20) | 405,41 | 285,60 | 0,8360 | Idêntico |
| `BRE202300165` | R$ 1.164.378,40 | R$ 0,00 | 0,0% | 2,65 | 33 (0) | 177 (9) | 750,17 | 432,67 | 0,9844 | Idêntico |
| `BRE202300179` | R$ 33.925,90 | R$ 0,00 | 0,0% | 1,00 | 3 (0) | 4 (0) | 4,00 | 23,47 | 0,1623 | Idêntico |
| `BRE202300208` | R$ 67.680,45 | R$ 0,00 | 0,0% | 1,00 | 0 (0) | 1 (0) | 0,00 | 0,00 | — | Idêntico |
| `BRE202300213` | R$ 956.526,18 | R$ 0,00 | 0,0% | 2,45 | 13 (0) | 47 (26) | 323,00 | 227,44 | 0,8337 | ΔIEQDEP s/ troca FNS |
| `BRE202300217` | R$ 749.984,88 | R$ 0,00 | 0,0% | 2,00 | 16 (0) | 53 (11) | 649,94 | 230,41 | 0,9833 | ΔIEQDEP s/ troca FNS |
| `BRE202300243` | R$ 87.153,65 | R$ 0,00 | 0,0% | 1,00 | 2 (0) | 12 (1) | 33,58 | 8,28 | 1,2800 | Idêntico |
| `BRE202300244` | R$ 250.139,68 | R$ 0,00 | 0,0% | 1,78 | 4 (0) | 17 (6) | 44,50 | 39,17 | 0,8497 | Idêntico |
| `BRE202300269` | R$ 1.151.175,48 | R$ 0,00 | 0,0% | 3,82 | 19 (1) | 77 (34) | 272,71 | 565,61 | 0,3008 | ΔIEQDEP s/ troca FNS |
| `BRE202300286` | R$ 765.137,36 | R$ 0,00 | 0,0% | 1,06 | 41 (1) | 163 (25) | 659,30 | 245,59 | 1,0476 | ΔIEQDEP s/ troca FNS |
| `BRE202300376` | R$ 1.174.230,96 | R$ 0,00 | 0,0% | 3,23 | 17 (1) | 165 (11) | 493,82 | 384,41 | 0,9088 | ΔIEQDEP s/ troca FNS |
| `BRE202300383` | R$ 22.392,89 | R$ 0,00 | 0,0% | 0,59 | 0 (0) | 0 (0) | 0,00 | 0,00 | — | Idêntico |
| `BRE202400001` | R$ 694.073,73 | R$ 0,00 | 0,0% | 1,98 | 17 (0) | 115 (28) | 3.242,52 | 228,20 | 1,2239 | Idêntico |
| `BRE202400013` | R$ 263.452,92 | R$ 0,00 | 0,0% | 1,00 | 19 (0) | 49 (5) | 198,48 | 88,65 | 0,9362 | Idêntico |
| `BRE202400017` | R$ 942,39 | R$ 0,00 | 0,0% | 0,05 | 0 (0) | 0 (0) | 0,00 | 0,00 | — | Idêntico |
| `BRE202400045` | R$ 64.828,76 | R$ 0,00 | 0,0% | 0,83 | 2 (0) | 11 (6) | 20,00 | 10,75 | 1,1088 | Idêntico |
| `BRE202400072` | R$ 729.664,10 | R$ 0,00 | 0,0% | 2,39 | 10 (0) | 27 (6) | 187,49 | 246,83 | 0,4122 | Idêntico |
| `BRE202400094` | R$ 305.141,33 | R$ 0,00 | 0,0% | 0,94 | 16 (0) | 48 (2) | 165,60 | 70,56 | 1,0403 | Idêntico |
| `BRE202400101` | R$ 1.731.451,44 | R$ 0,00 | 0,0% | 6,60 | 21 (0) | 176 (4) | 636,00 | 515,46 | 0,8166 | Idêntico |
| `BRE202400102` | R$ 1.054.388,41 | R$ 0,00 | 0,0% | 5,40 | 4 (0) | 40 (8) | 40,00 | 72,37 | 0,3202 | Idêntico |
| `BRE202400115` | R$ 922.440,13 | R$ 0,00 | 0,0% | 3,42 | 15 (0) | 48 (0) | 188,00 | 241,49 | 0,5087 | Idêntico |
| `BRE202400140` | R$ 432.915,90 | R$ 0,00 | 0,0% | 2,61 | 9 (0) | 79 (19) | 222,76 | 142,53 | 0,8801 | Idêntico |
| `BRE202500069` | R$ 74.521,67 | R$ 0,00 | 0,0% | 0,89 | 0 (0) | 18 (18) | 0,00 | 0,00 | — | Idêntico |
| `BRE202500070` | R$ 74.521,67 | R$ 0,00 | 0,0% | 0,89 | 0 (0) | 1 (1) | 0,00 | 0,00 | — | Idêntico |
| `BRE202500294` | R$ 99.815,81 | R$ 0,00 | 0,0% | 0,88 | 4 (0) | 22 (6) | 35,60 | 25,65 | 0,9291 | ΔIEQDEP s/ troca FNS |
| `BRE202500448` | R$ 695.826,27 | R$ 0,00 | 0,0% | 3,05 | 19 (1) | 136 (69) | 177,60 | 282,91 | 0,3814 | Idêntico |
| `RJE202300029` | R$ 169.629,48 | R$ 0,00 | 0,0% | 1,17 | 4 (0) | 21 (12) | 51,00 | 33,53 | 1,0714 | Idêntico |
| `RJE202300030` | R$ 0,00 | R$ 0,00 | 0,0% | 0,00 | 0 (0) | 0 (0) | 0,00 | 0,00 | — | Idêntico |
| `RJE202300034` | R$ 10.770,13 | R$ 0,00 | 0,0% | 0,57 | 0 (0) | 6 (5) | 0,00 | 0,00 | — | Idêntico |
| `RJE202300080` | R$ 0,00 | R$ 0,00 | 0,0% | 0,05 | 0 (0) | 0 (0) | 0,00 | 0,00 | — | Idêntico |
| `RJE202300095` | R$ 18.847,72 | R$ 0,00 | 0,0% | 1,00 | 1 (0) | 1 (0) | 134,00 | 9,80 | 1,2800 | Idêntico |
| `RJE202300114` | R$ 56.543,16 | R$ 0,00 | 0,0% | 1,00 | 0 (0) | 0 (0) | 0,00 | 0,00 | — | Idêntico |
| `RJE202300115` | R$ 105.743,05 | R$ 0,00 | 0,0% | 0,80 | 0 (0) | 0 (0) | 0,00 | 0,00 | — | Idêntico |
| `RJE202300119` | R$ 196.624,79 | R$ 0,00 | 0,0% | 0,96 | 0 (0) | 7 (6) | 0,00 | 0,00 | — | Idêntico |
| `RJE202400014` | R$ 111.776,71 | R$ 0,00 | 0,0% | 0,93 | 3 (0) | 20 (16) | 35,00 | 12,79 | 1,2800 | Idêntico |
| `RJE202400034` | R$ 45.773,03 | R$ 0,00 | 0,0% | 0,81 | 0 (0) | 0 (0) | 0,00 | 0,00 | — | Idêntico |
| `SPE202300120` | R$ 807.002,36 | R$ 0,00 | 0,0% | 2,89 | 14 (0) | 125 (30) | 1.538,18 | 317,03 | 1,2762 | Idêntico |
| `SPE202300122` | R$ 892.203,39 | R$ 0,00 | 0,0% | 4,49 | 9 (1) | 29 (9) | 57,01 | 345,20 | 0,2193 | ΔIEQDEP s/ troca FNS |
| `SPE202300123` | R$ 57.399,87 | R$ 0,00 | 0,0% | 1,00 | 0 (0) | 3 (0) | 0,00 | 0,00 | — | Idêntico |
| `SPE202300130` | R$ 221.037,18 | R$ 0,00 | 0,0% | 1,00 | 5 (0) | 5 (0) | 13,00 | 42,67 | 0,2359 | Idêntico |
| `SPE202300151` | R$ 412.986,89 | R$ 0,00 | 0,0% | 1,71 | 11 (0) | 52 (12) | 283,00 | 127,97 | 1,1512 | Idêntico |
| `SPE202400039` | R$ 225.040,71 | R$ 0,00 | 0,0% | 2,92 | 0 (0) | 0 (0) | 0,00 | 0,00 | — | Idêntico |
| `SPE202400052` | R$ 556.095,60 | R$ 0,00 | 0,0% | 1,00 | 31 (10) | 80 (31) | 262,56 | 251,71 | 0,6071 | Idêntico |
| `SPE202400055` | R$ 43.353,55 | R$ 0,00 | 0,0% | 0,78 | 2 (0) | 6 (1) | 20,00 | 22,96 | 0,9034 | Idêntico |
| **TOTAL (89)** | **R$ 62.781.654,54** | **R$ -6.626.331,03** | **-10,55%** | — | **1.035 (145)** | **6.363 (1.952)** | **22.191,14** | **21.830,16** | — | — |

---

## 4. Pontos de Ação e Verificação Negocial Recomendados (Grupo 1)

Antes de efetivar os ajustes do Grupo 1 em produção, recomenda-se validar com a área gestora do contrato `03438/2023` os 4 pontos abaixo:

1. **Regularização das contagens de PF nas `15` equipes com `PF = 0,00` (`R$ -3.543.228,26`):**
   - Verificar o registro de Pontos de Função nas `13` equipes de `2026` (`BRE202600243`, `BRE202600245`, `BRE202600300`, `BRE202600338`, `BRE202600339`, `BRE202600411`, `BRE202600412`, `BRE202600427`, `BRE202600431` a `BRE202600435`) e nas `2` equipes de `2025` (`BRE202500071` e `BRE202500072`), que somam `100%` dos ciclos com `IEQPR = 0,00` e concentram `53,5%` do saldo negativo do Grupo 1.
2. **Conferência do reprocessamento das `10` equipes do lote de `Novembro/2026` (`R$ -2.607.211,54`):**
   - Confirmar a reaplicação do FNS nas `124` faturas que constavam sem aplicação de FNS nos termos fictícios do lote `652xxx`, com atenção especial às `6` equipes com descontos elevados (`BRE202300205`, `RJE202300020`, `BRE202600308`, `BRE202500170`, `BRE202500169` e `BRE202500113`), onde também há volume expressivo de solicitações com `PF = 0,00`.
3. **Revisão dos `26` ciclos sem solicitações vinculadas e `119` ciclos com `PF = 0,00`:**
   - Avaliar nas `19` equipes da seção 2.3 (destaque para `BRE202300278`, `BRE202300271`, `BRE202300306`, `RJE202300093`, `BRE202300265` e `BRE202300378`) eventuais pendências de vinculação de solicitações ou contagem de PF.
4. **Verificação da vigência da `RJE202400014` no ciclo `21` (`Maio/2024`):**
   - Apurar a causa da dízima em vigência integral (`vig=0/0` com `qt_membros=1`) na fatura `5217`, bem como os `5` ciclos `SF` sem avaliação de `IEQVA` (`BRE202500113`, `BRE202600173` e `SPE202400052`).

---

## 5. Análise de Indicadores, Parametrização e Dados — Grupo 2 (43 Equipes)

### 5.1. Resumo Executivo

A validação das **43 equipes do Grupo 2** (ajustes `654319` a `654361`, `Julho/2023` a `Novembro/2026`, `678` faturas habilitadas ao FNS, `624` faturas com `IEQDEP` calculado e `3.159` solicitações na amostra — `100,0%` compondo o FNS) foi concluída com **100% de aderência** de cálculo em `IEQQL` (`678/678`), `IEQQPZ` (`678/678`), `IEQQET` (`678/678`), `IEQDEP` (`624/624`) e `vw052` (`43/43`), resultando em **`26` equipes `OK`**, **`17` em `ALERTA`** e **`0` erros**, com saldo líquido de **`R$ -222.788,79`** em termos de ajuste (`TMAE`), equivalente a **`-0,59%`** sobre o total pago acumulado:

- **Total pago acumulado (antes da simulação):** `R$ 37.897.971,69`
- **Total recalculado após aplicação do FNS (geral):** `R$ 37.675.182,89`
- **Valor-base das 624 faturas habilitadas com `IEQDEP`:** `R$ 35.925.758,15`
- **Recalculado das 624 faturas habilitadas com `IEQDEP`:** `R$ 35.374.062,97`
  - **Descontos brutos de FNS (`49` faturas com `FNS < 1,00`):** `R$ -551.695,18` (`31` em `0,90`, `10` em `0,80`, `6` em `0,70`, `1` em `0,60`, `1` em `0,40`; o Grupo 2 não possui faixas de bônus `> 1,00`)
  - **Faturas neutras (`FNS = 1,00`):** `575` faturas (`92,1%`)
- **Saldo líquido (Total de `TMAE` nas 43 equipes):** **`R$ -222.788,79`** (`8` equipes com TMAE positivo somando `R$ +156.296,59`; `8` equipes com TMAE negativo somando `R$ -379.085,39`; `27` equipes com `TMAE = R$ 0,00`).

#### Composição de serviços da amostra do Grupo 2 (`3.159` solicitações — `100,0%` no FNS)

| Tipo de Serviço | Compõe FNS (`03438/2023`) | Registros na Amostra | % Amostra |
|---|:---:|---:|---:|
| Manutenção Corretiva | **Sim** | 1.965 | 62,2% |
| Serviço Técnico Especializado - Contrato Ágil | **Sim** | 994 | 31,5% |
| Serviço Técnico Especializado | **Sim** | 98 | 3,1% |
| Serviços de Suporte | **Sim** | 76 | 2,4% |
| Pronto Atendimento | **Sim** | 26 | 0,8% |
| **TOTAL** | — | **3.159** | **100,0%** |

#### Equipes com `TMAE ≠ R$ 0,00` no Grupo 2 (`16` equipes; `27` equipes em `R$ 0,00`)

| Equipe | Pago Acumulado | Termo Simulado | TMAE Simulado | % Var. | Ajuste Anterior | Causa Principal |
|---|---:|---|---:|---:|---|---|
| `BRE202300270` | R$ 1.616.023,01 | `TMAE012591` | **R$ +72.463,04** | 4,5% | `644160` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) frente ao ajuste de `Junho/2026` |
| `BRE202300266` | R$ 1.112.256,75 | `TMAE012590` | **R$ +25.682,50** | 2,3% | `644156` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) frente ao ajuste de `Junho/2026` |
| `BRE202300282` | R$ 381.893,39 | `TMAE012593` | **R$ +17.512,34** | 4,6% | `644165` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) frente ao ajuste de `Junho/2026` |
| `BRE202300249` | R$ 1.005.706,49 | `TMAE012589` | **R$ +13.635,73** | 1,4% | `644154` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) frente ao ajuste de `Junho/2026` |
| `BRE202300272` | R$ 1.085.943,84 | `TMAE012592` | **R$ +13.403,71** | 1,2% | `644162` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) frente ao ajuste de `Junho/2026` |
| `BRE202300327` | R$ 608.886,58 | `TMAE012595` | **R$ +6.109,91** | 1,0% | `644179` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) frente ao ajuste de `Junho/2026` |
| `BRE202300161` | R$ 697.108,82 | `TMAE012586` | **R$ +4.219,84** | 0,6% | `644105` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) frente ao ajuste de `Junho/2026` |
| `BRE202300218` | R$ 1.193.697,37 | `TMAE012588` | **R$ +3.269,52** | 0,3% | `644135` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) frente ao ajuste de `Junho/2026` |
| `BRE202300169` | R$ 3.373.610,51 | `TMAE012587` | **R$ -115,08** | -0,0% | `651144` (29/10/2026) | `4` solicitações concluídas sem data efetiva de entrega (seção 5.2) e faturas recentes |
| `RJE202300035` | R$ 998.240,00 | `TMAE012600` | **R$ -1.551,35** | -0,2% | `649646` (21/08/2026) | `3` solicitações concluídas sem data efetiva de entrega (seção 5.2) e faturas recentes |
| `BRE202500446` | R$ 475.547,65 | `TMAE012598` | **R$ -7.136,20** | -1,5% | `650499` (26/09/2026) | `3` solicitações concluídas sem data efetiva de entrega (seção 5.2) e faturas recentes |
| `BRE202300114` | R$ 1.147.337,90 | `TMAE012585` | **R$ -9.514,94** | -0,8% | `648950` (21/07/2026) | Atualização de indicadores/faturas posteriores ao ajuste anterior |
| `BRE202500617` | R$ 955.728,43 | `TMAE012599` | **R$ -31.957,79** | -3,3% | `648947` (21/07/2026) | `5` solicitações concluídas sem data efetiva de entrega (seção 5.2) e faturas recentes |
| `BRE202300287` | R$ 4.775.366,91 | `TMAE012594` | **R$ -64.709,72** | -1,4% | `649528` (19/08/2026) | `20` solicitações concluídas sem data efetiva de entrega (seção 5.2) e faturas recentes |
| `BRE202500438` | R$ 2.036.278,12 | `TMAE012597` | **R$ -85.634,46** | -4,2% | `650428` (22/09/2026) | Atualização de indicadores/faturas posteriores ao ajuste anterior |
| `BRE202500348` | R$ 1.180.042,89 | `TMAE012596` | **R$ -178.465,85** | -15,1% | `652070` (18/11/2026) | Reaplicação do FNS em `12` faturas do lote `Novembro/2026` + `3` sol. sem data efetiva |
| **Subtotal (16)** | **R$ 22.643.668,66** | — | **R$ -222.788,79** | **-1,0%** | — | — |
| Demais `27` equipes | R$ 15.254.303,03 | — | R$ 0,00 | 0,0% | — | Sem variação financeira |
| **TOTAL (43)** | **R$ 37.897.971,69** | — | **R$ -222.788,79** | **-0,59%** | — | — |

---

### 5.2. Qualidade de Dados na Amostra do Grupo 2 (`56` Itens Sem Data Efetiva e `53` Entregas Fora de `gcttb192`)

- **Solicitações finalizadas sem data efetiva de entrega (`56` solicitações em `9` equipes):** itens elegíveis ao FNS em situação final (`55` em `Concluído` e `1` em `Pronto`), porém sem `dh_efetiva` preenchida, o que os omite de `IEQQL`/`IEQQPZ` e reduz o numerador de `IEQQET`:

| Equipe | Qtd. Amostra (Distintas) | Situação | Solicitações Afetadas (Sem Data Efetiva) | Período Data Prevista | TMAE Simulado |
|---|:---:|---|---|---|---:|
| `BRE202300287` | 20 (20) | `Concluído` (20) | `STRY00021634`, `STRY00021613`, `STRY00023902`, `STRY00024848`, `STRY00027438` e `+15` | 07/07/2026 a 24/11/2026 | R$ -64.709,72 |
| `RJE202300046` | 11 (11) | `Concluído` (10), `Pronto` (1) | `STRY00025278`, `STRY00029668`, `STRY00031526`, `STRY00032047`, `STRY00032033` e `+6` | 08/07/2026 a 20/08/2026 | R$ 0,00 |
| `BRE202500437` | 6 (6) | `Concluído` (6) | `STRY00030166`, `STRY00053540`, `STRY00053533`, `STRY00053537`, `STRY00061092` e `+1` | 13/07/2026 a 04/09/2026 | R$ 0,00 |
| `BRE202500617` | 5 (5) | `Concluído` (5) | `STRY00034410`, `STRY00031720`, `STRY00051324`, `STRY00072332`, `STRY00051355` | 26/07/2026 a 30/09/2026 | R$ -31.957,79 |
| `BRE202300169` | 4 (4) | `Concluído` (4) | `STRY00028460`, `STRY00030013`, `STRY00018949`, `STRY00052661` | 10/07/2026 a 29/07/2026 | R$ -115,08 |
| `BRE202500348` | 3 (3) | `Concluído` (3) | `STRY00023159`, `STRY00025343`, `STRY00023156` | 31/08/2026 a 16/11/2026 | R$ -178.465,85 |
| `BRE202500446` | 3 (3) | `Concluído` (3) | `STRY00015246`, `STRY00019946`, `STRY00047377` | 03/07/2026 a 24/07/2026 | R$ -7.136,20 |
| `RJE202300035` | 3 (3) | `Concluído` (3) | `STRY00029532`, `STRY00029510`, `STRY00029456` | 13/07/2026 a 13/07/2026 | R$ -1.551,35 |
| `BRE202600257` | 1 (1) | `Concluído` (1) | `STRY00052416` | 29/07/2026 a 29/07/2026 | R$ 0,00 |
| **TOTAL (9)** | **56 (56)** | — | — | — | — |

- **Entregas com situação fora de `gcttb192_servico_contratado` (`53` solicitações em `11` equipes):** solicitações com `dh_efetiva` preenchida em situações não contratadas (`12-Cancelado`, `435-Adiado`), que entram no numerador de `IEQQET` mas não no denominador (`34` faturas com `entregues > contratados`; maiores volumes em `RJE202300035` (24), `BRE202300287` (6), `RJE202300046` (6), `BRE202400022` (5), `BRE202300228` (4)).

### 5.3. Pontos de Ação e Verificação Negocial Recomendados (Grupo 2)

1. **Saneamento da data efetiva de entrega nas `56` solicitações da seção 5.2**, priorizando `BRE202300287` (`20` itens, `TMAE = R$ -64.709,72`), `BRE202500617` (`5` itens, `TMAE = R$ -31.957,79`), `BRE202500446` (`3` itens, `TMAE = R$ -7.136,20`) e `RJE202300046` (`11` itens).
2. **Conferência dos descontos da `BRE202500348` (`R$ -178.465,85`, `12` faturas do lote `Novembro/2026` sem FNS aplicado) e da `BRE202500438` (`R$ -85.634,46`).**
3. **Verificação das `53` solicitações com `dh_efetiva` preenchida em situações `Cancelado`/`Adiado`.**

---

## 6. Análise de Indicadores, Parametrização e Dados — Grupo 3 (34 Equipes)

### 6.1. Resumo Executivo e Habilitação Financeira do `IEQDEP`

A validação reprocessada das **34 equipes do Grupo 3** (ajustes `654442` a `654475`, `Julho/2023` a `Novembro/2026`, `570` faturas habilitadas ao FNS, `513` faturas com `IEQDEP` calculado e `5.629` registros de solicitações na amostra — `5.121` compondo o FNS) foi concluída com **100% de aderência** de cálculo em `IEQQL` (`570/570`), `IEQQPZ` (`570/570`), `IEQQET` (`570/570`), `IEQDEP` (`513/513`) e `vw052` (`34/34`), com **`18` equipes `OK`**, **`16` em `ALERTA`** e **`0` erros**, gerando saldo líquido de **`R$ -849.761,97`** em termos de ajuste (`TMAE`), equivalente a **`-4,04%`** sobre o total pago acumulado:

- **Total pago acumulado (antes da simulação):** `R$ 21.031.511,59`
- **Total recalculado após aplicação do FNS (geral):** `R$ 20.181.749,63`
- **Valor-base das 513 faturas habilitadas com `IEQDEP`:** `R$ 19.439.394,69`
- **Recalculado das 513 faturas habilitadas com `IEQDEP`:** `R$ 18.589.632,72`
  - **Descontos brutos de FNS (`67` faturas com `FNS < 1,00`):** `R$ -849.761,97` (`34` em `0,90`, `12` em `0,80`, `9` em `0,70`, `1` em `0,60`, `11` em `0,40`; o Grupo 3 não possui faixas de bônus `> 1,00`)
  - **Faturas neutras (`FNS = 1,00`):** `446` faturas (`86,9%`)
- **Saldo líquido (Total de `TMAE` nas 34 equipes):** **`R$ -849.761,97`** (`16` equipes com TMAE negativo somando `R$ -849.761,97`; `0` positivas; `18` equipes com `TMAE = R$ 0,00`).

#### Ajuste de parametrização aplicado ao Grupo 3

- **Habilitação da aplicação financeira do `IEQDEP`:** na configuração inicial do contrato `03438/2023`, o Grupo 3 (`nu_tipo_grupo = 64`) estava com `ic_aplica_indicador = 'N'` para o `IEQDEP (21)` em `gcttb115`, razão pela qual nenhum desconto de FNS era aplicado aos termos (`TMAE = R$ 0,00` na primeira simulação). Após a habilitação, o FNS passou a ser aplicado sobre as `513` faturas elegíveis, fazendo com que o total de TMAEs (`R$ -849.761,97`) coincida integralmente com os descontos brutos das `67` faturas com `FNS < 1,00`.

#### Composição de serviços da amostra do Grupo 3 (`5.629` registros — `91,0%` no FNS)

| Tipo de Serviço | Compõe FNS (`03438/2023`) | Registros na Amostra | % Amostra |
|---|:---:|---:|---:|
| Testes Eventuais | **Sim** | 4.077 | 72,4% |
| Manutenção da Biblioteca de Testes | **Sim** | 436 | 7,7% |
| Apoio a Homologação | **Sim** | 369 | 6,6% |
| Teste Pós Integração | **Sim** | 239 | 4,2% |
| **Subtotal FNS** | **Sim** | **5.121** | **91,0%** |
| Manutenção Evolutiva | Não | 352 | 6,3% |
| Manutenção Adaptativa | Não | 95 | 1,7% |
| Serviço Técnico Especializado | Não | 61 | 1,1% |
| **Subtotal Fora FNS** | **Não** | **508** | **9,0%** |
| **TOTAL** | — | **5.629** | **100,0%** |

#### Equipes com `TMAE ≠ R$ 0,00` no Grupo 3 (`16` equipes; `18` equipes em `R$ 0,00`)

| Equipe | Pago Acumulado | Termo Simulado | TMAE Simulado | % Var. | Faturas c/ `FNS < 1,00` | Origem Principal |
|---|---:|---|---:|---:|:---:|---|
| `BRE202600244` | R$ 1.295.718,61 | `TMAE012638` | **R$ -291.649,22** | -22,5% | 4 | Habilitação de FNS (menor faixa `0,40`) + `2` sol. sem data efetiva (seção 6.2) |
| `BRE202500172` | R$ 812.474,10 | `TMAE012634` | **R$ -150.786,74** | -18,6% | 13 | Habilitação de FNS no Grupo 3 (menor faixa `0,70`) |
| `BRE202300206` | R$ 3.408.994,66 | `TMAE012628` | **R$ -98.953,03** | -2,9% | 6 | Habilitação de FNS no Grupo 3 (menor faixa `0,40`) |
| `BRE202300288` | R$ 3.178.194,23 | `TMAE012632` | **R$ -62.843,18** | -2,0% | 2 | Habilitação de FNS (menor faixa `0,40`) + `13` sol. sem data efetiva (seção 6.2) |
| `BRE202500114` | R$ 1.123.574,77 | `TMAE012633` | **R$ -49.753,32** | -4,4% | 1 | Habilitação de FNS (menor faixa `0,40`) + `2` sol. sem data efetiva (seção 6.2) |
| `BRE202300267` | R$ 805.594,44 | `TMAE012631` | **R$ -46.379,80** | -5,8% | 11 | Habilitação de FNS no Grupo 3 (menor faixa `0,80`) |
| `BRE202500443` | R$ 392.596,35 | `TMAE012635` | **R$ -36.485,77** | -9,3% | 2 | Habilitação de FNS (menor faixa `0,40`) + `16` sol. sem data efetiva (seção 6.2) |
| `RJE202600006` | R$ 110.286,53 | `TMAE012641` | **R$ -29.851,99** | -27,1% | 3 | Habilitação de FNS (menor faixa `0,40`) + `1` sol. sem data efetiva (seção 6.2) |
| `RJE202300078` | R$ 657.439,09 | `TMAE012640` | **R$ -24.760,73** | -3,8% | 9 | Habilitação de FNS no Grupo 3 (menor faixa `0,70`) |
| `BRE202300223` | R$ 589.571,70 | `TMAE012629` | **R$ -21.439,35** | -3,6% | 6 | Habilitação de FNS no Grupo 3 (menor faixa `0,60`) |
| `SPE202300125` | R$ 365.980,19 | `TMAE012642` | **R$ -11.768,22** | -3,2% | 3 | Habilitação de FNS (menor faixa `0,80`) + `2` sol. sem data efetiva (seção 6.2) |
| `BRE202500561` | R$ 353.032,20 | `TMAE012636` | **R$ -11.158,96** | -3,2% | 3 | Habilitação de FNS (menor faixa `0,40`) + `3` sol. sem data efetiva (seção 6.2) |
| `BRE202500584` | R$ 969.644,61 | `TMAE012637` | **R$ -8.292,22** | -0,9% | 1 | Habilitação de FNS (menor faixa `0,90`) + `3` sol. sem data efetiva (seção 6.2) |
| `BRE202300226` | R$ 458.666,42 | `TMAE012630` | **R$ -3.076,05** | -0,7% | 1 | Habilitação de FNS no Grupo 3 (menor faixa `0,90`) |
| `RJE202300036` | R$ 430.149,52 | `TMAE012639` | **R$ -1.538,03** | -0,4% | 1 | Habilitação de FNS no Grupo 3 (menor faixa `0,90`) |
| `SPE202400053` | R$ 63.206,39 | `TMAE012643` | **R$ -1.025,35** | -1,6% | 1 | Habilitação de FNS no Grupo 3 (menor faixa `0,80`) |
| **Subtotal (16)** | **R$ 15.015.123,79** | — | **R$ -849.761,97** | **-5,7%** | **67** | — |
| Demais `18` equipes | R$ 6.016.387,80 | — | R$ 0,00 | 0,0% | 0 | `100%` em `FNS = 1,00` |
| **TOTAL (34)** | **R$ 21.031.511,59** | — | **R$ -849.761,97** | **-4,04%** | **67** | — |

---

### 6.2. Qualidade de Dados na Amostra do Grupo 3 (`48` Itens Sem Data Efetiva e `92` Entregas Fora de `gcttb192`)

- **Solicitações finalizadas sem data efetiva de entrega (`48` solicitações em `9` equipes):** itens elegíveis ao FNS em situação final (`42` em `Concluído`, `4` em `Pronto` e `2` em `Aceito`) sem `dh_efetiva` preenchida:

| Equipe | Qtd. Amostra (Distintas) | Situação | Solicitações Afetadas (Sem Data Efetiva) | Período Data Prevista | TMAE Simulado |
|---|:---:|---|---|---|---:|
| `BRE202500443` | 16 (16) | `Concluído` (16) | `STRY00015245`, `STRY00015246`, `STRY00019691`, `STRY00021013`, `STRY00021037` e `+11` | 03/07/2026 a 28/07/2026 | R$ -36.485,77 |
| `BRE202300288` | 13 (13) | `Concluído` (13) | `STRY00018588`, `STRY00019117`, `STRY00018596`, `STRY00018594`, `STRY00013298` e `+8` | 04/07/2026 a 25/07/2026 | R$ -62.843,18 |
| `BRE202300170` | 6 (6) | `Concluído` (6) | `STRY00018993`, `STRY00018994`, `STRY00018992`, `STRY00024099`, `STRY00018969` e `+1` | 04/07/2026 a 17/07/2026 | R$ 0,00 |
| `BRE202500561` | 3 (3) | `Pronto` (3) | `STRY0034639`, `STRY0010696`, `STRY0010699` | 26/07/2026 a 26/07/2026 | R$ -11.158,96 |
| `BRE202500584` | 3 (3) | `Concluído` (3) | `STRY0002459`, `STRY0002250`, `STRY00051324` | 26/07/2026 a 28/07/2026 | R$ -8.292,22 |
| `BRE202500114` | 2 (2) | `Concluído` (2) | `STRY00034465`, `STRY00045495` | 16/07/2026 a 23/07/2026 | R$ -49.753,32 |
| `BRE202600244` | 2 (2) | `Concluído` (1), `Pronto` (1) | `STRY00038666`, `STRY00041874` | 20/07/2026 a 20/08/2026 | R$ -291.649,22 |
| `SPE202300125` | 2 (2) | `Aceito` (2) | `21385067`, `20926750` | 12/01/2024 a 23/02/2024 | R$ -11.768,22 |
| `RJE202600006` | 1 (1) | `Concluído` (1) | `STRY00071322` | 12/08/2026 a 12/08/2026 | R$ -29.851,99 |
| **TOTAL (9)** | **48 (48)** | — | — | — | — |

- **Entregas com situação fora de `gcttb192_servico_contratado` (`92` solicitações em `10` equipes):** solicitações com `dh_efetiva` preenchida em situações não contratadas (`12-Cancelado`, `435-Adiado`, `483-Novo`), gerando `43` faturas com `entregues > contratados` (maiores volumes em `RJE202300036` (36), `BRE202300206` (14), `BRE202300219` (14), `BRE202300226` (10), `SPE202400053` (8)).

### 6.3. Pontos de Ação e Verificação Negocial Recomendados (Grupo 3)

1. **Confirmação contratual da habilitação financeira do `IEQDEP` no Grupo 3 (`R$ -849.761,97`):** confirmar a ativação da aplicação do FNS para o grupo `64`, com destaque para `BRE202600244` (`R$ -291.649,22`), `BRE202500172` (`R$ -150.786,74`) e `BRE202300206` (`R$ -98.953,03`).
2. **Saneamento da data efetiva de entrega nas `48` solicitações da seção 6.2**, especialmente nas `8` equipes com TMAE negativo afetadas (`BRE202600244`, `BRE202300288`, `BRE202500114`, `BRE202500443`, `RJE202600006`, `SPE202300125`, `BRE202500561` e `BRE202500584`).
3. **Verificação das `92` solicitações com `dh_efetiva` preenchida em situações `Cancelado`/`Adiado`/`Novo`.**

---

## 7. Análise de Indicadores, Parametrização e Dados — Grupo 4 (46 Equipes)

### 7.1. Resumo Executivo

A validação das **46 equipes do Grupo 4** (ajustes `654396` a `654441`, `Julho/2023` a `Novembro/2026`, `748` faturas habilitadas com `IEQDEP` calculado e `5.054` registros de solicitações na amostra — `4.484` compondo o FNS) foi concluída com **100% de aderência** de cálculo em `IEQQL` (`748/748`), `IEQQPZ` (`748/748`), `IEQQET` (`748/748`), `IEQDES` (`748/748`), `IEQDEP` (`748/748`) e `vw052` (`46/46`), resultando em **`4` equipes `OK`**, **`42` em `ALERTA`** e **`0` erros**, com saldo líquido de **`R$ -806.451,55`** em termos de ajuste (`TMAE`), equivalente a **`-1,57%`** sobre o total pago acumulado:

- **Total pago acumulado (antes da simulação):** `R$ 51.370.334,98`
- **Total recalculado após aplicação do FNS (geral):** `R$ 50.563.883,43`
- **Valor-base das 748 faturas habilitadas com `IEQDEP`:** `R$ 52.787.367,58`
- **Recalculado das 748 faturas habilitadas com `IEQDEP`:** `R$ 50.447.116,49`
  - **Descontos brutos de FNS (`166` faturas com `FNS < 1,00`):** `R$ -2.340.251,09` (`95` em `0,90`, `45` em `0,80`, `6` em `0,70`, `13` em `0,60`, `1` em `0,50`, `6` em `0,40`; o Grupo 4 não possui faixas de bônus `> 1,00`)
  - **Faturas neutras (`FNS = 1,00`):** `582` faturas (`77,8%`)
- **Saldo líquido (Total de `TMAE` nas 46 equipes):** **`R$ -806.451,55`** (`13` equipes com TMAE positivo somando `R$ +295.161,38`; `14` equipes com TMAE negativo somando `R$ -1.101.612,93`; `19` equipes com `TMAE = R$ 0,00`).

#### Composição de serviços da amostra do Grupo 4 (`5.054` registros — `88,7%` no FNS)

| Tipo de Serviço | Compõe FNS (`03438/2023`) | Registros na Amostra | % Amostra |
|---|:---:|---:|---:|
| Serviço de Análise de Negócio | **Sim** | 2.293 | 45,4% |
| Apoio à Gestão de Projetos | **Sim** | 746 | 14,8% |
| Apoio a Arquitetura de Software | **Sim** | 406 | 8,0% |
| Serviço de Configuração de Mudança | **Sim** | 274 | 5,4% |
| Serviços de Scrum Master | **Sim** | 227 | 4,5% |
| Serviço Técnico Especializado - Contrato Ágil | **Sim** | 210 | 4,2% |
| Serviço de Coach Ágil | **Sim** | 152 | 3,0% |
| Serviço de Apoio à Experiência do Usuário | **Sim** | 55 | 1,1% |
| Serviço de Análise de Banco de Dados | **Sim** | 53 | 1,0% |
| Serviço de Análise de Dados | **Sim** | 41 | 0,8% |
| Serviço de Manutenção de Ambiente | **Sim** | 13 | 0,3% |
| Serviço de Apoio à Segurança | **Sim** | 10 | 0,2% |
| Serviço de Apoio ao Planejamento | **Sim** | 4 | 0,1% |
| **Subtotal FNS** | **Sim** | **4.484** | **88,7%** |
| Manutenção Evolutiva | Não | 415 | 8,2% |
| Serviço Técnico Especializado | Não | 89 | 1,8% |
| Manutenção Adaptativa | Não | 66 | 1,3% |
| **Subtotal Fora FNS** | **Não** | **570** | **11,3%** |
| **TOTAL** | — | **5.054** | **100,0%** |

#### Equipes com `TMAE ≠ R$ 0,00` no Grupo 4 (`27` equipes; `19` equipes em `R$ 0,00`)

Dos `R$ -1.101.612,93` em TMAEs negativos no Grupo 4, **`R$ -791.130,19` (`71,8%`)** decorrem de **5 equipes** com ajustes de `Novembro/2026` (`652xxx`) sem aplicação do FNS nos termos fictícios (`30` faturas). Os `13` TMAEs positivos (`R$ +295.161,38`) decorrem da apuração do `IEQQET` (peso `2,0`) e da atualização do `IEQDES` após o processamento do Grupo 1:

| Equipe | Pago Acumulado | Termo Simulado | TMAE Simulado | % Var. | Ajuste Anterior | Origem Principal |
|---|---:|---|---:|---:|---|---|
| `BRE202300268` | R$ 2.189.086,94 | `TMAE012607` | **R$ +60.734,90** | 2,8% | `644158` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `SPE202400047` | R$ 483.304,57 | `TMAE012627` | **R$ +59.628,84** | 12,3% | `644208` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202300207` | R$ 5.856.752,40 | `TMAE012603` | **R$ +48.018,97** | 0,8% | `650421` (22/09/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202300284` | R$ 1.116.114,73 | `TMAE012608` | **R$ +29.980,59** | 2,7% | `644167` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202300227` | R$ 1.591.707,32 | `TMAE012606` | **R$ +26.533,94** | 1,7% | `648773` (20/07/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202400007` | R$ 267.660,68 | `TMAE012613` | **R$ +16.528,46** | 6,2% | `644191` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202300291` | R$ 602.832,95 | `TMAE012610` | **R$ +14.756,98** | 2,4% | `644174` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202300171` | R$ 1.773.734,06 | `TMAE012601` | **R$ +11.534,82** | 0,7% | `650905` (20/10/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `SPE202300126` | R$ 1.042.822,30 | `TMAE012624` | **R$ +9.880,28** | 0,9% | `644081` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `SPE202300131` | R$ 252.133,09 | `TMAE012625` | **R$ +8.084,23** | 3,2% | `644084` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202300382` | R$ 1.090.784,56 | `TMAE012611` | **R$ +3.952,11** | 0,4% | `644187` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202400005` | R$ 441.995,76 | `TMAE012612` | **R$ +3.345,04** | 0,8% | `644190` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `BRE202300212` | R$ 434.118,08 | `TMAE012604` | **R$ +2.182,22** | 0,5% | `644131` (03/06/2026) | Apuração do `IEQQET` (peso `2,0`) e atualização de `IEQDES` |
| `SPE202300150` | R$ 202.403,10 | `TMAE012626` | **R$ -1.756,49** | -0,9% | `644102` (03/06/2026) | Atualização de `IEQDES` e faturas posteriores ao ajuste anterior |
| `BRE202300191` | R$ 477.264,58 | `TMAE012602` | **R$ -1.976,06** | -0,4% | `644121` (03/06/2026) | Atualização de `IEQDES` e faturas posteriores ao ajuste anterior |
| `BRE202500347` | R$ 410.658,41 | `TMAE012616` | **R$ -2.227,82** | -0,5% | `644242` (03/06/2026) | Atualização de `IEQDES` e faturas posteriores ao ajuste anterior |
| `BRE202300224` | R$ 751.478,82 | `TMAE012605` | **R$ -6.873,97** | -0,9% | `650297` (18/09/2026) | Atualização de `IEQDES` e faturas posteriores ao ajuste anterior |
| `BRE202500115` | R$ 1.012.919,27 | `TMAE012614` | **R$ -12.306,03** | -1,2% | `650866` (20/10/2026) | Atualização de `IEQDES` e faturas posteriores ao ajuste anterior |
| `BRE202500295` | R$ 352.381,38 | `TMAE012615` | **R$ -22.278,16** | -6,3% | `649665` (21/08/2026) | `3` solicitações sem data efetiva (seção 7.2) e atualização de `IEQDES` |
| `BRE202500439` | R$ 732.777,48 | `TMAE012617` | **R$ -22.278,16** | -3,0% | `644247` (03/06/2026) | `8` solicitações sem data efetiva (seção 7.2) e atualização de `IEQDES` |
| `RJE202300028` | R$ 2.945.834,43 | `TMAE012622` | **R$ -56.953,22** | -1,9% | `650500` (26/09/2026) | Atualização de `IEQDES` e faturas posteriores ao ajuste anterior |
| `BRE202600204` | R$ 335.641,47 | `TMAE012620` | **R$ -57.438,91** | -17,1% | `652646` (27/11/2026) | Reaplicação de FNS em `2` fat. do lote `Novembro/2026` + `2` sol. sem data efetiva |
| `BRE202500582` | R$ 883.842,10 | `TMAE012618` | **R$ -88.018,46** | -10,0% | `652265` (23/11/2026) | Reaplicação de FNS em `3` fat. do lote `Novembro/2026` |
| `RJE202300037` | R$ 2.083.518,06 | `TMAE012623` | **R$ -117.506,02** | -5,6% | `652619` (26/11/2026) | Reaplicação de FNS em `9` fat. do lote `Novembro/2026` + `4` sol. sem data efetiva |
| `BRE202300289` | R$ 7.676.061,40 | `TMAE012609` | **R$ -183.832,83** | -2,4% | `648181` (10/07/2026) | `14` solicitações sem data efetiva (seção 7.2) e atualização de `IEQDES` |
| `BRE202600025` | R$ 1.626.283,97 | `TMAE012619` | **R$ -247.056,55** | -15,2% | `652082` (18/11/2026) | Reaplicação de FNS em `11` fat. do lote `Novembro/2026` + `1` sol. sem data efetiva |
| `BRE202600242` | R$ 1.652.956,45 | `TMAE012621` | **R$ -281.110,25** | -17,0% | `652134` (19/11/2026) | Reaplicação de FNS em `5` fat. do lote `Novembro/2026` + `1` sol. sem data efetiva |
| **Subtotal (27)** | **R$ 38.287.068,34** | — | **R$ -806.451,55** | **-2,1%** | — | — |
| Demais `19` equipes | R$ 13.083.266,64 | — | R$ 0,00 | 0,0% | — | Sem variação financeira |
| **TOTAL (46)** | **R$ 51.370.334,98** | — | **R$ -806.451,55** | **-1,57%** | — | — |

---

### 7.2. Qualidade de Dados na Amostra do Grupo 4 (`35` Itens Sem Data Efetiva e `116` Entregas Fora de `gcttb192`)

- **Solicitações finalizadas sem data efetiva de entrega (`35` solicitações em `8` equipes):** itens elegíveis ao FNS em situação final (`31` em `Concluído`, `2` em `Aceito` e `2` em `Pronto`) sem `dh_efetiva` preenchida:

| Equipe | Qtd. Amostra (Distintas) | Situação | Solicitações Afetadas (Sem Data Efetiva) | Período Data Prevista | TMAE Simulado |
|---|:---:|---|---|---|---:|
| `BRE202300289` | 14 (14) | `Concluído` (13), `Aceito` (1) | `STRY00013263`, `STRY00018589`, `STRY00013271`, `STRY00018588`, `STRY00018594` e `+9` | 04/07/2026 a 25/07/2026 | R$ -183.832,83 |
| `BRE202500439` | 8 (8) | `Concluído` (8) | `STRY00015245`, `STRY00015246`, `STRY00021037`, `STRY00019946`, `STRY00019691` e `+3` | 03/07/2026 a 24/07/2026 | R$ -22.278,16 |
| `RJE202300037` | 4 (4) | `Concluído` (4) | `STRY00029558`, `STRY00029516`, `STRY00029456`, `STRY00040901` | 13/07/2026 a 21/07/2026 | R$ -117.506,02 |
| `BRE202500295` | 3 (3) | `Pronto` (1), `Aceito` (1), `Concluído` (1) | `STRY00037555`, `25395278`, `STRY00052416` | 20/07/2026 a 29/07/2026 | R$ -22.278,16 |
| `BRE202300171` | 2 (2) | `Concluído` (2) | `STRY00018994`, `STRY00018993` | 04/07/2026 a 04/07/2026 | R$ +11.534,82 |
| `BRE202600204` | 2 (2) | `Concluído` (2) | `STRY00030166`, `STRY00048058` | 13/07/2026 a 27/07/2026 | R$ -57.438,91 |
| `BRE202600025` | 1 (1) | `Concluído` (1) | `STRY00056955` | 31/08/2026 a 31/08/2026 | R$ -247.056,55 |
| `BRE202600242` | 1 (1) | `Pronto` (1) | `STRY00041874` | 20/08/2026 a 20/08/2026 | R$ -281.110,25 |
| **TOTAL (8)** | **35 (35)** | — | — | — | — |

- **Entregas com situação fora de `gcttb192_servico_contratado` (`116` solicitações em `13` equipes):** solicitações com `dh_efetiva` preenchida em situações não contratadas (`12-Cancelado`, `435-Adiado`, `483-Novo`), gerando `55` faturas com `entregues > contratados` (maiores volumes em `BRE202300207` (43), `RJE202300037` (31), `BRE202300239` (13), `BRE202300227` (10), `BRE202300220` (5)).

### 7.3. Observações de Apuração no Grupo 4

1. **Registros de ajustes anteriores na `gctvw052` para `IEQDES` (`40` de `46` equipes / `192` alertas):** em competências de `Fevereiro/2024` a `Fevereiro/2026`, a `gctvw052` incluiu registros de ajustes anteriores de `13` equipes vinculadas (com maior recorrência de `BRE202300243`, `BRE202300217`, `BRE202400053` e `BRE202400140`), gerando diferença máxima de `0,04477` na média do `IEQDES` (`BRE202300133`, fatura `6435`, `Setembro/2025`: `0,83497` com registros anteriores vs `0,87974` sem eles).
2. **Faturas com `IEQDEP` composto exclusivamente por `IEQDES` (`30` de `46` equipes):** em competências sem entregas/contratações elegíveis nos indicadores `IEQQL`, `IEQQPZ` e `IEQQET`, o `IEQDES` (peso `3,0/10,0`) passou a representar `100%` do peso efetivo do `IEQDEP`.

### 7.4. Pontos de Ação e Verificação Negocial Recomendados (Grupo 4)

1. **Conferência das `5` equipes do lote de `Novembro/2026` (`R$ -791.130,19`):** validar a reaplicação do FNS em `BRE202600242` (`R$ -281.110,25`), `BRE202600025` (`R$ -247.056,55`), `RJE202300037` (`R$ -117.506,02`), `BRE202500582` (`R$ -88.018,46`) e `BRE202600204` (`R$ -57.438,91`).
2. **Saneamento da data efetiva de entrega nas `35` solicitações da seção 7.2**, com destaque para `BRE202300289` (`14` itens, `TMAE = R$ -183.832,83`), `BRE202500439` (`8` itens, `TMAE = R$ -22.278,16`) e `RJE202300037` (`4` itens).
3. **Avaliação dos registros anteriores na `gctvw052` para `IEQDES` (`40` equipes):** verificar se alguma das `192` ocorrências alterou a faixa `vr_faixa_fns` após o reprocessamento do Grupo 1.

---

## 8. Consolidado Geral — Contrato 03438/2023 (212 Equipes)

Com a conclusão da simulação e validação dos quatro grupos (`G1`, `G2`, `G3` e `G4` — incluindo a habilitação financeira do `IEQDEP` no Grupo 3 nos ajustes `654442` a `654475`), foram auditadas integralmente todas as **212 equipes** faturadas do contrato `03438/2023` (`2.842` faturas habilitadas com `IEQDEP` calculado), resultando em saldo líquido consolidado de **`R$ -8.505.333,34`** (`-4,91%` sobre `R$ 173.081.472,80` pagos):

| Grupo | Equipes Validadas | Faturas c/ `IEQDEP` | Pago Acumulado | Recalculado (Geral) | TMAE Positivos (Qtd.) | TMAE Negativos (Qtd.) | Equipes `R$ 0,00` | Saldo Líquido (`TMAE`) | % Var. |
|---|:---:|:---:|---:|---:|---:|---:|:---:|---:|---:|
| Grupo 1 | 89 | 957 | R$ 62.781.654,54 | R$ 56.155.323,51 | R$ +115.769,86 (5) | R$ -6.742.100,89 (39) | 45 | **R$ -6.626.331,03** | -10,55% |
| Grupo 2 | 43 | 624 | R$ 37.897.971,69 | R$ 37.675.182,89 | R$ +156.296,59 (8) | R$ -379.085,39 (8) | 27 | **R$ -222.788,79** | -0,59% |
| Grupo 3 | 34 | 513 | R$ 21.031.511,59 | R$ 20.181.749,63 | R$ 0,00 (0) | R$ -849.761,97 (16) | 18 | **R$ -849.761,97** | -4,04% |
| Grupo 4 | 46 | 748 | R$ 51.370.334,98 | R$ 50.563.883,43 | R$ +295.161,38 (13) | R$ -1.101.612,93 (14) | 19 | **R$ -806.451,55** | -1,57% |
| **TOTAL** | **212** | **2.842** | **R$ 173.081.472,80** | **R$ 164.576.139,46** | **R$ +567.227,83 (26)** | **R$ -9.072.561,17 (77)** | **109** | **R$ -8.505.333,34** | **-4,91%** |

### 8.1. Ações Recomendadas para Redução dos Descontos (Contrato 03438/2023)

Dos **`R$ -9.072.561,17`** em termos de ajuste negativos apurados nas `77` equipes com desconto simulado no contrato `03438/2023`, as frentes abaixo concentram os principais pontos de revisão cadastral e saneamento de dados:

| Ação Recomendada | Grupos / Equipes Afetadas | Valor Associado (TMAE) | Efeito Esperado |
|---|---|---:|---|
| **1. Regularizar contagens de PF nas `15` equipes com `PF = 0,00` em 100% dos ciclos** | Grupo 1 (`13` equipes de `2026` e `2` de `2025`, destaque `BRE202600245`, `BRE202600243`, `BRE202600339`, `BRE202600412`) | **R$ -3.543.228,26** | Eleva `IEQPR` acima de `0,00` nos ciclos regulares, reduzindo diretamente as faixas de desconto nas faturas de `2025`–`2026`. |
| **2. Conferir o lote de `Novembro/2026` (`652xxx`) sem aplicação de FNS nos termos fictícios** | G1 (`10` eq.), G2 (`BRE202500348`) e G4 (`5` eq.) — total de `16` equipes (`166` faturas) | **R$ -3.690.452,55** *(parcela negativa; `+R$ 113.644,95` em `4` eq. de G1)* | Confirma a reaplicação do FNS e permite revisar a base de PF/solicitações nas equipes de maior desconto (`BRE202300205`, `RJE202300020`, `BRE202600308`, `BRE202600242`, `BRE202600025`). |
| **3. Validar a habilitação financeira do `IEQDEP` no Grupo 3** | Grupo 3 (`16` equipes com desconto, destaque `BRE202600244`, `BRE202500172`, `BRE202300206`) | **R$ -849.761,97** | Alinha o Grupo 3 aos demais grupos do contrato, condicionado à confirmação negocial e ao saneamento das solicitações sem data efetiva. |
| **4. Revisar os `26` ciclos vazios e `119` ciclos com `PF = 0,00` nas demais equipes de G1** | Grupo 1 (`19` equipes da seção 2.3, destaque `BRE202300278`, `BRE202300271`, `BRE202300306`, `RJE202300093`) | **R$ -475.891,23** | Vinculação de solicitações ou complemento de PF evita `IEQPR = 0,00` e sua propagação na janela móvel de 3 meses. |
| **5. Preencher a data efetiva de entrega nas `139` solicitações finalizadas sem `dh_efetiva`** | G2 (`9` eq., `56` itens), G3 (`9` eq., `48` itens) e G4 (`8` eq., `35` itens) — destaque `BRE202300289`, `BRE202300287`, `BRE202300288`, `BRE202500443` | *(integrado aos TMAEs de G2/G3/G4)* | Restabelece a contabilização das entregas em `IEQQET`, `IEQQL` e `IEQQPZ`, evitando reduções de `IEQDEP` nos meses de `Julho/2026` a `Novembro/2026`. |
| **6. Revisar `261` entregas com `dh_efetiva` em situações fora de `gcttb192` e vigência da `RJE202400014`** | G2 (`53` itens), G3 (`92` itens), G4 (`116` itens) e G1 (`RJE202400014` ciclo `21`) | *(sem erro de cálculo)* | Saneia registros `Cancelado`/`Adiado`/`Novo` com data efetiva preenchida e a vigência do ciclo `21` em `Maio/2024`. |
