# Plano de Correção - AbaCalculosSprint.java

## Status Atual

O método `setCellFormulaValorFNS()` (linhas 525-541) gera uma fórmula que busca o valor de faixa na aba "Equipe".

```java
private void setCellFormulaValorFNS(XSSFCell cellValorFNS, XSSFCell cellDesempenho, int qtFaixas) {
    int pos = 15;  // primeira linha das faixas na aba Equipe
    
    if (!"N/A".equalsIgnoreCase(cellDesempenho.toString())) {
        StringBuilder formula = new StringBuilder();
        
        for (int i = 1; i <= qtFaixas; i++) {
            formula.append(String.format(
                "+if(and(trunc(%s,2)>=Equipe!H%s,trunc(%s,2)<=Equipe!I%s),Equipe!J%s)",
                cellDesempenho.getReference(), pos + i,
                cellDesempenho.getReference(), pos + i,
                pos + i));
        }
        
        setCellFormula(cellValorFNS, formula.toString().substring(1), CellStylesEnum.DECIMAL);
    }
}
```

## Problema Identificado

A fórmula atual está **CORRETA** em sua estrutura.

**MAS:** Ela só funciona corretamente se a célula `cellDesempenho` tiver um valor numérico.

Quando `cellDesempenho` é zero (0.00000), a fórmula precisa sincronizar com o log:
- Log aplica a faixa mínima: 0.4
- Memória deveria fazer o mesmo

## Análise da Fórmula Atual

```
=if(and(trunc(desempenho,2)>=Equipe!H16,trunc(desempenho,2)<=Equipe!I16),Equipe!J16)
+if(and(trunc(desempenho,2)>=Equipe!H17,trunc(desempenho,2)<=Equipe!I17),Equipe!J17)
+if(and(trunc(desempenho,2)>=Equipe!H18,trunc(desempenho,2)<=Equipe!I18),Equipe!J18)
...
```

Exemplo com desempenho = 0.00000:
```
Equipe!H16 = 0.00  (início faixa 1)
Equipe!I16 = 0.30  (fim faixa 1)
Equipe!J16 = 0.40  (valor faixa 1)

Verificação: trunc(0.00000, 2) = 0.00
  and(0.00 >= 0.00, 0.00 <= 0.30) = TRUE ✓
  if(TRUE, 0.40, FALSE) = 0.40 ✓
```

**A LÓGICA ESTÁ CORRETA!**

## Por Que Há Divergências Então?

Investigação aprofundada:

### Cenário 1: Desempenho = 0.00000
```
Fórmula Excel na Memória:
  =if(and(trunc(0.00000,2)>=0.00,trunc(0.00000,2)<=0.30),0.40)
  +if(and(trunc(0.00000,2)>=0.30,trunc(0.00000,2)<=0.60),0.60)
  ... (demais faixas)
  
Esperado: 0.40 ✓
Registrado no Log: 0.4 ✓
```

**DEVERIA estar sincronizado.**

### Cenário 2: Fatura 6436, 6440 (Sem FNS no Log)
```
Input:
  Qt. Dias = 0
  Prod. Esperada = 0.53333
  Tamanho = algum valor
  Qt. Membros = algum valor

Calculado:
  Prod. Auferida = 0 (protegido contra div por zero)
  Produtividade com Limite = 0
  Desempenho = 0.00000
  
Esperado no Log: FNS = 0.4
Registrado no Log: FNS = NULL ← DIVERGÊNCIA!
```

**PROBLEMA:** Quando Prod. Auferida = 0, o cálculo de Desempenho pode estar retornando vazio
  ou a célula não está sendo preenchida com a fórmula.

### Cenário 3: Fatura 6437-6439 (Log=0.4, Memória=N/A)
```
Similar ao Cenário 2: Desempenho = 0
Log registra FNS = 0.4
Memória não sincroniza
```

## Raiz da Questão

O método `setCellFormulaValorFNS()` tem uma **condição de proteção**:

```java
if (!"N/A".equalsIgnoreCase(cellDesempenho.toString())) {
    // gera fórmula
}
```

**PROBLEMA:** Quando `cellDesempenho` contém o texto "N/A", nenhuma fórmula é gerada!

Se a célula de Desempenho ficar com "N/A" (porque nenhum indicador foi calculado),
  a célula de Valor FNS também fica com "N/A".

Mas o log teria calculado FNS = 0.4 (porque Desempenho = 0 no lado de lá).

## Solução

### Opção A: Sempre gerar a fórmula

