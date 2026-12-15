# Instruções de Teste - Validação da Correção

> **Aviso:** As instruções abaixo descrevem uma alteração que causou `#VALUE!`
> e foi retirada. Os resultados e percentuais apresentados não foram validados;
> não utilize a presença de `IFERROR` como critério de aprovação.

## 🧪 Teste Passo a Passo

### Passo 1: Compilação e Build

```bash
# Navegar para o diretório do projeto
cd /projetos/prometheus/src/prometheus-core

# Limpar e compilar
mvn clean compile

# Se houver testes automatizados
mvn test

# Fazer build completo
mvn clean install
```

**Resultado esperado:**
```
[INFO] BUILD SUCCESS
```

---

### Passo 2: Regenerar Relatório

Execute o ajuste BRE202500127 para regenerar o arquivo Excel com a correção:

```bash
# Executar via aplicação (método específico do seu sistema)
# O relatório será salvo em:
# src/prometheus-core/Demonstrativos/FOTON_03034_2023/Equipes de Grupo 01/
#   SIGCT_MemoriaCalculo_BRE202500127.xlsx
```

**Verificar log:**
```bash
grep "Contrato.*2945" src/tests/logs/ajuste_BRE202500127.log | head -5
```

---

### Passo 3: Validação em Excel

Abra o arquivo regenerado:
```
SIGCT_MemoriaCalculo_BRE202500127.xlsx
```

#### 3.1 Verificar Fatura 6437 (Fatura problemática)

1. Ir para a aba **"Memória de Cálculo"**
2. Localizar a seção da **Fatura 6437** (Outubro/2025)
3. Procurar a coluna **"Valor FNS"**

**Antes da correção:**
```
Valor FNS = "N/A" ❌
```

**Depois da correção:**
```
Valor FNS = 0.4 ✅
```

#### 3.2 Verificar Fórmula em Excel

1. Clicar na célula de "Valor FNS" (Fatura 6437)
2. Olhar na barra de fórmulas (topo do Excel)

**Deve conter:**
```excel
=if(and(trunc(iferror(I...,0),2)>=Equipe!H16,...), Equipe!J16)
+if(and(trunc(iferror(I...,0),2)>=Equipe!H17,...), Equipe!J17)
```

**Deve ter:** `iferror(...,0)` ✅  
**Não deve ter:** `if (!"N/A"...)` ✅

#### 3.3 Verificar Fatura 6435 (Fatura conforme)

1. Localizar seção da **Fatura 6435** (Setembro/2025)
2. Verificar coluna **"Valor FNS"**

**Deve continuar:**
```
Valor FNS = 0.9 ✅ (sem mudança)
```

#### 3.4 Verificar Fatura 6445 (Fatura com divergência)

1. Localizar seção da **Fatura 6445** (Julho/2026)
2. Verificar coluna **"Valor FNS"**

**Antes da correção:**
```
Valor FNS = 1.0 ❌ (conflitava com log)
```

**Depois da correção:**
```
Valor FNS = 0.9 ✅ (sincronizado com log)
```

---

### Passo 4: Comparar com Log

#### 4.1 Fatura 6437

```bash
grep "FNS CALCULADO.*6437" src/tests/logs/ajuste_BRE202500127.log
```

**Esperado:**
```
NOTICE:  FNS CALCULADO: 2945 6437 21 0.4
```

**Validação:**
```
Log = 0.4
Excel = 0.4 ✅ SINCRONIZADO
```

#### 4.2 Fatura 6435

```bash
grep "FNS CALCULADO.*6435" src/tests/logs/ajuste_BRE202500127.log
```

**Esperado:**
```
NOTICE:  FNS CALCULADO: 2945 6435 21 0.9
```

**Validação:**
```
Log = 0.9
Excel = 0.9 ✅ SINCRONIZADO
```

#### 4.3 Fatura 6445

```bash
grep "FNS CALCULADO.*6445" src/tests/logs/ajuste_BRE202500127.log
```

**Esperado:**
```
NOTICE:  FNS CALCULADO: 2945 6445 21 0.9
```

**Validação:**
```
Log = 0.9
Excel = 0.9 ✅ SINCRONIZADO
```

---

### Passo 5: Teste Completo de Todas as 17 Faturas

```bash
grep "FNS CALCULADO.*2945" src/tests/logs/ajuste_BRE202500127.log | \
  grep -E "5261|6434|6435|6436|6437|6438|6439|6440|6445|6446|6447"
```

**Validar cada linha:**

