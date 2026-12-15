# Sincronização: AbaCalculosSprint vs Log de Ajuste

## 1. ANÁLISE COMPARATIVA DO CÁLCULO

### Fluxo no Log (Referência Técnica)

```
Para Fatura 6437 (Julho 2025):
┌─────────────────────────────────────────────────────────────────┐
│ 1. INDICADOR IEQPR (Produtividade)                               │
│    QT. DIAS TRAB.: 0.00                                          │
│    PROD. ESPERADA: 0.53333                                       │
│    TAMANHO: 44.00                                                │
│    QT. MEMBROS EFETIVA: 3.00                                     │
│    CALCULO: (44.00 / 3.00 / 0.00 / 0.53333)  → Div por Zero!   │
│    → Sistema IGNORA (Q.Dias=0) → VALOR INDICADOR: NULL           │
└─────────────────────────────────────────────────────────────────┘
                           ↓
┌─────────────────────────────────────────────────────────────────┐
│ 2. INDICADOR IEQDEP (Desempenho)                                 │
│    TP. INDICADOR: 16 | MEDIA: 0.00000 | PESO: 4 | VALOR: 0.00000│
│    SOMA INDICADOR: 0.00000 | PESO: 4.00000                       │
│    VALOR DESEMPENHO: 0.00000                                     │
└─────────────────────────────────────────────────────────────────┘
                           ↓
┌─────────────────────────────────────────────────────────────────┐
│ 3. FAIXA FNS (Mapeamento de Faixa)                               │
│    VALOR: 0.00000 → Busca faixa na tabela                        │
│    FAIXA: 0.40000 (valor mínimo aplicado)                        │
└─────────────────────────────────────────────────────────────────┘
                           ↓
┌─────────────────────────────────────────────────────────────────┐
│ 4. RESULTADO FINAL                                               │
│    FNS CALCULADO: 2945 6437 21 0.4 ✓                             │
│    Log registra o valor de faixa, não o valor bruto              │
└─────────────────────────────────────────────────────────────────┘
```

### Fluxo na Memória de Cálculo (Classe AbaCalculosSprint)

```
Para mesma Fatura 6437:
┌─────────────────────────────────────────────────────────────────┐
│ Célula de Prod. Auferida:                                        │
│ =if((F11*F12*F10*F13)<>0, (F11/F12/F10/F13), 0)                 │
│   Onde: F10=3.00, F11=44.00, F12=0.00, F13=0.53333              │
│   Produto: 44 * 0 * 3 * 0.53333 = 0                             │
│   Resultado: if(0<>0, ..., 0) → 0 ✓                             │
└─────────────────────────────────────────────────────────────────┘
                           ↓ MAS...
┌─────────────────────────────────────────────────────────────────┐
│ ✗ PROBLEMA: Fórmula de Valor FNS na Memória                      │
│                                                                  │
│ A classe NÃO gera a fórmula de faixa no Excel                   │
│ Célula de Desempenho fica vazia ou zero                         │
│ Fórmula de FNS não sincroniza com o log                         │
│                                                                  │
│ Resultado: FNS = N/A ou valor incorreto                         │
│ ✗ Divergência: Log=0.4, Memória=N/A                             │
└─────────────────────────────────────────────────────────────────┘
```

---

## 2. DIAGRAMA DE DADOS

### Estrutura do Log (REFERÊNCIA)

```
FNS CALCULADO: [EQUIPE] [FATURA] [TP.IND] [VALOR_FAIXA]

Exemplo: FNS CALCULADO: 2945 6437 21 0.4
  - EQUIPE: 2945
  - FATURA: 6437
  - TP.IND (Tipo Indicador): 21 (agregado/desempenho)
  - VALOR_FAIXA: 0.4 (valor retornado pelo sistema de faixas)

Precedido por:
  FAIXA FNS: CONTRATO: 849 GRUPO: 62 TP.INDICADOR: 21 VALOR: 0.00000 FAIXA: 0.40000
           └─ VALOR: desempenho/indicador calculado
           └─ FAIXA: valor de faixa a aplicar (isso vai para o log)
```

### Estrutura Excel (MEMÓRIA DE CÁLCULO)

```
Aba "Memória de Cálculo":
  Col A: Período
  Col C: Tamanho (atendimentos)
  Col D: Qt. Dias Trabalho
  Col E: Qt. Membros Efetiva
  Col F: Prod. Esperada
  Col G: Prod. Auferida (=if((C*D*E*F)<>0, (C/D/E/F), 0))
  Col H: Prod. Auferida com Limite
  Col I: Desempenho (média ponderada de indicadores)
  Col J: Valor FNS (←← AQUI VAI O FNS DO LOG)

Problema: Col J precisa trazer o valor de faixa, não a fórmula complexa
```

---

## 3. REGRA DE NEGÓCIO

### Quando Qt. Dias Trabalho = 0 (ou qualquer variável = 0)

**NO LOG:**
1. Calcula Prod. Auferida = 0 (protegido contra div por zero)
2. Calcula Desempenho = 0 (porque não há produtividade)
3. Desempenho 0 → Busca faixa → Aplica 0.4 (mínimo)
4. Registra FNS = 0.4

**NA MEMÓRIA (Deve fazer o mesmo):**
1. Prod. Auferida = 0 ✓ (já faz)
2. Produtividade com Limite = 0 ✓ (já faz)
3. Desempenho = 0 ✓ (já faz - média ponderada)
4. Valor FNS = ??? (NÃO sincroniza com o log)

