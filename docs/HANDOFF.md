# Base de Conhecimento e Transição — Projeto Prometheus (Origem: STRY00146860)

Este documento consolida as regras de cálculo, parametrizações, achados recorrentes e referências numéricas apuradas na `STRY00146860` para uso direto no desenvolvimento do gerador de memórias de cálculo (`src/prometheus-core`) e do ferramental (`ferramental/`).

---

## 1. Regras e Achados Técnicos Consolidados

### 1.1. Grupo 1 — Indicadores por Ciclo (`IEQPR`, `IEQVA`, `IEQNP`, `IEQDEP`)
- **Ciclos `NF` sem solicitações vinculadas (`RTC 24444623`) e ciclos com `PF = 0,00`:** ciclos regulares encerrados sem solicitações FNS ou com todas as solicitações em `PF = 0,00` contabilizam `IEQPR = 0,00`, propagando o efeito pela janela móvel de 3 meses do `IEQDEP`.
- **Reaplicação do FNS em termos fictícios (`tipo 90`):** ajustes do lote `Novembro/2026` (`652xxx`) apresentaram casos em que `vr_faixa_fns` estava calculado em `gcttb172`, porém não havia sido multiplicado sobre o valor financeiro do termo fictício. As rotinas corrigidas restabelecem a multiplicação.
- **Ciclos `SF` sem avaliação em `gcttb199`:** ciclos sem fatura podem permanecer com `IEQVA = NULL` sem erro de cálculo.
- **Vigência em ciclos de trabalho:** verificar casos pontuais de dízima/vigência integral (`qt_membros=1` com `vig=0/0`, observado na `RJE202400014`, ciclo `21`, `Maio/2024` no contrato `03438/2023`).

### 1.2. Grupos 2, 3 e 4 — Indicadores por Solicitação (`IEQQL`, `IEQQPZ`, `IEQQET`, `IEQDES`, `IEQDEP`)
- **`IEQQET` (`gctfn337`) e `gcttb191_servico_entregue`:** a rotina `gctfn337_indicador_estoque_ajuste` contabiliza no numerador todas as solicitações elegíveis ao FNS (`ic_solicitacao_compoe_fns = 'S'`, `co_falha_solicitacao = 'NF'`) com `dt_prev_calc` no período e `dh_efetiva IS NOT NULL`, **sem filtrar por `gcttb191_servico_entregue`**. O denominador (`contratados`) filtra por `gcttb192_servico_contratado`. Os validadores em `ferramental/validadores/` já refletem essa regra.
- **Entregas fora de `gcttb192` (`entregues > contratados`):** solicitações com `dh_efetiva` preenchida em situações não contratadas (como `12-Cancelado`, `435-Adiado`, `483-Novo`) entram no numerador de `IEQQET` mas não no denominador, podendo gerar `IEQQET > 1,00`.
- **Solicitações finalizadas com `dh_efetiva IS NULL`:** solicitações FNS em situação final (`Concluído`, `Pronto`, `Implantado`, `Aceito`) sem `dh_efetiva` são omitidas de `IEQQL` e `IEQQPZ` e entram como não entregues no `IEQQET`.
- **Habilitação financeira do `IEQDEP` no Grupo 3 (`gcttb115.ic_aplica_indicador`):** contratos com `ic_aplica_indicador = 'N'` no grupo `64` não aplicam `vr_faixa_fns` nos termos até que a parametrização seja habilitada para `'S'`.
- **`IEQDES` e `gctvw052` (Grupo 4):** a view `gctvw052_valor_indicador_equipe` pode incluir registros de ajustes anteriores de equipes vinculadas ao calcular a média de `IEQDES`; além disso, quando `IEQQL`, `IEQQPZ` e `IEQQET` ficam `NULL`, o `IEQDES` (peso `3,0/10,0`) passa a compor `100%` do peso efetivo do `IEQDEP`.

---

## 2. Massas de Referência para Testes de Regressão (Java)

Os relatórios em `docs/referencia/` fornecem valores auditados (pago acumulado, valor recalculado, distribuição de faixas FNS e `TMAE` por equipe) para conferência cruzada com as memórias de cálculo geradas por `RelatorioEquipe`:

| Contrato | Equipes Validadas | Faturas c/ `IEQDEP` | Pago Acumulado | Saldo Líquido (`TMAE`) | Relatório de Referência |
|---|---:|---:|---:|---:|---|
| `03034/2023` | 193 | 2.525 | R$ 171.355.826,15 | R$ -300.745,66 | `docs/referencia/03034_2023/RELATORIO_03034_2023.md` |
| `03438/2023` | 212 | 2.842 | R$ 173.081.472,80 | R$ -8.505.333,34 | `docs/referencia/03438_2023/RELATORIO.md` |
| `04012/2025` | — | — | — | — | `docs/referencia/04012_2025/RELATORIO.md` |

---

## 3. Documentos Complementares

- `docs/ANALISE_ATENDIMENTO.md` — Detalhamento das regras de negócio e fórmulas de indicadores.
- `docs/CONTRATOS_CONFIGURACAO.md` — Configuração de contratos, grupos, serviços e faixas.
- `AGENTS.md` — Regras de redação neutra e escopo para relatórios.
