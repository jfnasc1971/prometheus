# Contratos Afetados pela Publicação de `gctfn308` e `gctfn337` sem Carga de `gcttb191_servico_entregue`

**Demanda:** `STRY00146860`  
**Data de referência da consulta:** `06/12/2026`  
**Indicador impactado:** `19 — IEQQET (Estoque do Serviço)`  
**Critério de classificação (Ativo / Inativo):** vigência contratual conforme `gct.gctvw031_controle_contrato` (`dt_inicio_compromisso <= CURRENT_DATE <= dt_final_compromisso`).

---

## Contexto Técnico do Impacto

Com a alteração nas funções `gct.gctfn308_indicador_estoque` (faturamento) e `gct.gctfn337_indicador_estoque_ajuste` (ajuste), o numerador (`qtTotalEntregaNoPeriodo`) do indicador `IEQQET` passa a filtrar `s.nu_situacao_solicitacao` pela tabela `gct.gcttb191_servico_entregue`, de forma simétrica ao filtro já existente no denominador (`qtTotalContratados`) pela tabela `gct.gcttb192_servico_contratado`.

- **Impacto direto (`gcttb192 > 0` e `gcttb191 = 0`):** sempre que houver solicitações contratadas no período (`qtTotalContratados > 0`), o numerador retornará `0` e o indicador `IEQQET` será calculado como **`0,00`** em faturamentos novos (`gctfn308`) ou em reprocessamentos de ajuste (`gctfn337`).
- **Panorama em produção (antes da aplicação dos scripts DML da `STRY00146860`):** existem **`11` contratos** com `gcttb192 > 0` e `gcttb191 = 0`, sendo **`8` ativos** e **`3` inativos** (incluindo o contrato `04012/2025`, cuja vigência encerrou em `02/12/2026` e que já possui scripts DML preparados na `STRY00146860`).
- **Observação sobre o contrato `03034/2023` (`nu_contrato = 849`, ativo):** em produção encontra-se originalmente com `gcttb192 = 0` e `gcttb191 = 0`; na entrega da `STRY00146860` recebe carga simultânea de `110` registros em `gcttb192` e `110` em `gcttb191` (grupos `63`, `64`, `65`, `87` e `97`). Caso o script de `gcttb192` seja aplicado sem o respectivo script de `gcttb191`, também terá o `IEQQET` zerado.

---

## 1. Contratos Ativos Afetados (`8` contratos com `gcttb192 > 0` e `gcttb191 = 0`)

Todos os contratos abaixo estão vigentes em `06/12/2026`, possuem `ic_hblta_clclo_indicador = 'S'` e contam com registros em `gcttb192_servico_contratado` e `0` registros em `gcttb191_servico_entregue`. Nenhum deles possui script de carga de `gcttb191` pronto no escopo atual da `STRY00146860`.

### 1.1. Resumo por Contrato (Ativos)

| `nu_contrato` | Contrato | Fornecedor | Vigência | Grupos `192 > 0` | Reg. `192` | Reg. `191` | Equipes nos grupos (Ativas / Concl. / Excl.) | Hist. `IEQQET` (`gcttb172` não nulos / total) |
|---:|---|---|---|:---:|---:|---:|:---:|:---:|
| `1050` | `07013/2026` | DIGISYSTEM SERVIÇOS ESPECIALIZADOS LTDA | `03/08/2026` a `02/08/2029` | 4 | 60 | 0 | 30 (`29` / `1` / `0`) | `8 / 29` |
| `1042` | `01003/2026` | Indra Brasil Soluções e Serviços Tecnológicos S/A | `12/02/2026` a `11/02/2029` | 1 | 14 | 0 | 1 (`1` / `0` / `0`) | `0 / 0` |
| `1012` | `8138/2025` | CPQD - Centro de Pesquisa | `31/08/2025` a `31/08/2028` | 2 | 28 | 0 | 2 (`2` / `0` / `0`) | `19 / 94` |
| `889` | `7628/2023` | M.I. MONTREAL INFORMÁTICA S/A | `20/09/2023` a `19/09/2027` | 1 | 14 | 0 | 22 (`7` / `14` / `1`) | `1 / 2.024` |
| `1021` | `07874/2025` | FÓTON INFORMÁTICA S/A | `21/07/2025` a `20/07/2027` | 1 | 16 | 0 | 1 (`1` / `0` / `0`) | `0 / 118` |
| `1006` | `03463/2025` | FÓTON INFORMÁTICA S/A | `14/04/2025` a `13/04/2027` | 3 | 49 | 0 | 3 (`3` / `0` / `0`) | `0 / 0` |
| `1044` | `2722/2026` | TO BRASIL | `13/04/2026` a `12/04/2027` | 1 | 15 | 0 | 1 (`1` / `0` / `0`) | `9 / 26` |
| `1002` | `00256/2025` | TO BRASIL | `26/03/2025` a `25/03/2027` | 2 | 30 | 0 | 7 (`6` / `1` / `0`) | `1 / 414` |