**SOLUÇÃO:**
- Célula J (Valor FNS) deve conter uma FÓRMULA que busca o valor de faixa
- Usar lookup na tabela de Faixas Indicadores
- Parametrização: contrato, grupo, tipo indicador (21 para desempenho)
- Retornar o valor de faixa correspondente

---

## 4. IMPLEMENTAÇÃO NECESSÁRIA

### A. Verificar Tabela de Faixas

```sql
SELECT * FROM faixa_indicador 
WHERE nu_contrato = 849 
  AND co_grupo_fatura = 62
  AND tp_indicador = 21
ORDER BY vl_indicador;
```

Esperado:
```
vl_indicador  | vl_faixa
─────────────────────────
0.00 - 0.30   | 0.40
0.30 - 0.60   | 0.60
0.60 - 0.80   | 0.80
0.80 - 1.00   | 1.00
1.00+         | 1.09
```

### B. Fórmula Excel para Buscar Faixa

A classe deve gerar uma fórmula que:
1. Lê o valor de Desempenho (Col I)
2. Busca na tabela de Faixas o valor correspondente
3. Retorna a FAIXA (não o valor bruto)

```excel
=IFERROR(
  VLOOKUP(desempenho, 
    'Tabela Faixas'!$A$1:$C$100, 
    3,  
    TRUE),  
  0.4)
```

Ou com IFS para lógica exata:
```excel
=IF(desempenho <= 0.30, 0.40,
  IF(desempenho <= 0.60, 0.60,
  IF(desempenho <= 0.80, 0.80,
  IF(desempenho <= 1.00, 1.00,
  1.09))))
```

---

## 5. ALTERAÇÕES NECESSÁRIAS EM AbaCalculosSprint.java

### Localização: Método `gerar()`

**Atualmente:** Gera células de Desempenho (Col I)
**Necessário:** Após Col I, gerar Col J com fórmula de Valor FNS

### Novo Método a Adicionar:

```java
private void setCellFormulaValorFNS(XSSFCell cell, 
                                     XSSFCell cellDesempenho) {
    // Referência ao valor de desempenho (uma célula acima)
    String desempenhoRef = cellDesempenho.getReference();
    
    // Fórmula de faixa (consultar configuração do contrato/grupo)
    String formula = 
        "IF(" + desempenhoRef + " <= 0.30, 0.40, " +
        "IF(" + desempenhoRef + " <= 0.60, 0.60, " +
        "IF(" + desempenhoRef + " <= 0.80, 0.80, " +
        "IF(" + desempenhoRef + " <= 1.00, 1.00, 1.09))))";
    
    setCellFormula(cell, formula, CellStylesEnum.DECIMAL5);
}
```

**OU (Mais robusto):**
```java
private void setCellFormulaValorFNS(XSSFCell cell,
                                     Long nuContrato,
                                     Long coGrupo,
                                     Integer tpIndicador,
                                     XSSFCell cellDesempenho) {
    
    // Buscar faixas do banco (já feito em FaixaIndicadorService)
    List<FaixaIndicadorDTO> faixas = 
        faixaIndicadorService.findByContratoGrupoTipoIndicador(
            nuContrato, coGrupo, tpIndicador);
    
    // Montar fórmula aninhada com base nas faixas
    StringBuilder formula = new StringBuilder();
    for (int i = faixas.size() - 1; i >= 0; i--) {
        FaixaIndicadorDTO faixa = faixas.get(i);
        formula.append("IF(")
               .append(cellDesempenho.getReference())
               .append(" <= ")
               .append(faixa.getVlIndicadorFim())
               .append(", ")
               .append(faixa.getVlFaixa())
               .append(", ");
    }
    formula.append(faixas.get(0).getVlFaixa()); // valor padrão
    for (int i = 0; i < faixas.size() - 1; i++) {
        formula.append(")");
    }
    
    setCellFormula(cell, formula.toString(), CellStylesEnum.DECIMAL5);
}
```

---

## 6. VALIDAÇÃO PÓS-IMPLEMENTAÇÃO

### Teste para Fatura 6437:
```
Input:
  Qt. Dias Trabalho = 0
  Tamanho = 44
  Qt. Membros = 3
  Prod. Esperada = 0.53333

Expected Output:
  Prod. Auferida = 0 ✓
  Desempenho = 0.00000 ✓
  Valor FNS = 0.4 ← DEVE SINCRONIZAR COM LOG

Log Reference:
  FNS CALCULADO: 2945 6437 21 0.4 ✓
```

### Teste para Fatura 6435:
```
Input:
  Desempenho = 0.75440

Expected Output:
  Valor FNS = 0.9 (faixa 0.80-1.00)

Log Reference:
  FNS CALCULADO: 2945 6435 21 0.9 ✓
```

---

## 7. PRÓXIMOS PASSOS

1. ✅ Identificar exatamente onde a célula de Valor FNS é gerada
2. ✅ Consultar tabela de FaixaIndicador para o contrato/grupo
3. 🔄 Adicionar método `setCellFormulaValorFNS()` em AbaCalculosSprint
4. 🔄 Integrar chamada do método no fluxo de geração de células
5. 🔄 Testar com dados de ajuste real
6. 🔄 Validar sincronização com log
7. 🔄 Documentar mudanças

