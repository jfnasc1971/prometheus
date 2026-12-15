# Prometheus — Gerador de Memórias de Cálculo e Ferramental de Auditoria (SIGCT)

Projeto unificado composto pelo gerador de memórias de cálculo em Java (`src/`) e pelo ferramental de validação, auditoria e base de conhecimento técnica (`ferramental/` e `docs/`), consolidado a partir da demanda `STRY00146860`.

## Estrutura do Repositório

- `src/` — Projeto Java Maven (`prometheus-core`, Java 8, Spring `5.3.39`, Apache POI `5.2.5`), scripts de build Ant/Maven (`build`, `build.xml`, `build.*.xml`) e geradores/verificadores de planilhas (`gerar_planilha.sh`, `verificar_planilha.sh`).
- `ferramental/` — Scripts Python/SQL/Shell de auditoria e validação somente-leitura:
  - `db.py` e `.env.example` (conexão PostgreSQL somente-leitura)
  - `validadores/` (`validar_ajustes_g1.py` a `validar_ajustes_g4.py`)
  - `financeiro/` (`relatorio_financeiro.py`)
  - `sql/` (`00_prepara_teste.sql`)
  - `scripts/` (`teste_ajuste_equipe.sh`)
- `docs/` — Base de conhecimento, regras de negócio e relatórios de referência:
  - `HANDOFF.md` — Guia de transição com regras, pontos de atenção e resultados de referência
  - `ANALISE_ATENDIMENTO.md` — Regras de cálculo de indicadores e atendimento
  - `CONTRATOS_CONFIGURACAO.md` — Mapeamento de parametrizações dos contratos
  - `referencia/` — Relatórios validados dos contratos `03034/2023`, `03438/2023` e `04012/2025`
- `AGENTS.md` — Diretrizes de tom neutro, formatação e escopo para geração de relatórios.

## Build do Projeto Java

Como o projeto Java foi movido para `src/`, execute o build a partir de `/projetos/prometheus/src`:

```bash
cd /projetos/prometheus/src
./build
```

## Validação de FNS nas memórias

Execute o validador do grupo desejado com Python 3, sem dependências
adicionais:

```bash
python3 validacao/validar_memorias_g1.py validacao/Demonstrativos/FOTON_03034_2023/Equipes_de_Grupo_01
python3 validacao/validar_memorias_g2.py validacao/Demonstrativos
python3 validacao/validar_memorias_g3.py validacao/Demonstrativos
python3 validacao/validar_memorias_g4.py validacao/Demonstrativos
```

O diretório é opcional; por padrão é usado `./Demonstrativos`. As memórias
`SIGCT_MemoriaCalculo_<EQUIPE>.xlsx` são buscadas recursivamente. Para cada
memória, o log `ajuste_<EQUIPE>.log` é procurado em `logs/` a partir do
diretório da planilha, subindo até a raiz informada. Os validadores G2, G3 e G4
selecionam os respectivos grupos pela aba **Equipe**; o validador G1 processa
todas as memórias encontradas no diretório informado.

O programa compara o FNS por fatura na aba **Cálculo Valor Devido** com o
indicador 21 do log; faturas explicitamente registradas como `NAO GRAVADO`
são comparadas com `N/A`. Valores numéricos aceitam diferença de até
`0,000000001`. Também compara **Valor Ajuste**, na aba **Ajuste**, com o
valor do termo TMAE no log, aceitando o valor integral ou truncado em duas
casas decimais. Para o ajuste, os validadores G2, G3 e G4 aceitam diferença de até
`0,00000001`, para acomodar resíduos numéricos das fórmulas; o G1 usa a
mesma tolerância do FNS. Um termo `<NULL>` com valor zero é comparado como zero;
um termo nulo com valor diferente de zero é informado como erro.
O programa lê os resultados de fórmulas armazenados no XLSX,
sem recalculá-las: após editar a planilha, recalcule-a e salve-a antes da
validação. Ausência de log, resultados sem referência ou sem valor calculado
e erros nas células são informados como problemas.
Ao final, os validadores exibem um consolidado por memória: equipe,
`OK` ou `NOK`, valor do ajuste no log, valor na memória e diferença
(memória menos log), exibidos com cinco casas decimais. Os valores não disponíveis por erro são exibidos
como `N/D`. O resultado considera também as comparações de FNS; assim, um
ajuste sem divergência pode acompanhar `NOK`. A diferença usa o valor
integral do log antes do arredondamento para exibição e pode ser diferente
de zero mesmo quando o ajuste truncado é aceito na comparação. A formatação
do consolidado não altera os valores usados na validação.

O código de saída é `0` se todas as comparações coincidirem, `1` se houver
divergências ou erros nos arquivos e `2` se o diretório ou as memórias não
forem encontrados.