> **Total (Ativos sem carga de `gcttb191`):** `8` contratos, `15` pares contrato/grupo, `226` registros em `gcttb192`, `0` registros em `gcttb191`, `67` equipes vinculadas (`50` ativas, `16` concluídas, `1` excluída).

### 1.2. Detalhamento por Grupo (Ativos)

| Contrato (`nu_contrato`) | Grupo (`nu_tipo_grupo`) | `gcttb192` | Contém `Implantado (475)` / `Aceito (433)` em `192` | `gcttb191` | Equipes (Ativas / Concl. / Excl.) | Hist. `gcttb172` (não nulos / total) |
|---|---|---:|:---:|---:|:---:|:---:|
| `07013/2026` (`1050`) | `63` — Equipes de Grupo 02 | 15 | Não / Não | 0 | 15 (`14` / `1` / `0`) | `8 / 15` |
| `07013/2026` (`1050`) | `64` — Equipes de Grupo 03 | 15 | Não / Não | 0 | 7 (`7` / `0` / `0`) | `0 / 6` |
| `07013/2026` (`1050`) | `65` — Equipes de Grupo 04 | 15 | Não / Não | 0 | 7 (`7` / `0` / `0`) | `0 / 7` |
| `07013/2026` (`1050`) | `147` — Equipes de Grupo 04-A | 15 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `0 / 1` |
| `01003/2026` (`1042`) | `163` — Grupo 3 - Especialistas | 14 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `0 / 0` |
| `8138/2025` (`1012`) | `62` — Equipes de Grupo 01 | 14 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `17 / 71` |
| `8138/2025` (`1012`) | `63` — Equipes de Grupo 02 | 14 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `2 / 23` |
| `7628/2023` (`889`) | `119` — Serviços de Arquitetura | 14 | Não / Não | 0 | 22 (`7` / `14` / `1`) | `1 / 2.024` |
| `07874/2025` (`1021`) | `152` — Experiência do Cliente (CX) | 16 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `0 / 118` |
| `03463/2025` (`1006`) | `152` — Experiência do Cliente (CX) | 16 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `0 / 0` |
| `03463/2025` (`1006`) | `153` — Experiência do Usuário (UX) | 15 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `0 / 0` |
| `03463/2025` (`1006`) | `154` — CX/UX Writer | 18 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `0 / 0` |
| `2722/2026` (`1044`) | `170` — Grupo 1 - Serviço de Desenvolvimento | 15 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `9 / 26` |
| `00256/2025` (`1002`) | `62` — Equipes de Grupo 01 | 15 | Não / Não | 0 | 6 (`5` / `1` / `0`) | `1 / 336` |
| `00256/2025` (`1002`) | `63` — Equipes de Grupo 02 | 15 | Não / Não | 0 | 1 (`1` / `0` / `0`) | `0 / 78` |

> **Observação:** Em todos os `8` contratos ativos listados acima, as situações `475` (`Implantado`) e `433` (`Aceito`) não constam na parametrização atual de `gcttb192_servico_contratado`. Recomenda-se validar com os respectivos gestores se `gcttb191_servico_entregue` deve espelhar os registros atuais de `gcttb192` ou receber a lista completa de `22` situações.