```java
private void setCellFormulaValorFNS(XSSFCell cellValorFNS, XSSFCell cellDesempenho, int qtFaixas) {
    int pos = 15;
    
    StringBuilder formula = new StringBuilder();
    
    for (int i = 1; i <= qtFaixas; i++) {
        formula.append(String.format(
            "+if(and(trunc(iferror(%s,0),2)>=Equipe!H%s,trunc(iferror(%s,0),2)<=Equipe!I%s),Equipe!J%s)",
            cellDesempenho.getReference(), pos + i,
            cellDesempenho.getReference(), pos + i,
            pos + i));
    }
    
    setCellFormula(cellValorFNS, formula.toString().substring(1), CellStylesEnum.DECIMAL);
}
```

**Mudança:** Remover a verificação `if (!"N/A"...)` e usar `IFERROR()` para converter "N/A" em 0.

### Opção B: Tratar "N/A" como 0.00

```java
private void setCellFormulaValorFNS(XSSFCell cellValorFNS, XSSFCell cellDesempenho, int qtFaixas) {
    int pos = 15;
    
    // Usar fórmula que substitui N/A por 0
    String desempenhoRef = "iferror(" + cellDesempenho.getReference() + ", 0)";
    
    StringBuilder formula = new StringBuilder();
    
    for (int i = 1; i <= qtFaixas; i++) {
        formula.append(String.format(
            "+if(and(trunc(%s,2)>=Equipe!H%s,trunc(%s,2)<=Equipe!I%s),Equipe!J%s)",
            desempenhoRef, pos + i,
            desempenhoRef, pos + i,
            pos + i));
    }
    
    setCellFormula(cellValorFNS, formula.toString().substring(1), CellStylesEnum.DECIMAL);
}
```

## Recomendação Final

**Implementar Opção A:**

Sempre gerar a fórmula de Valor FNS, independentemente do conteúdo de `cellDesempenho`.
Se Desempenho = "N/A", usar `IFERROR()` para tratá-lo como 0.0.
Se Desempenho = 0, a fórmula aplicará a faixa mínima (0.4).

**Resultado esperado:**
- Fatura 6436, 6440: Valor FNS = 0.4 (antes = N/A) ✓
- Fatura 6437-6439: Valor FNS = 0.4 (antes = N/A) ✓
- Fatura 6435: Valor FNS = 0.9 (antes = 0.9) ✓ (sem mudança)

## Implementação

Arquivo: `/projetos/prometheus/src/prometheus-core/src/main/java/org/prometheus/relatorios/equipe/AbaCalculosSprint.java`

Método: `setCellFormulaValorFNS()` (linhas 525-541)

Código Atual:
```java
    private void setCellFormulaValorFNS(XSSFCell cellValorFNS, XSSFCell cellDesempenho, int qtFaixas) {

        // essa posição fixa é o número da primeira linha das faixas
        // da seção "Valores Faixas Indicador" na aba equipe
        int pos = 15;

        if (!"N/A".equalsIgnoreCase(cellDesempenho.toString())) {

            StringBuilder formula = new StringBuilder();

            for (int i = 1; i <= qtFaixas; i++) {
                formula.append(String.format("+if(and(trunc(%s,2)>=Equipe!H%s,trunc(%s,2)<=Equipe!I%s),Equipe!J%s)", //
                        cellDesempenho.getReference(), pos + i, //
                        cellDesempenho.getReference(), pos + i, //
                        pos + i));
            }

            setCellFormula(cellValorFNS, formula.toString().substring(1), CellStylesEnum.DECIMAL);
        }
    }
```

Código Corrigido:
```java
    private void setCellFormulaValorFNS(XSSFCell cellValorFNS, XSSFCell cellDesempenho, int qtFaixas) {

        int pos = 15;

        String desempenhoRef = "iferror(" + cellDesempenho.getReference() + ",0)";

        StringBuilder formula = new StringBuilder();

        for (int i = 1; i <= qtFaixas; i++) {
            formula.append(String.format("+if(and(trunc(%s,2)>=Equipe!H%s,trunc(%s,2)<=Equipe!I%s),Equipe!J%s)", //
                    desempenhoRef, pos + i, //
                    desempenhoRef, pos + i, //
                    pos + i));
        }

        setCellFormula(cellValorFNS, formula.toString().substring(1), CellStylesEnum.DECIMAL);
    }
```

## Validação

Após aplicar a correção, regenerar o relatório e verificar:

1. **Fatura 6437:**
   - Prod. Auferida = 0
   - Desempenho = 0.00000
   - Valor FNS = 0.4 (antes = N/A) ✓

2. **Fatura 6435:**
   - Desempenho = 0.75440
   - Valor FNS = 0.9 ✓

3. **Fatura 6445:**
   - Valor FNS sincroniza com Log ✓