| Fatura | Log | Verificar no Excel |
|--------|-----|-------------------|
| 5261 | 0.9 | Memória = 0.9 |
| 6434 | 0.9 | Memória = 0.9 |
| 6435 | 0.9 | Memória = 0.9 |
| 6436 | 0.4 | Memória = 0.4 |
| 6437 | 0.4 | Memória = 0.4 |
| 6438 | 0.4 | Memória = 0.4 |
| 6439 | 0.4 | Memória = 0.4 |
| 6440 | 0.4 | Memória = 0.4 |
| 6445 | 0.9 | Memória = 0.9 |
| 6446 | 0.9 | Memória = 0.9 |
| 6447 | 0.9 | Memória = 0.9 |

**Resultado esperado:**
```
✅ 100% das faturas sincronizadas (11/11)
```

---

## 🔍 Teste de Regressão

### Verificar que Nada Quebrou

#### 1. Outras Equipes/Contratos

Se houver outros relatórios, regenerá-los e verificar:
```bash
# Relatório de outra equipe
# Verificar se gera sem erros
# Comparar FNS com log
```

#### 2. Desempenho

Medir tempo de geração:
```bash
# Antes: X segundos
# Depois: Deve ser similar (sem overhead de IFERROR)
```

#### 3. Relatórios Anteriores

Abrir relatórios antigos em Excel:
```bash
# Devem continuar abrindo sem problemas
# Fórmulas antigas devem funcionar
# (compatibilidade retroativa garantida)
```

---

## ✅ Checklist de Validação

Marcar cada item após validação:

```
Compilação:
  [ ] mvn clean compile executado com sucesso
  [ ] Sem erros de compilação
  [ ] BUILD SUCCESS no final

Regeneração:
  [ ] Relatório BRE202500127 regenerado
  [ ] Sem exceções durante geração
  [ ] Arquivo Excel criado/atualizado

Excel - Fatura 6437:
  [ ] Coluna "Valor FNS" = 0.4 (não N/A)
  [ ] Fórmula contém "iferror(...,0)"
  [ ] Fórmula é válida (sem erros #REF!)

Excel - Fatura 6435:
  [ ] Coluna "Valor FNS" = 0.9 (sem mudança)
  [ ] Continua funcionar normalmente

Excel - Fatura 6445:
  [ ] Coluna "Valor FNS" = 0.9 (antes era 1.0)
  [ ] Sincronizado com log

Log vs Excel - Fatura 6437:
  [ ] Log = 0.4
  [ ] Excel = 0.4
  [ ] ✅ SINCRONIZADO

Log vs Excel - Fatura 6435:
  [ ] Log = 0.9
  [ ] Excel = 0.9
  [ ] ✅ SINCRONIZADO

Log vs Excel - Fatura 6445:
  [ ] Log = 0.9
  [ ] Excel = 0.9
  [ ] ✅ SINCRONIZADO

Teste Completo:
  [ ] 11 faturas testadas
  [ ] 11 sincronizadas (100%)
  [ ] 0 divergências

Regressão:
  [ ] Outras equipes funcionam
  [ ] Desempenho similar
  [ ] Relatórios antigos funcionam
  [ ] Sem compatibilidade quebrada

Resultado:
  [ ] ✅ APROVADO PARA DEPLOY
  [ ] ❌ REJEITADO (descrever problema)
```

---

## 🚨 Troubleshooting

### Problema: Célula ainda mostra "N/A"

**Causa possível:**
- Excel cache não foi atualizado
- Arquivo salvo antes da regeneração completa

**Solução:**
1. Fechar Excel completamente
2. Regenerar relatório novamente
3. Abrir arquivo fresh (não cache)

### Problema: Fórmula tem erro #REF!

**Causa possível:**
- Células de referência (Equipe!H16, etc.) não existem
- Aba "Equipe" foi deletada

**Solução:**
1. Verificar que aba "Equipe" existe
2. Verificar que células H16, I16, J16 têm valores
3. Se faltar, regenerar relatório

### Problema: IFERROR não funciona (Excel muito antigo)

**Causa possível:**
- Excel versão < 2010 (IFERROR foi introduzido no Excel 2010)

**Solução:**
1. Atualizar Excel para versão >= 2010
2. Ou usar IF(ISERROR(...), 0, ...) em lugar de IFERROR (compatibilidade)

### Problema: Log não foi regenerado

**Causa possível:**
- Ajuste BRE202500127 não foi re-executado
- Log anterior ainda em memória

**Solução:**
1. Parar e reiniciar aplicação
2. Executar ajuste BRE202500127 novamente
3. Verificar timestamp do arquivo de log

---

## 📞 Suporte

Se encontrar problemas não listados:

1. Verificar arquivo: **VALIDACAO_CORRECAO.md**
   - Contém testes de comportamento esperado

2. Verificar arquivo: **COMPARACAO_ANTES_DEPOIS.md**
   - Contém matriz de impacto

3. Verificar arquivo: **PLANO_CORRECAO_AbaCalculosSprint.md**
   - Contém detalhes técnicos da implementação

4. Contatar desenvolvedor
   - Fornecendo: screenshot do problema + log de erro

