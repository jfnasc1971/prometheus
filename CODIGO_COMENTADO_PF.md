# ANÁLISE DE CÓDIGO: LÓGICA DE PRODUTIVIDADE (PF)

## 1. FÓRMULA DE PROD. AUFERIDA (Linhas 609-635)

### Código Atual:
```java
private void setCellFormulaProdAuferida(XSSFCell cell) {
    StringBuilder f = new StringBuilder();
    
    f.append("if(");
    
    f.append("(");
    f.append("F" + (cell.getRow().getRowNum() - 3) + "*");   // Tamanho
    f.append("F" + (cell.getRow().getRowNum() - 2) + "*");   // Qt. Dias Trabalho
    f.append("F" + (cell.getRow().getRowNum() - 4) + "*");   // Qt. Efetiva Membros
    f.append("F" + (cell.getRow().getRowNum() - 1));         // Prod. Esperada
    f.append(")<>0,");
    
    f.append("(");
    f.append("F" + (cell.getRow().getRowNum() - 3) + "/");   // Tamanho
    f.append("F" + (cell.getRow().getRowNum() - 2) + "/");   // Qt. Dias Trabalho
    f.append("F" + (cell.getRow().getRowNum() - 4) + "/");   // Qt. Efetiva Membros
    f.append("F" + (cell.getRow().getRowNum() - 1));         // Prod. Esperada
    f.append(")");
    
    f.append(",0)");
    
    setCellFormula(cell, f.toString(), CellStylesEnum.DECIMAL5);
}
```

### Fórmula Excel Resultante:
```excel
=if((F5*F6*F7*F8)<>0, (F5/F6/F7/F8), 0)
```

---

## 2. ANÁLISE DA PROTEÇÃO CONTRA DIVISÃO POR ZERO

### ✓ Ponto Positivo: Verificação de Produto

```
Quando qualquer valor é ZERO:
  F5 = 0 (Tamanho)
  F6 = 14 (Qt. Dias)
  F7 = 2.99 (Qt. Membros)
  F8 = 0.53333 (Prod. Esperada)

Produto = 0 * 14 * 2.99 * 0.53333 = 0

Resultado:
  if(0 <> 0, ..., 0)  →  FALSE  →  RETORNA 0 ✓
```

### ✓ Casos de Proteção

| Valor Zero | Produto | Resultado |
|----------|---------|-----------|
| Tamanho = 0 | 0 | Retorna 0 |
| Qt. Dias = 0 | 0 | Retorna 0 |
| Qt. Membros = 0 | 0 | Retorna 0 |
| Prod. Esperada = 0 | 0 | Retorna 0 |
| Vários zeros | 0 | Retorna 0 |

---

## 3. FÓRMULA DE PRODUTIVIDADE (Linhas 601-607)

### Código Atual:
```java
private void setCellFormulaProdutividade(XSSFCell cell1, XSSFCell cell2) {
    String formula = "if(%s > Equipe!L5, Equipe!L5, %s)";
    formula = String.format(formula, 
        cell1.getReference(),      // Prod. Auferida
        cell1.getReference()       // Prod. Auferida
    );
    setCellFormula(cell2, formula, CellStylesEnum.DECIMAL5);
}
```

### Fórmula Excel Resultante:
```excel
=if(F5 > Equipe!L5, Equipe!L5, F5)
```

### Lógica:
```
Se Prod. Auferida > Limite Contratual
  Então: Produtividade = Limite Contratual
  Senão: Produtividade = Prod. Auferida

Exemplo:
  Prod. Auferida = 1.5
  Equipe!L5 (Limite) = 1.28
  Resultado: Produtividade = 1.28 (capeado)
```

---

## 4. FLUXO COMPLETO DE CÁLCULO

### Mapeamento de Linhas na Planilha:

```
rowNum - 4: Qt. Efetiva Membros      (F7 no exemplo)
rowNum - 3: Tamanho                  (F5 no exemplo)
rowNum - 2: Qt. Dias Trabalho        (F6 no exemplo)
rowNum - 1: Prod. Esperada           (F8 no exemplo)
rowNum    : Prod. Auferida (resultado desta fórmula)
```

### Exemplo Prático:

```
Se as linhas são dispostas assim:
  Linha 10: Qt. Efetiva = 2.99
  Linha 11: Tamanho = 8
  Linha 12: Qt. Dias = 14
  Linha 13: Prod. Esperada = 0.53333
  Linha 14: Prod. Auferida = ??? (a calcular)

Então rowNum = 14:
  F(14-4) = F10 = 2.99       ← Qt. Efetiva
  F(14-3) = F11 = 8          ← Tamanho
  F(14-2) = F12 = 14         ← Qt. Dias
  F(14-1) = F13 = 0.53333    ← Prod. Esperada

Fórmula Montada:
  =if((F11*F12*F10*F13)<>0, (F11/F12/F10/F13), 0)
  =if((8*14*2.99*0.53333)<>0, (8/14/2.99/0.53333), 0)
  =if(55.72<>0, 0.321, 0)
  = 0.321
```

---

## 5. CENÁRIOS DE ZERO - ANÁLISE DETALHADA

### Cenário A: Qt. Dias Trabalho = 0 (Faturas 6436, 6440)

