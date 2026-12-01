```
 ____                           _
|  _ \ _ __ ___  _ __ ___   ___| |_ ___ _   _ ___
| |_) | '__/ _ \| '_ ` _ \ / _ \ __/ _ \ | | / __|
|  __/| | | (_) | | | | | |  __/ ||  __/ |_| \__ \
|_|   |_|  \___/|_| |_| |_|\___|\__\___|\__,_|___/
```

# Prometheus Engine: gerador de memórias de cálculo

> Da mitologia grega: um semideus que roubou o fogo do Olimpo para entregar aos homens e libertá-los do medo do desconhecido.

O Prometheus é um programa de linha de comando que gera as **memórias de cálculo de faturamento do SIGCT**. Para cada equipe, ele consulta o banco PostgreSQL do SIGCT e monta uma planilha Excel com o passo a passo do cálculo:
- vigências dos membros;
- pagamentos (termos emitidos);
- indicadores de qualidade;
- valor devido;
- ajuste (diferença entre o valor devido e o que foi pago).

As planilhas usam fórmulas, não valores fixos. Assim, quem confere vê de onde cada número vem.

---

## Sumário

1. [Estrutura do repositório](#estrutura-do-repositório)
2. [Requisitos](#requisitos)
3. [Configuração](#configuração)
4. [Como gerar as planilhas](#como-gerar-as-planilhas)
5. [O que é gerado](#o-que-é-gerado)
6. [Arquitetura](#arquitetura)
7. [Testes](#testes)
8. [Limitações conhecidas](#limitações-conhecidas)
9. [Histórico da versão 2.5](#histórico-da-versão-25)
10. [Pendências](#pendências)

---

## Estrutura do repositório

```
prometheus/
├── build/
│   ├── build.sh             # script: ant + cópia do jar; "--tests" roda os testes; "commit 'msg'" também faz commit, push e tag
│   ├── build.xml            # build com Ant: número de build, versão, mvn install, cópia do jar
│   ├── build.properties     # versão (app.version) e pasta de destino do jar (/projetos/lib)
│   └── build.number         # contador de builds (atualizado pelo Ant)
├── bin/
│   ├── gerar_planilha.sh    # execução no Linux (perfil local) e lista dos valores de ajuste
│   ├── gerar_planilhas.bat  # execução no Windows (perfil prd)
│   ├── verificar_planilha.sh # lista o "Valor Ajuste" das planilhas SIGCT_*.xlsx de uma pasta (usa ssconvert)
│   └── executar_ajuste.sh   # simula (com rollback) a remoção/recálculo do ajuste ágil de uma equipe
├── commit                   # script: pull + commit dos arquivos rastreados + push ("./commit 'msg'")
└── prometheus-core/         # o gerador (projeto Maven independente)
    ├── pom.xml              # único POM: versões de Java, Spring, POI e log4j, dependências e empacotamento
    ├── equipes.txt          # equipes a processar (uma por linha, # comenta)
    ├── contratos.txt        # contratos a processar (todas as equipes do contrato)
    ├── demandas.txt         # demandas a processar (RelatorioDemanda)
    ├── src/main/java/org/prometheus/
    │   ├── relatorios/      # RelatorioEquipe (main), RelatorioDemanda e as abas da planilha
    │   ├── indicador/       # cálculo dos indicadores de qualidade
    │   ├── service/         # consultas ao banco (JDBC)
    │   ├── dto/             # objetos de dados
    │   └── utils/           # utilitários de POI, datas e banco; geradores de DTO/Service
    ├── src/main/resources/  # perfis de banco, log4j2.xml, build/repoinfo.properties, SQL de apoio, expsql
    └── src/test/            # testes automatizados
