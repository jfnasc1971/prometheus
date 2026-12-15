# ANÁLISE DA LÓGICA DE CÁLCULO DE PRODUTIVIDADE (PF)

## Classe Analisada
**AbaCalculosSprint.java** - Responsável por gerar a aba "Memória de Cálculo" do relatório

---

## 1. ESTRUTURA DO CÁLCULO DE PRODUTIVIDADE

### Fluxo de Cálculo

```
┌─────────────────────────────────────────────────────────────────┐
│                 CÁLCULO DE PRODUTIVIDADE (PF)                   │
└─────────────────────────────────────────────────────────────────┘

1. Coleta de Dados de Entrada
   ├─ Tamanho (F-3): Quantidade de atendimentos/solicitações
   ├─ Qt. Dias Trabalho (F-2): Dias efetivos de trabalho da Sprint
   ├─ Qt. Efetiva Membros (F-4): Quantidade de membros da equipe
   └─ Prod. Esperada (F-1): Produtividade contratual esperada

2. Cálculo de Prod. Auferida (Linha setProdAuferida)
   └─ Localização: Célula F(rowNum-1)
   
3. Aplicação de Limite de Produtividade
   └─ Localização: Célula F(rowNum) - "Produtividade"

```

---

## 2. FÓRMULA DE CÁLCULO - PROD. AUFERIDA

### Localização do Código
**Linha 609-635** - Método: `setCellFormulaProdAuferida(XSSFCell cell)`

### Fórmula Excel Gerada:

```excel
if(
  (F(rowNum-3) * F(rowNum-2) * F(rowNum-4) * F(rowNum-1)) <> 0,
  (F(rowNum-3) / F(rowNum-2) / F(rowNum-4) / F(rowNum-1)),
  0
)
```

### Mapeamento de Variáveis:

| Referência | Offset | Campo | Descrição |
|------------|--------|-------|-----------|
| F(rowNum-3) | -3 | Tamanho | Quantidade de atendimentos/solicitações |
| F(rowNum-2) | -2 | Qt. Dias Trabalho | Dias efetivos da Sprint |
| F(rowNum-4) | -4 | Qt. Efetiva Membros | Quantidade efetiva de membros |
| F(rowNum-1) | -1 | Prod. Esperada | Produtividade esperada contratual |

### Lógica Implementada:

```java
if((F-3 * F-2 * F-4 * F-1) <> 0,
   (F-3 / F-2 / F-4 / F-1),
   0
)
```

**Significado da Verificação:**
- Verifica se o **PRODUTO** de todos os 4 valores é diferente de zero
- Se qualquer valor for ZERO, o produto será ZERO
- Resultado: Se produto = 0, retorna 0; Senão calcula a divisão

---

## 3. PROBLEMA CRÍTICO: LÓGICA DE ZERO

### ❌ Cenários Problemáticos

#### Cenário 1: Qt. Efetiva Membros = 0
```
Entrada:
  - Tamanho = 8 atendimentos
  - Qt. Dias Trabalho = 14 dias
  - Qt. Efetiva Membros = 0
  - Prod. Esperada = 0.53333

Cálculo do Produto:
  8 * 14 * 0 * 0.53333 = 0 ✓

Resultado:
  Prod. Auferida = 0 ✓ CORRETO
  (Divisão por zero evitada)
```

#### Cenário 2: Qt. Dias Trabalho = 0
```
Entrada:
  - Tamanho = 8 atendimentos
  - Qt. Dias Trabalho = 0 dias
  - Qt. Efetiva Membros = 2.99999...
  - Prod. Esperada = 0.53333

Cálculo do Produto:
  8 * 0 * 2.99999 * 0.53333 = 0 ✓

Resultado:
  Prod. Auferida = 0 ✓ CORRETO
  (Divisão por zero evitada)
```