### 1.3. Contrato Ativo no Escopo da `STRY00146860` (Scripts Prontos)

| `nu_contrato` | Contrato | Fornecedor | Vigência | Grupos `IEQQET` | Reg. `192` (Prod. / Script) | Reg. `191` (Prod. / Script) | Equipes nos grupos (Ativas / Concl. / Excl.) | Observação |
|---:|---|---|---|:---:|:---:|:---:|:---:|---|
| `849` | `03034/2023` | FÓTON INFORMÁTICA S/A | `18/04/2023` a `17/04/2027` | 5 (`63`, `64`, `65`, `87`, `97`) | `0` / `110` | `0` / `110` | 147 (`18` / `120` / `9`) | Aplicar `03034_2023/01` e `02` em conjunto antes ou junto com `gctfn308`/`gctfn337` |

---

## 2. Contratos Inativos Afetados (`3` contratos com `gcttb192 > 0` e `gcttb191 = 0` em Produção)

Os contratos abaixo estão com a vigência encerrada em `06/12/2026` (sem faturamento corrente previsto), porém possuem `gcttb192 > 0` em produção e seriam afetados caso seja executado qualquer **ajuste retroativo** via `gctfn337_indicador_estoque_ajuste` sem a carga prévia de `gcttb191_servico_entregue`.

### 2.1. Resumo por Contrato (Inativos)

| `nu_contrato` | Contrato | Fornecedor | Vigência | Grupos `192 > 0` | Reg. `192` (Prod.) | Reg. `191` (Prod.) | Equipes nos grupos (Ativas / Concl. / Excl.) | Hist. `IEQQET` (`gcttb172` não nulos / total) | Situação na `STRY00146860` |
|---:|---|---|---|:---:|---:|---:|:---:|:---:|---|
| `1004` | `04012/2025` | SPREAD SISTEMAS E AUTOMAÇÃO LTDA | `28/04/2025` a `02/12/2026` | 4 (`63`, `64`, `65`, `147`) | `> 0` *(88 no script)* | `0` *(88 no script)* | 32 (`0` / `30` / `2`) | `32 / 3.342` | **No escopo** — scripts `04012_2025/01` e `02` prontos e validados localmente |
| `997` | `0085/2025` | RESOURCE AMERICANA LTDA | `24/01/2025` a `11/07/2026` | 2 (`135`, `136`) | 28 | 0 | 15 (`0` / `15` / `0`) | `400 / 1.820` | Fora do escopo — sem script de `gcttb191` |
| `719` | `06285/2021` | GLOBALWEB OUTSOURCING DO BRASIL LTDA | `16/09/2021` a `15/03/2026` | 3 (`63`, `64`, `65`)* | 42 | 0 | 189 (`0` / `185` / `4`)* | `161.131 / 442.924`* | Fora do escopo — sem script de `gcttb191` |

*\*No contrato `06285/2021` (`nu_contrato = 719`), os grupos `87` (`4` equipes) e `97` (`1` equipe) também possuem `IEQQET` em `gcttb115_grupo_indicador`, porém estão com `gcttb192 = 0` e `gcttb191 = 0`.*

### 2.2. Detalhamento por Grupo (Inativos)

