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