```

> Os scripts `build/build.sh` e `commit` **não incluem arquivos novos** no commit: eles só os listam. Use `git add` para o que deve ir para o repositório. Isso evita enviar planilhas com dados de contrato ou arquivos com credenciais ao GitHub.

## Requisitos

| Item | Versão |
|---|---|
| Java para **executar** | **JDK 8** (padrão dos scripts). Desde o Spring 5.3, o jar também roda em Java 17/21. |
| Java para **compilar e testar** | 8 ou mais recente; o código continua compilado para Java 8. |
| Maven / Ant | Maven 3.10.2 e Ant 1.10.18 (as mais novas que rodam em Java 8) |
| Banco | PostgreSQL do SIGCT (schema `gct`) |

Principais bibliotecas, todas nas versões mais novas que suportam Java 8: Spring 5.3.39 (só injeção de dependências e JDBC), Apache POI 5.5.1, log4j 2.26.1, PostgreSQL JDBC 42.7.15 e commons-dbcp2 2.14.0. Testes: JUnit 5.14.5 e Mockito 4.11.0.

## Configuração

### Credenciais do banco

**Não há senhas no código.** Usuário e senha vêm de variáveis de ambiente, ou de `-Dvariavel=valor` na linha de comando:

```bash
export PROMETHEUS_DB_PASSWORD='...'   # obrigatório
export PROMETHEUS_DB_USER=gct         # opcional (padrão: gct)
```

Sem a senha, o programa para com a mensagem `Senha do banco não informada...`. Veja o modelo em `prometheus-core/src/main/resources/application.properties.example`.

### Perfis

O perfil é escolhido com `-Dspring.profiles.active=<perfil>`. Sem essa opção, usa `local`.

| Perfil | Banco | Observação |
|---|---|---|
| `local` (padrão) | `gctprd01@localhost` | Banco de **desenvolvimento**, apesar do "prd" no nome |
| `des` | `sigctdes@sctdedadlx0012.df.caixa` | Desenvolvimento CAIXA |
| `tqs` | `sigcttqs@sctdedadlx0015.df.caixa` | Testes CAIXA |
| `prd` | `sigctdes@sctdedadlx0012.df.caixa` | Usado pelo `bin/gerar_planilhas.bat`. Hoje aponta para o mesmo banco do `des` |

Ao iniciar, o log mostra a conexão em uso:

```
AppConfig - PERFIL: local | BANCO: gctprd01@localhost | USUARIO: gct
```

### Pasta de saída

O padrão é `/projetos/caixa/sigct/sustentacao/STRY00094927/tests/logs`. Para mudar:

```bash
-Dprometheus.saida=/caminho/da/saida
```

## Como gerar as planilhas

### Compilar

Use o script `build/build.sh`, que roda o Ant (`build/build.xml`). Ele pode ser chamado de qualquer pasta:

```bash
cd /projetos/prometheus
./build/build.sh            # gera o jar sem rodar os testes
./build/build.sh --tests    # gera o jar rodando todos os testes; para se algum falhar
```

O script:
- incrementa o `build/build.number`;
- grava versão e commit em `build.properties` e `repoinfo.properties`;
- roda `mvn clean install`;
- copia o jar para `/projetos/lib/prometheus.jar`.

O `--tests` inclui a comparação com planilhas de referência (ver [Testes](#testes)), que usa o banco. Por isso, exporte `PROMETHEUS_DB_PASSWORD` antes.

### Executar

**Uma equipe:**
```bash
export PROMETHEUS_DB_PASSWORD='...'
java -Dfile.encoding=UTF-8 -jar prometheus.jar BRE202500155
```

**Várias equipes ou contratos:** rode sem argumento, a partir da pasta que contém `equipes.txt` e/ou `contratos.txt`:
```
# equipes.txt
BRE202500155
#SUE202500010   <- linha comentada, ignorada
```
O `contratos.txt` funciona igual, mas recebe o código do contrato (ex.: `08663/2018`) e processa todas as equipes dele.

**Scripts prontos** (pasta `bin/`): `bin/gerar_planilha.sh` (Linux) e `bin/gerar_planilhas.bat` (Windows). Os dois verificam se `PROMETHEUS_DB_PASSWORD` está definida.

### Resumo da execução

No fim, o programa mostra a situação de cada equipe:

```
RESUMO
----------------------------------------------------
BRE202500155: OK
BRE202600051: IGNORADA (Milheiros não implementado)
SUE202500010: OK (com 2 fórmula(s) inválida(s); ver WARN no log)
XXX_INEXISTENTE: SEM FATURAMENTO
SPE202600040: ERRO: Erro ao consultar o banco em FaturamentoService | causa: ...
----------------------------------------------------
2 gerada(s), 1 sem faturamento, 1 ignorada(s), 0 não encontrada(s), 1 com erro
Encerrado COM ERROS :(
```

- Uma falha numa equipe **não interrompe** as demais.
- **Código de saída:** `0` se não houve erro e `1` se alguma equipe falhou. Equipes ignoradas e sem faturamento não contam como erro.
- Fórmulas que o POI não consegue montar não impedem a geração. Elas são contadas, registradas como `WARN` no log (com aba, célula e fórmula) e mostradas no resumo.
- O arquivo `consolidado.csv` na pasta de saída lista o **valor do ajuste** de cada equipe gerada.

## O que é gerado

Um arquivo `SIGCT_MemoriaCalculo_<EQUIPE>.xlsx` por equipe. As abas dependem de três características da equipe:

| Característica | Valores |
|---|---|
| Distribuição dos profissionais | **GLOBAL** ou **PERFIL** |
| Tipo de atendimento | **ACIONAMENTO** ou **SPRINT** |
| Casos especiais | grupo **G4**, contrato **Unisys** (nº 899) |

| Aba | Conteúdo | Classe(s) |
|---|---|---|
| Equipe | dados da equipe e faturamentos | `AbaEquipe` |
| Vigências | membros por período | `AbaVigenciaMembros` |
| Pagamentos | termos emitidos e valor pago | `AbaPagamentos` / `AbaPagamentosPerfil` |
| Memória de Cálculo | insumos e indicadores por fatura | `AbaCalculosAcionamento`, `…Perfil`, `…Unisys`, `AbaCalculosG4`, `AbaCalculosSprint`, `…SprintPerfil` |
| Cálculo Valor Devido | valor devido por fatura (ou por perfil) | `AbaCalculoValorDevido` / `AbaCalculoValorDevidoPerfil` |
| Ajuste | valor devido − valor pago | `AbaAjuste` |

A escolha das abas é feita em `RelatorioEquipe.gerar(...)`.

## Arquitetura

- **Ponto de entrada:** `org.prometheus.relatorios.RelatorioEquipe#main`. É a `mainClass` do jar com todas as dependências.
- **Contexto Spring:** `AppConfig` carrega `profile-<perfil>.xml`, que define o datasource (dbcp2) e faz a varredura de componentes de `org.prometheus`.
- **Consultas:** cada `*Service` monta o SQL com `PreparedStatement` e parâmetros `?`, e converte o resultado em DTO.
  - Um erro de banco vira `PrometheusException`.
  - `DBUtil.close` fecha os recursos sem esconder o erro original.
- **Abas:** cada aba é um `@Component` que herda de `Relatorio`, que reúne os utilitários de estilos, fontes, células e fórmulas.
  - As variantes GLOBAL e PERFIL de Pagamentos e Valor Devido herdam de `AbaPagamentosBase` e `AbaCalculoValorDevidoBase`. Essas bases cuidam de criar a aba, montar o cabeçalho e escrever a linha de TOTAL.
- **Indicadores:** `Indicador` define o contrato, e `IndicadorFactory` / `IndicadorSprintFactory` escolhem a implementação pela sigla. Cada indicador escreve seus insumos e devolve a célula com o valor.
  - Acionamento: IEQDEP, IEQDES, IEQNP, IEQPRD, IEQQET, IEQQL, IEQQPZ, IEQRDA, IEQVAN, ISET.
  - Sprint: IEQNP, IEQPR, IEQPRD, IEQRDA, IEQVA, IEQVAN, ISET.
- **Constantes de negócio:** em `EquipeDTO`, com `isMilheiros()` (tipo de grupo 70), `isContratoUnisys()` (contrato 899) e `isGrupoG4()`.

## Testes

```bash
cd /projetos/prometheus
./build/build.sh --tests         # build completo rodando todos os testes
mvn -f prometheus-core/pom.xml test   # só os testes, sem gerar jar nem mexer no build.number
```

| Teste | O que cobre |
|---|---|
| `IndicadoresQualidadeTest` | IEQQL, IEQQET e IEQQPZ: casos normais, limites e N/A |
| `IndicadoresSprintTest` | IEQNP, IEQPR (incluindo a fórmula de dias trabalhados) e IEQVA |
| `AbaCalculoValorDevidoTest` | valor devido GLOBAL e PERFIL, com e sem FNS |
| `AbaPagamentosTest` | pagamentos GLOBAL e PERFIL, e os insumos de valor pago |

Os testes montam a planilha em memória, usam serviços simulados (Mockito) e avaliam as fórmulas com o próprio POI. Não precisam de banco.

### Comparação com planilhas de referência

O `RelatorioEquipeGoldenTest` gera as planilhas de verdade e compara, célula a célula, as abas **Cálculo Valor Devido** e **Ajuste** com planilhas de referência já conferidas (tolerância de 0,01). Ele só roda quando pedido e precisa do banco.

1. Liste as equipes em `prometheus-core/src/test/resources/golden/equipes.csv`:
   ```
   BRE202500155;Demonstrativos/referencia/SIGCT_MemoriaCalculo_BRE202500155.xlsx
   ```
   Guarde as planilhas de referência fora do git, por exemplo em `Demonstrativos/`, que é ignorado, porque elas contêm dados de contrato.
2. Execute:
   ```bash
   export PROMETHEUS_DB_PASSWORD='...'
   mvn -f prometheus-core/pom.xml test -Dgolden=true -Dtest=RelatorioEquipeGoldenTest
   ```

## Limitações conhecidas

- **Milheiros não está implementado.** As equipes do tipo de grupo 70, hoje todas do contrato Unisys, são **ignoradas**: não geram planilha e aparecem como `IGNORADA` no resumo. As classes `AbaCalculosMilheiros` e `AbaCalculoValorDevidoMilheiros` existem, mas não estão em uso.
- **IEQPR:** "Qt. Dias Trabalhados" é `dias + extras/membros`. As ausências são consultadas, mas não entram no cálculo, por decisão de negócio.
- **Java 8 como limite:** as bibliotecas estão nas últimas versões compatíveis com Java 8. Spring 6/7, POI 6, log4j 3, JUnit 6 e Mockito 5 exigem Java 11 ou 17.
- **Conexão sem SSL:** os perfis `local`, `des` e `tqs` usam `sslmode=disable`.
- **Memória de demanda:** `RelatorioDemanda` ainda imprime as exceções e segue em frente, sem o tratamento de erros por equipe descrito acima.

## Histórico da versão 2.5

A versão 2.5 (branch `feature/2.5`) não mudou nenhuma regra de cálculo. Para garantir isso, as planilhas de 10 equipes, uma de cada tipo de equipe, foram geradas antes e depois das mudanças e comparadas célula a célula (fórmulas, valores, estilos, mesclagens e larguras). A única diferença é intencional: a equipe Milheiros, que agora é ignorada.

### Segurança e configuração
- Usuário e senha do banco saíram dos arquivos `application-*.properties` e do script `expsql`, e passaram a vir de variáveis de ambiente.
- Ficou fácil ver qual banco está em uso: o log mostra perfil, banco e usuário.
- O perfil `prd`, usado pelo `.bat`, foi recriado.
- O `.gitignore` foi completado, e os arquivos de backup e log foram removidos do repositório.

### Dependências
- log4j 2.1 → 2.24.3. A versão antiga era afetada pelo Log4Shell (CVE-2021-44228).
- O jackson-databind 2.8.8 foi removido: só era usado por engano numa cláusula `throws`.
- postgresql 42.2.17 → 42.7.4 e commons-dbcp2 2.0 → 2.12.0.

### Tratamento de erros
- Erros de banco não são mais "engolidos". Antes, uma falha de SQL virava uma lista vazia, e a planilha simplesmente não era gerada, sem aviso.
- O programa mostra um resumo por equipe e termina com código de saída 1 quando há erro.
- Fórmulas inválidas são contadas e aparecem no resumo.
- Correções:
  - arquivos que não eram fechados;
  - código morto em `createFile`;
  - `NullPointerException` em `DBUtil.close`, que escondia o erro real de conexão.
- Os valores fixos `70L`, `899L` e `"Equipes de Grupo 04"` viraram constantes e métodos nomeados.

### Testes
- Foram criados os testes automatizados (JUnit 5 + Mockito) e o teste de comparação com planilhas de referência.

### Refatoração
- As abas Pagamentos e Cálculo Valor Devido ganharam classes base comuns às variantes GLOBAL e PERFIL.

### Correções de bugs
- **IEQPR:** a fórmula de "Qt. Dias Trabalhados" usava o valor fixo da quantidade de membros em vez da referência da célula. O resultado não muda.
- **Milheiros:** as equipes geravam planilha com 33 fórmulas `'null'` na aba de valor devido. Agora são ignoradas até o tipo de contratação ser implementado.
- **`gerar_planilhas.bat`:** usava um perfil `prd` que não existia.

### Arrumação do repositório
- Removidos arquivos sem uso:
  - `build.linux.xml` e `build.win.xml` (idênticos entre si e sem uso);
  - o cache da extensão Ant;
  - `CustomColorExample.xlsx` e `Template.xlsx`;
  - as cópias locais dos XSD do Spring e o `applicationContext.xml`, que não era carregado;
  - as pastas de build antigas `prometheus-ear` e `prometheus-web`.
- Scripts `build` e `commit`:
  - a mensagem do commit passou a ser obrigatória;
  - arquivos novos não são mais adicionados automaticamente;
  - a recriação da tag de versão foi corrigida.
- `verificar_planilha.sh` agora procura as planilhas pelo nome atual (`SIGCT_*.xlsx`).
- A versão do Ant foi atualizada para 2.5.
- Scripts de execução (`gerar_planilha.sh`, `gerar_planilhas.bat`, `verificar_planilha.sh`, `executar_ajuste.sh`) reunidos em `bin/`; script de build e arquivos do Ant em `build/`.
- Removidos o POM pai (`pom.xml` da raiz) e os rascunhos `estudos.sql`, `template.sql` e `Template_Memoria_Calculo_Demanda.xlsx`. O `prometheus-core` virou um projeto Maven independente, com as versões no próprio `pom.xml`.

## Versão 2.5.1

- **Apache POI 4.1.2 → 5.5.1.** É a versão mais nova que ainda roda em Java 8; a 6.0 exige Java 17.
  - O código não precisou mudar: todas as classes do POI usadas existem na 5.5.1.
  - Validação com 9 equipes de referência: fórmulas, estilos, mesclagens e larguras idênticos.
  - As únicas diferenças estão nos valores calculados guardados no arquivo, no 15º dígito significativo (erro relativo de até 4×10⁻¹⁵). Nenhum valor muda nos centavos, e o Excel recalcula as fórmulas ao abrir.
- **Demais bibliotecas, nas versões mais novas que suportam Java 8:**
  - Spring 4.3.30 → 5.3.39; removido o `spring-web`, que nenhuma classe usava.
  - log4j 2.24.3 → 2.26.1, PostgreSQL JDBC 42.7.4 → 42.7.15, commons-dbcp2 2.12.0 → 2.14.0.
  - JUnit 5.10.3 → 5.14.5. Mockito e Byte Buddy continuam na 4.11.0 e na 1.15.11 (o Mockito 5 exige Java 11).
- **Plugins do Maven:** compiler 3.1 → 3.16.0, jar 3.2.2 → 3.5.1, surefire 3.2.5 → 3.6.1; assembly fixado em 3.8.0.
- **Ferramentas de build da máquina:** Maven 3.6.1 → 3.10.2 e Ant 1.9.16 → 1.10.18 (links em `/projetos/opt`).
- **Jar com dependências:** passou a usar um descritor próprio (`src/assembly/jar-with-dependencies.xml`) que junta os `META-INF/spring.handlers`, `spring.schemas` e `services` de todas as bibliotecas. Com o Spring 5, o descritor padrão deixava só os de um jar, e o contexto XML não carregava.
- **Validação:** 24 testes sem falha. As 9 planilhas de referência saíram idênticas às geradas com o POI 5.5.1. O jar também roda em Java 21 com o mesmo resultado.

## Versão 2.5.2

- **Memória de cálculo do acionamento por PERFIL** (`AbaCalculosAcionamentoPerfil`). Os três bugs abaixo estão cobertos pelo `AbaCalculosAcionamentoPerfilTest`.
  - **Média dos indicadores misturava equipes.** Com várias equipes na mesma execução (`equipes.txt`/`contratos.txt`), a média das últimas N faturas usava faturas da equipe anterior, porque a lista ficava num componente singleton e nunca era limpa. Isso afetava a média, o desempenho e o FNS das primeiras faturas de cada equipe. A mesma correção foi aplicada à `AbaCalculosSprintPerfil`.
  - **DPEC somava só a primeira ausência** da fatura.
  - **"Vr. Extras" usava os dias de ausência** a partir do 2º lançamento.
- **Memória de cálculo do Sprint por PERFIL** (`AbaCalculosSprintPerfil`). As correções abaixo estão cobertas pelo `AbaCalculosSprintPerfilTest`.
  - **Valor Previsto somava as ausências.** A fórmula era `sum(Membros:APEC:DPEC)` e passou a ser `(Membros+APEC)-DPEC`. Na equipe de referência BRE202600410, o valor corrigido agora bate com o Valor Previsto dos termos na aba Pagamentos.
  - **Ausências e extras viraram fórmula exata** `(dias/diasFatura)*preço`, no lugar do valor fixo arredondado a 5 casas.
  - **"Tamanho" e "Qt. Membros" da sprint** começam em 0, e não mais com os dias da sprint, quando não há solicitações ou vigências.
  - **O bloco "Solicitações" deixou de sobrescrever os "Dados da Sprint"**, o que acontecia em sprints com até 3 vigências.
  - **A lista de indicadores é consultada uma vez por equipe**, e não mais 3 vezes por fatura.
  - Nenhuma dessas mudanças altera o valor devido nem o ajuste.

## Versão 2.5.3

- **Sprint GLOBAL agora usa os indicadores do contrato** (`AbaCalculosSprint`).
  - A aba passou a usar o `IndicadorSprintFactory`, como a versão Perfil. A parte comum (sprints, indicadores, média das últimas N faturas, desempenho e FNS) foi para a nova `AbaCalculosSprintBase`, herdada pela `AbaCalculosSprint` (GLOBAL) e pela `AbaCalculosSprintPerfil`.
  - Saíram os 3 indicadores fixos e as posições fixas da aba Equipe (`J3:L5`). A média agora usa a quantidade de faturas configurada no contrato, e não mais 3 fixas.
  - A parte que alimenta o Valor Devido GLOBAL (vigências, qt. efetiva, extras, ausências e preço) não mudou.
  - **Efeito:** o FNS e o Valor Devido das equipes GLOBAL Sprint mudam. Nas equipes de teste, em 3 de 6 o ajuste (devido − pago) passou a ser **zero**, ou seja, o valor devido agora bate com o que o SIGCT pagou. Nas outras 3, a diferença que sobra vem de lançamentos entre faturas e não do FNS.
  - Deixa de gerar a fórmula inválida `sum(O0:…)` em sprints sem solicitações.
- **`IndicadorSprintIEQPR`:** não quebra mais quando a sprint não tem vigência de membros (a consulta devolve nulo); nesse caso o indicador fica N/A.
- Testes: `AbaCalculosSprintTest` (novo) e um caso novo do IEQPR no `IndicadoresSprintTest`.

## Pendências

- [ ] **Limpar as senhas antigas do histórico do git.** Antes, trocar as senhas no banco. A limpeza precisa usar regras específicas para as linhas de senha (`git filter-repo` com `regex:`), e não uma troca de texto simples, para não estragar o SQL do histórico.
- [ ] Confirmar a URL do perfil `prd`, que hoje é igual à do `des`.
- [ ] Implementar a contratação Milheiros.
- [ ] Unificar as variantes de cálculo de Acionamento e Sprint (GLOBAL/PERFIL), depois de ampliar os testes.
- [ ] Aplicar o tratamento de erros também ao `RelatorioDemanda`.
- [ ] Avaliar a conexão com SSL (`sslmode=require`).