#### Cenário 3: Prod. Esperada = 0
```
Entrada:
  - Tamanho = 8 atendimentos
  - Qt. Dias Trabalho = 14 dias
  - Qt. Efetiva Membros = 2.99999...
  - Prod. Esperada = 0

Cálculo do Produto:
  8 * 14 * 2.99999 * 0 = 0 ✓

Resultado:
  Prod. Auferida = 0 ✓ CORRETO
  (Divisão por zero evitada)
```

#### Cenário 4: Tamanho = 0 (SEM ATENDIMENTOS)
```
Entrada:
  - Tamanho = 0 atendimentos (NENHUMA SOLICITAÇÃO)
  - Qt. Dias Trabalho = 14 dias
  - Qt. Efetiva Membros = 2.99999...
  - Prod. Esperada = 0.53333

Cálculo do Produto:
  0 * 14 * 2.99999 * 0.53333 = 0 ✓

Resultado:
  Prod. Auferida = 0 ✓ CORRETO
  Interpretação: Sem atendimentos = zero produtividade
```

### ✓ Proteção Contra Divisão por Zero

A lógica **IS ROBUST** pois:
1. Verifica se o PRODUTO é diferente de zero
2. Se qualquer variável for 0 → Produto = 0 → Retorna 0
3. Evita erro de divisão por zero em Excel

---

## 4. FÓRMULA DE APLICAÇÃO DE LIMITE

### Localização do Código
**Linha 601-607** - Método: `setCellFormulaProdutividade(XSSFCell cell1, XSSFCell cell2)`

### Fórmula Excel Gerada:

```excel
if(Prod.Auferida > Equipe!L5, Equipe!L5, Prod.Auferida)
```

**Lógica:**
- Se Produtividade Auferida > Limite Contratual (Equipe!L5)
  - Então: Usa Limite Contratual
  - Senão: Usa Produtividade Auferida

### Resultado: Produtividade NUNCA ULTRAPASSA o valor contratual

---

## 5. ANÁLISE DO LOG DE EXECUÇÃO

### Padrão de Zeros Identificado

#### Faturas 6436 e 6440
```
❌ FNS NÃO FOI CALCULADO

Hipótese 1: Qt. Dias Trabalho = 0
  → Fórmula retorna 0
  → Produtividade = 0
  → FNS não foi registrado na Memória

Hipótese 2: Ausência Total de Dados
  → Nenhuma Sprint foi processada
  → Nenhum indicador foi calculado
  → Resultado: Sem FNS
```

#### Faturas 6437-6439
```
✓ FNS CALCULADO = 0.4

Log Evidence:
  FATURA 6437: FAIXA FNS: VALOR: 0.00000 FAIXA: 0.40000
               → FNS CALCULADO: 0.4
  
  FATURA 6438: FAIXA FNS: VALOR: 0.00000 FAIXA: 0.40000
               → FNS CALCULADO: 0.4
  
  FATURA 6439: FAIXA FNS: VALOR: 0.00000 FAIXA: 0.40000
               → FNS CALCULADO: 0.4

Interpretação:
  - Desempenho (VALOR) = 0.00000
  - Sistema de faixas aplicou o mínimo: 0.4
  - Produtividade = 0 foi devidamente calculado
  - Mas NÃO FOI REGISTRADO na Memória de Cálculo
```

---

## 6. DISCREPÂNCIAS IDENTIFICADAS NA MEMÓRIA

### Problema: Fórmula Referencia Células Que Podem Estar Vazias

#### Exemplo: Fatura 6445, Célula I281

Na Memória de Cálculo, a célula I281 contém a fórmula:
```excel
=if(and(trunc(H281,2)>=Equipe!H22,trunc(H281,2)<=Equipe!I22),Equipe!J22)+...
[múltiplas condições de faixa]
```

**O Problema:**
1. A célula H281 contém o "Desempenho" calculado
2. Se não houver Sprint calculada → H281 fica vazia ou 0
3. A fórmula tenta comparar H281 com as faixas da Equipe
4. Resultado: 1.0 é registrado (valor de faixa máxima)
5. Mas o log reporta 0.9 (valor real calculado pelo sistema de faixas)