| Contrato (`nu_contrato`) | Grupo (`nu_tipo_grupo`) | `gcttb192` | Contém `Implantado (475)` / `Aceito (433)` em `192` | `gcttb191` (Prod.) | Equipes (Ativas / Concl. / Excl.) | Hist. `gcttb172` (não nulos / total) |
|---|---|---:|:---:|---:|:---:|:---:|
| `04012/2025` (`1004`) | `63` — Equipes de Grupo 02 | 22 *(script)* | Sim / Sim *(script)* | 0 *(22 no script)* | 19 (`0` / `17` / `2`) | `32 / 1.399` |
| `04012/2025` (`1004`) | `64` — Equipes de Grupo 03 | 22 *(script)* | Sim / Sim *(script)* | 0 *(22 no script)* | 5 (`0` / `5` / `0`) | `0 / 1.421` |
| `04012/2025` (`1004`) | `65` — Equipes de Grupo 04 | 22 *(script)* | Sim / Sim *(script)* | 0 *(22 no script)* | 7 (`0` / `7` / `0`) | `0 / 495` |
| `04012/2025` (`1004`) | `147` — Equipes de Grupo 04-A | 22 *(script)* | Sim / Sim *(script)* | 0 *(22 no script)* | 1 (`0` / `1` / `0`) | `0 / 27` |
| `0085/2025` (`997`) | `135` — Serviços Especializados à Solução SAP - Grupo 2 | 14 | Sim / Sim | 0 | 6 (`0` / `6` / `0`) | `203 / 933` |
| `0085/2025` (`997`) | `136` — Serviço de Apoio à Produção - Grupo 3 | 14 | Sim / Sim | 0 | 9 (`0` / `9` / `0`) | `197 / 887` |
| `06285/2021` (`719`) | `63` — Equipes de Grupo 02 | 14 | Não / Não | 0 | 70 (`0` / `67` / `3`) | `19.507 / 89.495` |
| `06285/2021` (`719`) | `64` — Equipes de Grupo 03 | 14 | Não / Não | 0 | 50 (`0` / `50` / `0`) | `58.550 / 159.592` |
| `06285/2021` (`719`) | `65` — Equipes de Grupo 04 | 14 | Não / Não | 0 | 69 (`0` / `68` / `1`) | `83.074 / 193.837` |

---

## 3. Referência Complementar: Contratos com `IEQQET` em `gcttb115` e Ambas as Tabelas Vazias (`gcttb192 = 0` e `gcttb191 = 0`)

Os `25` contratos abaixo possuem `IEQQET` (`nu_tipo_indicador = 19`) cadastrado em `gcttb115_grupo_indicador`, mas estão atualmente com `0` registros tanto em `gcttb192_servico_contratado` quanto em `gcttb191_servico_entregue`. Eles **não sofrem alteração de comportamento** pela publicação isolada de `gctfn308`/`gctfn337` (o denominador permanece `0` e o indicador continua `NULL`), porém exigirão o preenchimento simultâneo de `gcttb191` caso `gcttb192` venha a ser populada futuramente.

### 3.1. Ativos com `gcttb192 = 0` e `gcttb191 = 0` (`4` contratos)

| `nu_contrato` | Contrato | Descrição (`no_contrato`) | Vigência | Grupos `IEQQET` | Equipes nos grupos (Ativas / Concl. / Excl.) |
|---:|---|---|---|:---:|:---:|
| `1013` | `8138/2025` | CPQD - GESTÃO DE FRAUDE - 8138/2025 | `31/08/2025` a `31/08/2028` | 1 | 0 (`0` / `0` / `0`) |
| `869` | `03776/2023` | STEFANINI - 03776/2023 - AGIL | `17/05/2023` a `16/05/2027` | 3 | 125 (`64` / `58` / `3`) |
| `859` | `03438/2023` | SPREAD - 3438/2023 AGIL | `27/04/2023` a `26/04/2027` | 5 | 129 (`39` / `85` / `5`) |
| `949` | `01550/2024` | Plataforma de Crédito - 01550/2024 | `20/02/2024` a `19/02/2027` | 3 | 8 (`3` / `5` / `0`) |

### 3.2. Inativos com `gcttb192 = 0` e `gcttb191 = 0` (`21` contratos)

