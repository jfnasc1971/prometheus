#!/projetos/caixa/sigct/sustentacao/bin/.venv/bin/python
"""
Gera o relatorio financeiro detalhado por termo ajustado e fatura em lista_termos_emitidos.csv.
Remove o CSV de saida anterior antes de gerar o novo arquivo.
Executa consultas estritamente somente-leitura via /projetos/caixa/sigct/sustentacao/bin/db.py.

Colunas geradas:
  CONTRATO;EQUIPE;GRUPO;AREA;COMUNIDADE;TERMO AJUSTADO;FATURA;TERMO DE AJUSTE;VALOR FINANCEIRO

Termos ajustados com diferenca financeira igual a 0 sao listados com TERMO DE AJUSTE = "-" e VALOR FINANCEIRO = 0.

Uso:
  ./relatorio_finaceiro.py                                 # gera lista_termos_emitidos.csv (equipes.txt)
  ./relatorio_finaceiro.py --saida outro_arquivo.csv       # define caminho de saida
  ./relatorio_finaceiro.py --justificativa "TESTE AJUSTE"  # filtra justificativa do ajuste
"""

import argparse
import csv
import os
import sys
from collections import defaultdict
from decimal import Decimal

BIN_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
if BIN_DIR not in sys.path:
    sys.path.insert(0, BIN_DIR)

import db  # noqa: E402


def fmt_brl(val):
    if val is None:
        return "-"
    s = f"{val:,.2f}".replace(",", "X").replace(".", ",").replace("X", ".")
    return f"R$ {s}"


def fmt_csv_num(val, sep):
    if val is None or val == 0:
        return "0"
    s = f"{val:.2f}"
    return s.replace(".", ",") if sep == ";" else s


def carregar_equipes(args):
    if args.equipes:
        return [e.strip() for e in args.equipes if e.strip()]
    if not os.path.exists(args.equipes_file):
        raise SystemExit(f"Arquivo de equipes nao encontrado: {args.equipes_file}")
    equipes = []
    with open(args.equipes_file, "r", encoding="utf-8") as f:
        for line in f:
            line = line.split("#", 1)[0].strip()
            if line:
                equipes.append(line)
    return equipes


def consultar_termos(cur, equipes, justificativa):
    sql = """
        WITH ult_ajuste AS (
            SELECT ae.nu_equipe, max(a.nu_ajuste) AS nu_ajuste
            FROM gct.gcttb184_ajuste_agil a
            INNER JOIN gct.gcttb187_ajuste_agil_equipe ae ON ae.nu_ajuste = a.nu_ajuste
            WHERE a.de_justificativa_alteracao = %s
            GROUP BY ae.nu_equipe
        )
        SELECT
            c.no_contrato AS contrato,
            e.co_equipe AS equipe,
            tg.no_tipo_grupo AS grupo,
            ai.no_sigla_area AS area,
            com.no_comunidade AS comunidade,
            teo.co_termo AS termo_ajustado,
            f.de_fatura AS fatura,
            taj.co_termo AS termo_de_ajuste,
            round(coalesce(tae.vr_diferenca, 0), 2) AS valor_financeiro,
            f.dt_final_fatura
        FROM
            gct.gcttb010_contrato c
            INNER JOIN gct.gcttb087_equipe e ON e.nu_contrato = c.nu_contrato
            INNER JOIN gct.gcttb032_tipo_grupo tg ON tg.nu_tipo_grupo = e.nu_tipo_grupo
            INNER JOIN gct.gcttb001_area_interna ai ON ai.nu_area_interna = e.nu_area_interna
            INNER JOIN gct.gcttb405_comunidade com ON com.nu_comunidade = ai.nu_comunidade
            INNER JOIN ult_ajuste u ON u.nu_equipe = e.nu_equipe
            INNER JOIN gct.gcttb186_termo_ajuste_equipe tae
              ON tae.nu_ajuste = u.nu_ajuste
             AND tae.nu_equipe = e.nu_equipe
            LEFT JOIN gct.gcttb170_termo_equipe taj
              ON taj.nu_termo_equipe = tae.nu_termo_equipe
             AND taj.nu_tipo_termo = 12
            INNER JOIN gct.gcttb170_termo_equipe teo
              ON teo.nu_termo_equipe = tae.nu_termo_equipe_original
            LEFT JOIN gct.gcttb102_fatura f
              ON f.nu_fatura = teo.nu_fatura_gerada
        WHERE
            e.co_equipe = ANY(%s)
        ORDER BY
            tg.no_tipo_grupo,
            e.co_equipe,
            f.dt_final_fatura,
            teo.co_termo
    """
    cur.execute(sql, (justificativa, equipes))
    return cur.fetchall()