---

## 7. ROOT CAUSE ANALYSIS

### Por Que as Discrepâncias Ocorrem?

```
┌─────────────────────────────────────────────────────────────────┐
│          FLUXO DE CÁLCULO E REGISTRO NA MEMÓRIA                 │
└─────────────────────────────────────────────────────────────────┘

ETAPA 1: Cálculo no AbaCalculosSprint
  ├─ Prod. Auferida = 0 (quando há problemas)
  ├─ Produtividade = 0 (após aplicação de limite)
  └─ Indicador é calculado e registrado na célula

ETAPA 2: Fórmula de Desempenho
  ├─ Acessa célula de Produtividade = 0
  ├─ Calcula média ponderada
  └─ Resultado: Desempenho = 0.00000

ETAPA 3: Sistema de Faixas (Log da Aplicação)
  ├─ Recebe Desempenho = 0.00000
  ├─ Busca faixa correspondente
  └─ Aplica: FNS = 0.4 (valor mínimo da faixa)

ETAPA 4: Registro na Memória de Cálculo
  ├─ Fórmula de Valor FNS tenta usar H_cell
  ├─ Mas H_cell pode estar vazia ou ter valor diferente
  ├─ Excel executa fórmulas de faixa que retornam valores padrão
  └─ Resultado: 1.0 ou 1.09 (valor de faixa, não FNS real)

DISCREPÂNCIA ENCONTRADA:
  Log: FNS = 0.4 (correto pelo sistema de faixas)
  Excel: FNS = 1.0 (valor padrão da fórmula de faixa)
```

---

## 8. RECOMENDAÇÕES

### 🔴 Crítico

1. **Validar Fórmula de Valor FNS na Memória de Cálculo**
   - Verificar se a célula Hxx está sendo populada corretamente
   - Considerar usar referência direta ao desempenho calculado
   - Não deixar fórmulas de faixa retornarem valores padrão

2. **Sincronizar Cálculo de FNS**
   - O FNS calculado no log deve ser o mesmo registrado na Memória
   - Usar célula compartilhada entre log e Memória

### 🟡 Importante

3. **Verificar Cenários de Zero**
   - Qt. Dias Trabalho = 0 → Prod. Auferida = 0 ✓ Correto
   - Qt. Efetiva Membros = 0 → Prod. Auferida = 0 ✓ Correto
   - Prod. Esperada = 0 → Prod. Auferida = 0 ✓ Correto
   - **Lógica está protegida contra divisão por zero**

4. **Faturas 6436 e 6440**
   - Investigar por que Qt. Dias Trabalho = 0
   - Verificar se há Sprints registradas
   - Confirmar se esperado que não haja FNS

### 🟢 Melhorias

5. **Adicionar Validações**
   - Log quando Prod. Auferida = 0
   - Alertar quando Desempenho = 0
   - Rastrear quando há divergência entre log e Memória

6. **Teste de Regressão**
   - Faturas com Tamanho = 0
   - Faturas com Qt. Dias = 0
   - Faturas com Prod. Esperada = 0

---

## 9. CONCLUSÃO

### ✓ Pontos Positivos
- Lógica de divisão por zero está **PROTEGIDA**
- Verificação de produto antes da divisão **FUNCIONA CORRETAMENTE**
- Aplicação de limite de produtividade está **IMPLEMENTADA**

### ✗ Pontos Críticos
- **Desconexão entre log de cálculo e Memória de Cálculo**
- Fórmula de Valor FNS na Memória pode retornar valores inconsistentes
- Faturas 6436 e 6440 sem FNS no log (investigação necessária)
- Faturas 6437-6439 com divergência de registros

### 🎯 Ação Principal
**Sincronizar os valores de FNS calculados no sistema com os registrados na Memória de Cálculo**