| `nu_contrato` | Contrato | Descrição (`no_contrato`) | Vigência | Grupos `IEQQET` | Equipes nos grupos (Ativas / Concl. / Excl.) |
|---:|---|---|---|:---:|:---:|
| `769` | `08067/2021` | Segmento - Resource - 08067/2021 - Ágil | `02/12/2021` a `01/12/2026` | 3 | 25 (`0` / `21` / `4`) |
| `749` | `06834/2021` | FOTON - ÁGIL - Automação - 06834/2021 | `21/10/2021` a `20/04/2026` | 5 | 210 (`0` / `205` / `5`) |
| `759` | `06837/2021` | Agente Operador - Resource(Ágil) - 6837/2021 | `21/10/2021` a `20/03/2026` | 5 | 187 (`1` / `176` / `10`) |
| `939` | `0729/2024` | RESOURCE TECNOLOGIA E INFORMATICA LTDA 0729/2024 | `16/02/2024` a `15/02/2026` | 5 | 122 (`1` / `119` / `2`) |
| `413` | `05358/2019` | FOTON - ÁGIL - FO/CE - 05358/2019 | `30/05/2019` a `20/07/2024` | 3 | 42 (`0` / `39` / `3`) |
| `414` | `05423/2019` | DATAINFO - ÁGIL - CT/PR - 05423/2019 | `30/05/2019` a `20/07/2024` | 3 | 20 (`0` / `20` / `0`) |
| `417` | `05384/2019` | TTY2000 - NSGD - 05384/2019 | `31/05/2019` a `30/05/2024` | 3 | 73 (`0` / `71` / `2`) |
| `402` | `02812/2018` | STEFANINI - BANKING (ÁGIL) - 02812/2018 | `13/03/2018` a `12/03/2024` | 3 | 103 (`0` / `91` / `12`) |
| `412` | `00453/2019` | SPREAD - ÁGIL - Operações Imobiliárias - 453/2019 | `18/01/2019` a `17/01/2024` | 3 | 65 (`0` / `63` / `2`) |
| `411` | `09520/2018` | FÓTON - ÁGIL - 9520/2018 | `13/09/2018` a `21/09/2023` | 1 | 23 (`0` / `20` / `3`) |
| `410` | `09386/2018` | SPREAD - ÁGIL - SP/SP -09386/2018 | `22/08/2018` a `21/08/2023` | 3 | 56 (`0` / `52` / `4`) |
| `406` | `08786/2018` | SPREAD - ÁGIL - RJ/RJ -08786/2018 | `10/08/2018` a `09/08/2023` | 3 | 68 (`0` / `61` / `7`) |
| `403` | `08663/2018` | FOTON - ÁGIL - BH/MG - 08663/2018 | `03/08/2018` a `02/08/2023` | 3 | 43 (`0` / `41` / `2`) |
| `404` | `08664/2018` | FOTON - ÁGIL - GO/GO - 08664/2018 | `03/08/2018` a `02/08/2023` | 3 | 17 (`0` / `17` / `0`) |
| `407` | `08662/2018` | SPREAD - ÁGIL - BR/DF -08662/2018 | `03/08/2018` a `02/08/2023` | 3 | 38 (`0` / `35` / `3`) |
| `416` | `05548/2019` | TTY2000 TECNOLOGIA - ÁGIL - VT/ES - 05548/2019 | `04/06/2019` a `03/06/2023` | 3 | 10 (`0` / `9` / `1`) |
| `401` | `14132/2017` | BRQ - PEFUG (ÁGIL) - 14132/2017 | `27/12/2017` a `25/04/2022` | 3 | 29 (`0` / `29` / `0`) |
| `408` | `08711/2018` | INDRA BRASIL - PORTAL NEGÓCIO - ÁGIL - 8711/2018 | `09/08/2018` a `21/02/2022` | 3 | 11 (`0` / `10` / `1`) |
| `400` | `14225/2017` | GLOBALWEB - LOTERIAS (ÁGIL) - 14225/2017 | `27/12/2017` a `26/12/2021` | 3 | 6 (`0` / `6` / `0`) |
| `415` | `05501/2019` | CAST INFORMÁTICA - ÁGIL - FL/SC - 05501/2019 | `31/05/2019` a `31/05/2021` | 3 | 3 (`0` / `3` / `0`) |
| `405` | `08666/2018` | FOTON - ÁGIL - PO/RS - 08666/2018 | `03/08/2018` a `20/08/2020` | 3 | 10 (`0` / `6` / `4`) |
