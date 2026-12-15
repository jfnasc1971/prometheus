# ANÁLISE COMPARATIVA: FNS CALCULADO vs MEMÓRIA DE CÁLCULO

**Ajuste:** BRE202500127  
**Equipe:** 2945  
**Data de Análise:** 15/12/2026 08:25:10

## Resumo Executivo

A análise comparativa entre o FNS calculado no sistema (log de execução) e os valores registrados na aba "Memória de Cálculo" do arquivo [SIGCT_MemoriaCalculo_BRE202500127.xlsx](#) identificou **8 discrepâncias** entre os valores.

Das 17 faturas analisadas (período de Julho/2025 a Novembro/2026):
- **9 faturas** apresentam FNS conforme (concordância entre log e Excel)
- **2 faturas** não apresentam FNS no log
- **6 faturas** apresentam divergência entre o FNS do log e o esperado na Memória de Cálculo

## Tabela Comparativa Detalhada

| Fatura | Período | FNS Log | FNS Excel (Memória) | Célula | Status | Observação |
|--------|---------|---------|---------------------|--------|--------|------------|
| 5261 | Julho/2025 | 0.9 | 0.9 | I20 | ✓ Conforme |  |
| 6434 | Agosto/2025 | 0.9 | 0.9 | I34 | ✓ Conforme |  |
| 6435 | Setembro/2025 | 0.9 | 0.9 | I49 | ✓ Conforme |  |
| 6436 | Outubro/2025 | NÃO ENCONTRADO | N/A | N/A | ⚠ Falta Log | FNS não foi calculado no log de execução |
| 6437 | Novembro/2025 | 0.4 | N/A | N/A | ✗ Divergência | Log reporta 0.4, mas Memória não possui valor calculado |
| 6438 | Dezembro/2025 | 0.4 | N/A | N/A | ✗ Divergência | Log reporta 0.4, mas Memória não possui valor calculado |
| 6439 | Janeiro/2026 | 0.4 | N/A | N/A | ✗ Divergência | Log reporta 0.4, mas Memória não possui valor calculado |
| 6440 | Fevereiro/2026 | NÃO ENCONTRADO | N/A | N/A | ⚠ Falta Log | FNS não foi calculado no log de execução |
| 6441 | Março/2026 | 1.0 | 1.0 | I163 | ✓ Conforme |  |
| 6442 | Abril/2026 | 0.9 | 0.9 | I191 | ✓ Conforme |  |
| 6443 | Maio/2026 | 1.0 | 1.0 | I221 | ✓ Conforme |  |
| 6444 | Junho/2026 | 1.0 | 1.0 | I267 | ✓ Conforme |  |
| 6445 | Julho/2026 | 0.9 | 1.0 | I281 | ✗ Divergência | Log reporta 0.9, mas Memória registra 1.0 |
| 6446 | Agosto/2026 | 0.9 | 1.0 | I312 | ✗ Divergência | Log reporta 0.9, mas Memória registra 1.0 |
| 6447 | Setembro/2026 | 0.9 | 1.09 | I341 | ✗ Divergência | Log reporta 0.9, mas Memória registra 1.09 |
| 6448 | Outubro/2026 | 1.0 | 1.0 | I385 | ✓ Conforme |  |
| 6449 | Novembro/2026 | 1.0 | 1.0 | I399 | ✓ Conforme |  |


## Análise por Status

### Conformidades (9 faturas)
Faturas onde o FNS calculado no log coincide com o valor registrado na Memória de Cálculo:

- **Fatura 5261** (Julho/2025): FNS = 0.9 ✓
- **Fatura 6434** (Agosto/2025): FNS = 0.9 ✓
- **Fatura 6435** (Setembro/2025): FNS = 0.9 ✓
- **Fatura 6441** (Março/2026): FNS = 1.0 ✓
- **Fatura 6442** (Abril/2026): FNS = 0.9 ✓
- **Fatura 6443** (Maio/2026): FNS = 1.0 ✓
- **Fatura 6444** (Junho/2026): FNS = 1.0 ✓
- **Fatura 6448** (Outubro/2026): FNS = 1.0 ✓
- **Fatura 6449** (Novembro/2026): FNS = 1.0 ✓

### Divergências de Dados (6 faturas)

#### Fatura 6437 (Novembro/2025) - Log: 0.4 | Excel: N/A
O log de execução reporta FNS = 0.4 (Indicador 21), porém a Memória de Cálculo não possui um valor calculado para esta fatura. Necessário investigar se a fatura foi incluída no cálculo ou se há falha no registro.

#### Fatura 6438 (Dezembro/2025) - Log: 0.4 | Excel: N/A
Situação similar à Fatura 6437. O log reporta FNS = 0.4, mas a Memória não possui registro de cálculo para indicador 21.

#### Fatura 6439 (Janeiro/2026) - Log: 0.4 | Excel: N/A
O log reporta FNS = 0.4 (Indicador 21), sem correspondência no Excel.

#### Fatura 6445 (Julho/2026) - Log: 0.9 | Excel: 1.0
Discrepância no valor de FNS. A Memória de Cálculo registra 1.0 (célula I281), enquanto o log reporta 0.9. Desempenho calculado: 0.75062 (faixa mínima: 0.90000), resultando em FNS = 0.9 pelo sistema de faixas.

#### Fatura 6446 (Agosto/2026) - Log: 0.9 | Excel: 1.0
Situação similar à Fatura 6445. Memória registra 1.0 (célula I312), log reporta 0.9. Desempenho: 0.71634.

#### Fatura 6447 (Setembro/2026) - Log: 0.9 | Excel: 1.09
Discrepância entre log (0.9) e Memória (1.09). Desempenho calculado: 0.79163.

### Registros Faltando (2 faturas)

#### Fatura 6436 (Outubro/2025)
Nenhum FNS foi encontrado no log de execução para esta fatura, embora a Memória de Cálculo indique que não havia cálculo esperado (N/A).

#### Fatura 6440 (Fevereiro/2026)
Similar à Fatura 6436, sem registro no log e sem valor esperado na Memória.

## Padrão de Comportamento Observado

### Período Inicial (Julho-Setembro/2025)
- Comportamento normal com FNS = 0.9
- Concordância total entre log e Memória de Cálculo

### Período Intermediário (Outubro-Dezembro/2025)
- Introdução de mudanças (aumento de membros de 2 para 3)
- Faturas 6436 e 6440 sem FNS calculado
- Faturas 6437, 6438, 6439 com FNS = 0.4 no log, sem registro na Memória

### Período Final (Março-Novembro/2026)
- Estabilização com FNS predominantemente 1.0
- Exceções: Faturas 6445, 6446, 6447 com divergências
- Desempenho abaixo da faixa esperada (< 0.90) resultando em FNS = 0.9 pelo sistema de faixas

## Conclusões

1. **Conformidade Geral**: 9 de 17 faturas apresentam concordância total (53%)

2. **Divergências Significativas**: As 6 divergências identificadas concentram-se em dois períodos:
   - Período de transição (Outubro-Dezembro/2025): 3 faturas
   - Período de estabilização (Julho-Setembro/2026): 3 faturas

3. **Padrão de Faixas**: O sistema de faixas de desempenho está funcionando corretamente, limitando FNS a 0.9 quando o desempenho está entre as faixas de 0.75062 e 0.79163

4. **Recomendações**:
   - Revisar as Faturas 6437-6439 e 6445-6447 para validação de desempenho
   - Investigar por que Faturas 6436 e 6440 não possuem FNS calculado no log
   - Verificar se a Memória de Cálculo foi atualizada com os valores mais recentes do sistema

## Referências

- **Arquivo Excel**: SIGCT_MemoriaCalculo_BRE202500127.xlsx
  - Aba: "Memória de Cálculo"
  - Aba: "Cálculo Valor Devido"
- **Log de Execução**: ajuste_BRE202500127.log
- **Ajuste**: BRE202500127
- **Equipe**: 2945 (CANAIS FÍSICOS)
- **Contrato**: 849