```
Entrada:
  Tamanho (F-3) = 44
  Qt. Dias (F-2) = 0          ← PROBLEMA
  Qt. Membros (F-4) = 3
  Prod. Esperada (F-1) = 0.53333

Cálculo do Produto:
  44 * 0 * 3 * 0.53333 = 0

Verificação:
  if(0 <> 0, ..., 0)
  = FALSE
  = Retorna 0

Resultado:
  Prod. Auferida = 0 ✓
  Produtividade = 0 ✓
  Desempenho = 0 ✓
  
Mas no Log:
  Nenhum FNS foi registrado
  
Conclusão:
  Quando Qt. Dias = 0, o cálculo retorna 0 corretamente
  Mas a Memória não registra o valor
```

### Cenário B: Prod. Auferida = 0 (Faturas 6437-6439)

```
Entrada (Fatura 6437):
  Tamanho = algum valor
  Qt. Dias = algum valor
  Qt. Membros = algum valor
  Prod. Esperada = algum valor
  
Resultado:
  Prod. Auferida = 0

Calculado:
  Produtividade = if(0 > Equipe!L5, Equipe!L5, 0) = 0
  
Desempenho:
  Média ponderada com Produtividade = 0
  = 0.00000

Sistema de Faixas:
  Valor 0.00000 é menor que faixa mínima
  Aplica FNS = 0.4 (valor mínimo da faixa)
  
Log reporta:
  FNS CALCULADO: 2945 6437 21 0.4 ✓
  
Mas Memória de Cálculo:
  Célula I_linha não contém 0.4
  Fórmula de faixa retorna outro valor
  
Discrepância:
  Log: 0.4
  Excel: N/A (ou valor diferente)
```

---

## 6. PROBLEMA RAIZ: DESCONEXÃO ENTRE CAMADAS

### Fluxo de Dados:

```
┌─────────────────────────────────────────────┐
│ 1. AbaCalculosSprint (Gera Memória)        │
│    ├─ Monta fórmula de Prod. Auferida      │
│    ├─ Monta fórmula de Produtividade       │
│    └─ Produtividade = 0 é colocado na célula
└─────────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────────┐
│ 2. Memória de Cálculo (Excel)               │
│    ├─ Lê célula de Produtividade = 0        │
│    ├─ Calcula Desempenho = 0.00000          │
│    └─ Célula de Desempenho fica vazia/zero  │
└─────────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────────┐
│ 3. Sistema de Faixas (Lógica de Negócio)   │
│    ├─ Recebe Desempenho = 0                 │
│    ├─ Busca faixa correspondente            │
│    └─ Aplica FNS = 0.4 (mínimo)            │
└─────────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────────┐
│ 4. Log de Execução                          │
│    └─ Registra: FNS CALCULADO = 0.4        │
└─────────────────────────────────────────────┘
            ↑
            │ NÃO SINCRONIZADO
            │
┌─────────────────────────────────────────────┐
│ 5. Fórmula de Valor FNS na Memória          │
│    ├─ Tenta ler célula de Desempenho        │
│    ├─ Célula vazia ou diferente             │
│    ├─ Fórmula de faixa retorna outro valor  │
│    └─ Registra: FNS = 1.0 (conflito!)      │
└─────────────────────────────────────────────┘
```

---

## 7. RECOMENDAÇÕES DE CÓDIGO

### Opção 1: Adicionar Logging

```java
private void setCellFormulaProdAuferida(XSSFCell cell) {
    StringBuilder f = new StringBuilder();
    
    // ... fórmula existente ...
    
    // NOVO: Log quando resultado será 0
    LOG.info("Prod. Auferida calculada para Sprint - " +
        "Tamanho: F" + (cell.getRow().getRowNum() - 3) +
        ", QtDias: F" + (cell.getRow().getRowNum() - 2) +
        ", QtMembros: F" + (cell.getRow().getRowNum() - 4) +
        ", ProdEsperada: F" + (cell.getRow().getRowNum() - 1));
    
    setCellFormula(cell, f.toString(), CellStylesEnum.DECIMAL5);
}
```

### Opção 2: Validar Zeros Críticos

```java
// Adicionar validação antes de gerar fórmulas
if (ciclo.getQtDiasTrabalhados() == 0) {
    LOG.warn("AVISO: Sprint com Qt. Dias Trabalho = 0 " +
        "para Ciclo " + ciclo.getNuCicloTrabalho());
    // Poderia retornar null ou marcar como "Sem Dados"
}
```

### Opção 3: Sincronizar FNS

```java
// Na Memória de Cálculo, usar referência ao FNS do log
// Ao invés de fórmula complexa de faixa, usar:
// =SistemaFaixas!I_linha_correspondente

private void setCellFormulaValorFNS(XSSFCell cell) {
    // Ao invés de múltiplas condições if
    setCellFormula(cell, 
        "IFERROR('Sistema de Faixas'!I_ref, 1.0)",
        CellStylesEnum.DECIMAL5);
}
```

---

## 8. CONCLUSÃO TÉCNICA

### ✓ A Lógica de Zero Está CORRETA
- Proteção contra divisão por zero ✓
- Verificação de produto antes de divisão ✓
- Valor 0 é retornado apropriadamente ✓

### ✗ O Problema É A DESCONEXÃO
- Log e Memória não sincronizam
- Fórmula de faixa na Memória retorna valor diferente
- Não há auditoria de divergências

### 🎯 Ação Necessária
**Implementar sincronização entre o FNS calculado no sistema e o FNS registrado na Memória de Cálculo**