def main():
    parser = argparse.ArgumentParser(
        description="Gera lista_termos_emitidos.csv com todos os termos ajustados, faturas e TMAEs."
    )
    parser.add_argument("equipes", nargs="*", help="Codigos de equipes especificas (padrao: equipes.txt).")
    parser.add_argument("--equipes-file", default="equipes.txt", help="Arquivo com lista de equipes.")
    parser.add_argument("--justificativa", default="TESTE AJUSTE", help="Justificativa do ajuste de teste.")
    parser.add_argument("--saida", default="lista_termos_emitidos.csv", help="Arquivo CSV de saida.")
    parser.add_argument("--sep", default=";", help="Separador CSV (padrao: ';').")
    args = parser.parse_args()

    equipes = carregar_equipes(args)

    with db.readonly_cursor() as cur:
        rows = consultar_termos(cur, equipes, args.justificativa)

    colunas = [
        "CONTRATO",
        "EQUIPE",
        "GRUPO",
        "AREA",
        "COMUNIDADE",
        "TERMO AJUSTADO",
        "FATURA",
        "TERMO DE AJUSTE",
        "VALOR FINANCEIRO",
    ]

    os.makedirs(os.path.dirname(args.saida) or ".", exist_ok=True)
    if os.path.exists(args.saida):
        os.remove(args.saida)

    with open(args.saida, "w", encoding="utf-8-sig", newline="") as f:
        writer = csv.writer(f, delimiter=args.sep)
        writer.writerow(colunas)
        for r in rows:
            vr = r["valor_financeiro"] or Decimal("0")
            if vr == 0:
                termo_aj = "-"
                vr_txt = "0"
            else:
                termo_aj = r["termo_de_ajuste"] or "-"
                vr_txt = fmt_csv_num(vr, args.sep)
            writer.writerow(
                [
                    r["contrato"],
                    r["equipe"],
                    r["grupo"],
                    r["area"],
                    r["comunidade"],
                    r["termo_ajustado"] or "",
                    r["fatura"] or "",
                    termo_aj,
                    vr_txt,
                ]
            )

    # Resumo consolidado por grupo no terminal
    tot_geral = Decimal("0")
    tot_com_dif = 0
    tot_zerados = 0
    tot_por_grupo = defaultdict(lambda: [set(), 0, 0, Decimal("0")])
    tmaes_distintos = set()
    for r in rows:
        vr = r["valor_financeiro"] or Decimal("0")
        tot_geral += vr
        if vr != 0:
            tot_com_dif += 1
            tot_por_grupo[r["grupo"]][1] += 1
            if r["termo_de_ajuste"]:
                tmaes_distintos.add(r["termo_de_ajuste"])
                tot_por_grupo[r["grupo"]][0].add(r["termo_de_ajuste"])
        else:
            tot_zerados += 1
            tot_por_grupo[r["grupo"]][2] += 1
        tot_por_grupo[r["grupo"]][3] += vr

    hdr = f"{'GRUPO':<22} {'TMAES':>6} {'COM DIF.':>9} {'ZERADOS':>9} {'TOTAL LIN.':>11} {'VALOR FINANCEIRO':>18}"
    print(hdr)
    print("-" * len(hdr))
    for grp, (tmaes, qtd_dif, qtd_zer, soma) in sorted(tot_por_grupo.items()):
        print(f"{grp:<22} {len(tmaes):>6} {qtd_dif:>9} {qtd_zer:>9} {qtd_dif + qtd_zer:>11} {fmt_brl(soma):>18}")
    print("=" * len(hdr))
    print(
        f"{'TOTAL GERAL':<22} {len(tmaes_distintos):>6} {tot_com_dif:>9} {tot_zerados:>9} "
        f"{len(rows):>11} {fmt_brl(tot_geral):>18}"
    )
    print(f"\nArquivo gerado: {args.saida}")


if __name__ == "__main__":
    main()
