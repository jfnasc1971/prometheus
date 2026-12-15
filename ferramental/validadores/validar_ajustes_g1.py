#!/projetos/caixa/sigct/sustentacao/bin/.venv/bin/python
"""
Validador de ajustes das equipes G1 (IEQPR, IEQVA, IEQNP, IEQDEP, FNS, views e TMAE).
Executa consultas estritamente somente-leitura via /projetos/caixa/sigct/sustentacao/bin/db.py
e cruza com os logs gerados por ./teste.sh em tests/logs/<CO_EQUIPE>_teste_ajuste.log.

Uso:
  ./validar_ajustes_g1.py                          # valida todas as equipes de equipes.txt
  ./validar_ajustes_g1.py BRE202500152             # valida equipe(s) especifica(s)
  ./validar_ajustes_g1.py --relatorio tests/relatorio_validacao_g1.md
  ./validar_ajustes_g1.py --resumo                 # oculta tabela detalhada de gcttb172 no terminal
"""

import argparse
import os
import re
import sys
from decimal import Decimal, ROUND_DOWN, ROUND_HALF_UP

BIN_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
if BIN_DIR not in sys.path:
    sys.path.insert(0, BIN_DIR)

import db  # noqa: E402


def trunc_dec(val, casas):
    q = Decimal("10") ** (-casas)
    return val.quantize(q, rounding=ROUND_DOWN)


def fmt_brl(val):
    if val is None:
        return "-"
    s = f"{val:,.2f}".replace(",", "X").replace(".", ",").replace("X", ".")
    return f"R$ {s}"


def fmt_num(val, casas=5):
    if val is None:
        return "-"
    return f"{val:.{casas}f}"


def fmt_fns(val):
    if val is None:
        return "-"
    return f"{val:.2f}"


def fmt_reg_resumo(r):
    if r["nu_ajuste_ant"] is None:
        return "-"
    if not r["reg_detalhes"]:
        return f"= (+{r['reg_faturas_novas']})" if r["reg_faturas_novas"] else "="
    return f"ΔFNS={r['reg_diffs_fns']} ({fmt_brl(r['reg_diff_fic'])})"


def fmt_reg_term(r):
    if r["nu_ajuste_ant"] is None:
        return "-"
    if not r["reg_detalhes"]:
        return f"=(+{r['reg_faturas_novas']})" if r["reg_faturas_novas"] else "="
    return f"dFNS={r['reg_diffs_fns']} ({r['reg_diff_fic']:+.2f})"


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


def analisar_log(log_path, nu_ajuste_esperado):
    info = {
        "existe": os.path.exists(log_path),
        "commit": False,
        "erros_log": [],
        "nao_calculado_ieqpr": [],
        "dizimas_membros": [],
        "nu_ajuste_log": None,
        "membros_calc_por_ciclo": {},
        "aplicacao_fns": {},
        "soma_ficticios_log": None,
        "soma_pagos_log": None,
        "vr_tmae_log": None,
        "co_termo_log": None,
    }
    if not info["existe"]:
        return info

    with open(log_path, "r", encoding="utf-8", errors="replace") as f:
        lines = f.readlines()

    re_ajuste = re.compile(r"CALCULO INDICADOR - AJUSTE:\s*(\d+)\s+EQUIPE:\s*(\d+)")
    re_dias_ciclo = re.compile(r"INDICADOR IEQPR .* CICLO:\s*(\d+)\s*\|\s*TAMANHO:.*QT\. DIAS CICLO:\s*(\d+)")
    re_membros_ef = re.compile(
        r"INDICADOR IEQPR .* CICLO:\s*(\d+)\s*\|\s*QT\. MEMBROS:\s*([\d.]+)\s*\|\s*QT\. DIAS VIG\. MEMBRO:\s*(\d+)\s*\|\s*QT\. MEMBROS EFETIVA:\s*([\d.]+)"
    )
    re_calc_ieqpr = re.compile(r"INDICADOR IEQPR .* CICLO:\s*(\d+)\s*\|\s*CALCULO:\s*[\d.]+\s*/\s*([\d.]+)\s*/")
    re_nao_calc = re.compile(r"INDICADOR IEQPR .* CICLO:\s*(\d+).*NAO CALCULADO")
    re_aplica = re.compile(
        r"APLICANDO INDICADORES - AJUSTE:\s*(\d+)\s*\|\s*EQUIPE:\s*(\d+)\s+\d+\s+\d+\s+(\d+)\s+([-\d.]+)\s+([-\d.]+)\s+([-\d.]+)"
    )
    re_soma_fic = re.compile(r"GERACAO TMAE - SOMA TERMOS FICTICIOS:\s*VR:\s*([-\d.]+)")
    re_soma_pag = re.compile(r"GERACAO TMAE - SOMA TERMOS PAGOS\s*:\s*VR:\s*([-\d.]+)")
    re_vr_tmae = re.compile(r"GERACAO TMAE - VALOR TERMO AJUSTE\s*:\s*VR:\s*([-\d.]+)")
    re_co_termo = re.compile(r"GERACAO TMAE - AJUSTE:\s*(\d+).*TERMO:\s*(\S+)\s+VR:")

    dias_por_ciclo = {}

    for idx, line in enumerate(lines, start=1):
        s = line.strip()
        if s == "COMMIT":
            info["commit"] = True
        if s.startswith("ERROR:") or s.startswith("FATAL:") or "division by zero" in s.lower():
            info["erros_log"].append(f"L{idx}: {s}")

        m = re_ajuste.search(s)
        if m:
            info["nu_ajuste_log"] = int(m.group(1))

        m = re_dias_ciclo.search(s)
        if m:
            dias_por_ciclo[int(m.group(1))] = int(m.group(2))

        m = re_membros_ef.search(s)
        if m:
            ciclo = int(m.group(1))
            qt_m = Decimal(m.group(2))
            qt_vig = int(m.group(3))
            qt_ef = Decimal(m.group(4))
            dias_ciclo = dias_por_ciclo.get(ciclo)
            if dias_ciclo is not None and qt_vig == dias_ciclo and qt_ef != qt_m:
                info["dizimas_membros"].append(
                    f"ciclo {ciclo}: qt_membros={qt_m}, vig={qt_vig}/{dias_ciclo}, efetiva={qt_ef}"
                )

        m = re_calc_ieqpr.search(s)
        if m:
            info["membros_calc_por_ciclo"][int(m.group(1))] = Decimal(m.group(2))

        m = re_nao_calc.search(s)
        if m:
            info["nao_calculado_ieqpr"].append(int(m.group(1)))

        m = re_aplica.search(s)
        if m:
            termo_id = int(m.group(3))
            info["aplicacao_fns"][termo_id] = {
                "vr_antes": Decimal(m.group(4)),
                "fns": Decimal(m.group(5)),
                "vr_depois": Decimal(m.group(6)),
            }

        m = re_soma_fic.search(s)
        if m:
            info["soma_ficticios_log"] = Decimal(m.group(1))
        m = re_soma_pag.search(s)
        if m:
            info["soma_pagos_log"] = Decimal(m.group(1))
        m = re_vr_tmae.search(s)
        if m:
            info["vr_tmae_log"] = Decimal(m.group(1))
        m = re_co_termo.search(s)
        if m:
            info["co_termo_log"] = m.group(2)

    return info


def validar_equipe(cur, co_equipe, logs_dir, justificativa):
    res = {
        "co_equipe": co_equipe,
        "nu_equipe": None,
        "co_contrato": None,
        "nu_tipo_grupo": None,
        "nu_ajuste": None,
        "ciclos_nf": 0,
        "ciclos_fc": 0,
        "ciclos_sf": 0,
        "ciclos_abertos": 0,
        "ieqpr_ok": 0,
        "ieqpr_total": 0,
        "ieqva_ok": 0,
        "ieqva_total": 0,
        "ieqnp_ok": 0,
        "ieqnp_total": 0,
        "ieqdep_ok": 0,
        "ieqdep_total": 0,
        "vw076_rows": 0,
        "tb171_rows": 0,
        "co_termo": "-",
        "vr_tmae": None,
        "nu_ajuste_ant": None,
        "reg_faturas_comuns": 0,
        "reg_faturas_novas": 0,
        "reg_diffs_fns": 0,
        "reg_diff_fic": None,
        "reg_detalhes": [],
        "pf_produzido_total": Decimal("0"),
        "pf_zerar_total": Decimal("0"),
        "tb172_detalhe": [],
        "erros": [],
        "alertas": [],
        "notas": [],
    }

    # 1. Metadados da equipe e contrato
    cur.execute(
        """
        SELECT e.nu_equipe, e.nu_contrato, c.co_contrato, c.ic_distribui_profissional,
               c.nu_faturamento, e.nu_tipo_grupo, ai.co_sitio,
               coalesce(e.dt_considerar_fns, gc.dt_considerar_fns) AS dt_considerar_fns,
               gc.ic_tipo_atendimento, gc.ic_dias_calculo_pagamento, gc.ic_calculo_pro_rata
        FROM gct.gcttb087_equipe e
        JOIN gct.gcttb010_contrato c ON c.nu_contrato = e.nu_contrato
        JOIN gct.gcttb033_grupo_contrato gc
          ON gc.nu_contrato = e.nu_contrato AND gc.nu_tipo_grupo = e.nu_tipo_grupo
        JOIN gct.gcttb001_area_interna ai ON ai.nu_area_interna = e.nu_area_interna
        WHERE e.co_equipe = %s
        """,
        (co_equipe,),
    )
    eq = cur.fetchone()
    if not eq:
        res["erros"].append(f"Equipe {co_equipe} nao encontrada em gcttb087_equipe.")
        return res

    nu_equipe = int(eq["nu_equipe"])
    nu_contrato = int(eq["nu_contrato"])
    nu_tipo_grupo = int(eq["nu_tipo_grupo"])
    dt_considerar_fns = eq["dt_considerar_fns"]
    res["nu_equipe"] = nu_equipe
    res["co_contrato"] = eq["co_contrato"]
    res["nu_tipo_grupo"] = nu_tipo_grupo

    # 2. Ultimo ajuste de teste da equipe
    cur.execute(
        """
        SELECT max(a.nu_ajuste) AS nu_ajuste
        FROM gct.gcttb184_ajuste_agil a
        JOIN gct.gcttb187_ajuste_agil_equipe ae ON ae.nu_ajuste = a.nu_ajuste
        WHERE ae.nu_equipe = %s
          AND a.de_justificativa_alteracao = %s
        """,
        (nu_equipe, justificativa),
    )
    row_aj = cur.fetchone()
    nu_ajuste = int(row_aj["nu_ajuste"]) if row_aj and row_aj["nu_ajuste"] is not None else None
    res["nu_ajuste"] = nu_ajuste

    log_path = os.path.join(logs_dir, f"{co_equipe}_teste_ajuste.log")
    log_info = analisar_log(log_path, nu_ajuste)

    if not log_info["existe"]:
        res["alertas"].append(f"Log nao encontrado: {log_path}")
    else:
        if not log_info["commit"]:
            res["erros"].append("Log nao terminou com COMMIT.")
        for err in log_info["erros_log"]:
            res["erros"].append(f"Erro no log: {err}")
        for dz in log_info["dizimas_membros"]:
            res["erros"].append(f"Dizima em vigencia integral: {dz}")
        if nu_ajuste is not None and log_info["nu_ajuste_log"] is not None and log_info["nu_ajuste_log"] != nu_ajuste:
            res["alertas"].append(
                f"nu_ajuste no log ({log_info['nu_ajuste_log']}) difere do ultimo no banco ({nu_ajuste})."
            )

    if nu_ajuste is None:
        res["erros"].append(f"Nenhum ajuste encontrado no banco com justificativa '{justificativa}'.")
        return res

    # 3. Configuracoes dos indicadores do grupo (gcttb115) e faixas FNS (gcttb057)
    cur.execute(
        """
        SELECT gi.nu_tipo_indicador, trim(ti.sg_tipo_indicador) AS sg,
               gi.vr_fator_ajuste, gi.vr_peso_tipo_indicador,
               gi.vr_limite_maximo_indicador, gi.qt_faturamento,
               gi.ic_apenas_faturamento_atual, gi.ic_aplica_indicador,
               gi.ic_avaliacao_por_nota, gi.ic_avaliacao_por_questionario
        FROM gct.gcttb115_grupo_indicador gi
        JOIN gct.gcttb112_tipo_indicador ti ON ti.nu_tipo_indicador = gi.nu_tipo_indicador
        WHERE gi.nu_contrato = %s AND gi.nu_tipo_grupo = %s
        """,
        (nu_contrato, nu_tipo_grupo),
    )
    cfg = {int(r["nu_tipo_indicador"]): r for r in cur.fetchall()}

    cur.execute(
        """
        SELECT vf.qt_inicio_faixa, vf.qt_final_faixa, vf.vr_fator_faixa
        FROM gct.gcttb131_tipo_faixa_indicador fi
        JOIN gct.gcttb057_valor_faixa vf ON vf.nu_tipo_faixa = fi.nu_tipo_faixa
        WHERE fi.nu_contrato = %s AND fi.nu_tipo_grupo = %s AND fi.nu_tipo_indicador = 21
        ORDER BY vf.qt_inicio_faixa
        """,
        (nu_contrato, nu_tipo_grupo),
    )
    faixas_ieqdep = cur.fetchall()

    def buscar_faixa_fns(valor):
        if valor is None:
            return None
        v2 = trunc_dec(valor, 2)
        for fx in faixas_ieqdep:
            if fx["qt_inicio_faixa"] <= v2 <= fx["qt_final_faixa"]:
                return fx["vr_fator_faixa"]
        return None

    faixa_fns_100_min = None
    for fx in faixas_ieqdep:
        if fx["vr_fator_faixa"] >= Decimal("1.0"):
            faixa_fns_100_min = fx["qt_inicio_faixa"]
            break
    if faixa_fns_100_min is None:
        faixa_fns_100_min = Decimal("0.80")

    # 4. Termos ficticios (faturas pagas do ajuste) e TMAE
    cur.execute(
        """
        SELECT t.nu_termo_equipe, t.nu_tipo_termo, t.co_termo, t.nu_fatura_paga,
               t.nu_situacao_termo, f.dt_inicio_fatura, f.dt_final_fatura, t.vr_financeiro_termo
        FROM gct.gcttb170_termo_equipe t
        LEFT JOIN gct.gcttb102_fatura f ON f.nu_fatura = t.nu_fatura_paga
        WHERE t.nu_ajuste = %s AND t.nu_equipe = %s
        ORDER BY t.nu_tipo_termo DESC, f.dt_final_fatura
        """,
        (nu_ajuste, nu_equipe),
    )
    termos = cur.fetchall()
    termos_fic = [t for t in termos if int(t["nu_tipo_termo"]) == 90]
    termos_tmae = [t for t in termos if int(t["nu_tipo_termo"]) == 12]
    faturas_ajuste = {
        int(t["nu_fatura_paga"]): t
        for t in termos_fic
        if t["nu_fatura_paga"] is not None and int(t["nu_situacao_termo"] or 0) == 2
    }

    if termos_tmae:
        res["co_termo"] = termos_tmae[0]["co_termo"] or "-"
        res["vr_tmae"] = termos_tmae[0]["vr_financeiro_termo"]
        if log_info["vr_tmae_log"] is not None and res["vr_tmae"] is not None:
            if abs(res["vr_tmae"] - log_info["vr_tmae_log"]) > Decimal("0.01"):
                res["erros"].append(
                    f"TMAE divergente: banco={res['vr_tmae']} vs log={log_info['vr_tmae_log']}"
                )
    else:
        res["notas"].append("Sem TMAE (tipo 12) gerado (diferenca zero ou sem faturas).")

    # 5. Ciclos da amostra (gcttb176) + avaliacoes (gcttb199) + valores (gcttb171)
    cur.execute(
        """
        SELECT
            ct.nu_ciclo_trabalho AS ciclo,
            ct.nu_situacao_ciclo_trabalho AS sit,
            trim(ct.co_falha_ciclo_trabalho) AS falha,
            ct.dt_alvo_ciclo_trabalho::date AS dt_alvo,
            f.nu_fatura,
            f.dt_final_fatura,
            ct.vr_questionario_avaliacao AS nota_176_va,
            ct.vr_nota_qualidade_produto AS nota_176_np,
            (SELECT count(*) FROM gct.gcttb177_amostra_solicitacao_equipe se
             WHERE se.nu_ajuste = %s AND se.nu_equipe = ct.nu_equipe
               AND se.nu_ciclo_trabalho = ct.nu_ciclo_trabalho) AS sol_tot,
            (SELECT count(*) FROM gct.gcttb177_amostra_solicitacao_equipe se
             WHERE se.nu_ajuste = %s AND se.nu_equipe = ct.nu_equipe
               AND se.nu_ciclo_trabalho = ct.nu_ciclo_trabalho
               AND se.ic_solicitacao_compoe_fns = 'S') AS sol_fns,
            (SELECT a.vr_avaliacao FROM gct.gcttb199_avlco_atndmnto_equipe a
             WHERE a.nu_equipe = ct.nu_equipe AND a.nu_ciclo_trabalho = ct.nu_ciclo_trabalho
               AND a.nu_tipo_indicador = 14
             ORDER BY a.dh_avaliacao_equipe DESC LIMIT 1) AS nota_199_va,
            (SELECT a.vr_avaliacao FROM gct.gcttb199_avlco_atndmnto_equipe a
             WHERE a.nu_equipe = ct.nu_equipe AND a.nu_ciclo_trabalho = ct.nu_ciclo_trabalho
               AND a.nu_tipo_indicador = 15
             ORDER BY a.dh_avaliacao_equipe DESC LIMIT 1) AS nota_199_np
        FROM gct.gcttb176_amostra_ciclo_trabalho ct
        LEFT JOIN gct.gcttb102_fatura f
          ON f.co_sitio = %s AND f.nu_faturamento = %s
         AND ct.dt_alvo_ciclo_trabalho::date BETWEEN f.dt_inicio_fatura AND f.dt_final_fatura
        WHERE ct.nu_ajuste = %s AND ct.nu_equipe = %s
        ORDER BY ct.nu_ciclo_trabalho
        """,
        (nu_ajuste, nu_ajuste, eq["co_sitio"], eq["nu_faturamento"], nu_ajuste, nu_equipe),
    )
    ciclos = cur.fetchall()

    cur.execute(
        """
        SELECT nu_ciclo_trabalho, nu_tipo_indicador, vr_calculo_indicador,
               vr_peso_tipo_indicador, dt_referencia
        FROM gct.gcttb171_valor_indicador_ciclo_trabalho
        WHERE nu_ajuste = %s AND nu_equipe = %s
        """,
        (nu_ajuste, nu_equipe),
    )
    rows_171 = cur.fetchall()
    res["tb171_rows"] = len(rows_171)
    map_171 = {}
    for r in rows_171:
        k = (int(r["nu_ciclo_trabalho"]), int(r["nu_tipo_indicador"]))
        if k in map_171:
            res["erros"].append(f"Duplicidade em gcttb171 para ciclo={k[0]}, tipo={k[1]}.")
        map_171[k] = r

    # Checa contagem de gctvw076 (deteccao de produto cartesiano)
    cur.execute(
        """
        SELECT count(*) AS cnt
        FROM gct.gctvw076_valor_indicador_ciclo_trabalho_ajuste
        WHERE nu_ajuste = %s AND nu_equipe = %s
        """,
        (nu_ajuste, nu_equipe),
    )
    res["vw076_rows"] = int(cur.fetchone()["cnt"])
    if res["vw076_rows"] != res["tb171_rows"]:
        res["erros"].append(
            f"gctvw076 divergente de gcttb171: vw076={res['vw076_rows']} vs tb171={res['tb171_rows']} (possivel produto cartesiano)."
        )

    vr_fat_va = cfg[14]["vr_fator_ajuste"] if 14 in cfg else None
    vr_fat_np = cfg[15]["vr_fator_ajuste"] if 15 in cfg else None
    vr_max_pr = cfg[16]["vr_limite_maximo_indicador"] if 16 in cfg else None
    ieqnp_ativo = (15 in cfg) and (
        cfg[15]["ic_avaliacao_por_nota"] == "S"
        or cfg[15]["ic_avaliacao_por_questionario"] == "S"
    )

    for c in ciclos:
        cid = int(c["ciclo"])
        sit = int(c["sit"])
        falha = c["falha"]
        nf = int(c["nu_fatura"]) if c["nu_fatura"] is not None else None
        dtf = c["dt_final_fatura"]
        sol_tot = int(c["sol_tot"])
        sol_fns = int(c["sol_fns"])

        if sit != 2:
            res["ciclos_abertos"] += 1
            continue

        if falha == "NF":
            res["ciclos_nf"] += 1
        elif falha == "FC":
            res["ciclos_fc"] += 1
        elif falha == "SF":
            res["ciclos_sf"] += 1

        # Verifica se cai em fatura paga do ajuste e habilitada para FNS
        fatura_no_ajuste = (nf in faturas_ajuste) and (dtf is not None) and (dtf >= dt_considerar_fns)
        if not fatura_no_ajuste:
            continue

        # FC nunca deve ter indicador gravado no ajuste
        if falha == "FC":
            for ind in (14, 15, 16):
                if (cid, ind) in map_171:
                    res["erros"].append(f"Ciclo {cid} (FC) possui indicador {ind} gravado em gcttb171.")
            continue

        # Sprint NF com solicitacoes, mas NENHUMA compoe FNS: nao deve gravar indicadores
        if falha == "NF" and sol_tot > 0 and sol_fns == 0:
            for ind in (14, 15, 16):
                if (cid, ind) in map_171:
                    res["erros"].append(
                        f"Ciclo {cid} (NF, fat={nf}, sol_tot={sol_tot}, sol_fns=0) gravou indevidamente "
                        f"indicador {ind}={map_171[(cid, ind)]['vr_calculo_indicador']} em gcttb171."
                    )
            continue

        # --- Validacao IEQPR (16) ---
        elegivel_pr = (falha == "NF" and (sol_fns > 0 or sol_tot == 0)) or (falha == "SF")
        if 16 in cfg and elegivel_pr:
            res["ieqpr_total"] += 1
            r16 = map_171.get((cid, 16))
            if r16 is None or r16["vr_calculo_indicador"] is None:
                res["erros"].append(
                    f"IEQPR ausente/NULL em gcttb171 no ciclo {cid} (falha={falha}, fat={nf}, sol_fns={sol_fns})."
                )
            else:
                v16 = r16["vr_calculo_indicador"]
                if vr_max_pr is not None and v16 > vr_max_pr + Decimal("0.00001"):
                    res["erros"].append(f"IEQPR ciclo {cid} ({v16}) excede limite maximo contratual ({vr_max_pr}).")

                if falha != "SF":
                    cur.execute(
                        "SELECT gct.gctfn415_calcl_quantidade_membros_sprint_ajuste(%s, %s, %s, %s) AS qt",
                        (nu_equipe, cid, nf, nu_ajuste),
                    )
                    qt_fn415 = cur.fetchone()["qt"]
                    if qt_fn415 is None or qt_fn415 <= 0:
                        res["erros"].append(f"gctfn415 retornou {qt_fn415} membros para ciclo {cid} (fat={nf}).")
                    elif cid in log_info["membros_calc_por_ciclo"]:
                        qt_log = log_info["membros_calc_por_ciclo"][cid]
                        if abs(qt_fn415 - qt_log) > Decimal("0.0001"):
                            res["erros"].append(
                                f"Divergencia membros ciclo {cid}: gctfn340(log)={qt_log} vs gctfn415={qt_fn415}."
                            )
                res["ieqpr_ok"] += 1

        # --- Validacao IEQVA (14) ---
        elegivel_va = (falha == "NF" and sol_fns > 0) or (falha == "SF")
        if 14 in cfg and elegivel_va:
            res["ieqva_total"] += 1
            r14 = map_171.get((cid, 14))
            nota_199 = c["nota_199_va"]
            nota_176 = c["nota_176_va"]
            if nota_176 != nota_199:
                res["erros"].append(f"IEQVA ciclo {cid} ({falha}): gcttb176={nota_176} difere de gcttb199={nota_199}.")
            if nota_199 is None:
                res["alertas"].append(f"IEQVA ciclo {cid} ({falha}, fat={nf}): sem avaliacao em gcttb199 (NULL).")
            elif r14 is None or r14["vr_calculo_indicador"] is None:
                res["erros"].append(
                    f"IEQVA ausente/NULL em gcttb171 no ciclo {cid} (falha={falha}, fat={nf}, nota_199={nota_199})."
                )
            else:
                esp14 = nota_199 * vr_fat_va
                if abs(r14["vr_calculo_indicador"] - esp14) > Decimal("0.0001"):
                    res["erros"].append(
                        f"IEQVA ciclo {cid} ({falha}): gravado={r14['vr_calculo_indicador']} vs esperado={esp14}."
                    )
                else:
                    res["ieqva_ok"] += 1

        # --- Validacao IEQNP (15) ---
        if 15 in cfg and falha == "NF" and sol_fns > 0:
            nota_199_np = c["nota_199_np"]
            nota_176_np = c["nota_176_np"]
            r15 = map_171.get((cid, 15))
            if ieqnp_ativo or nota_199_np is not None:
                res["ieqnp_total"] += 1
                if nota_176_np != nota_199_np:
                    res["erros"].append(
                        f"IEQNP ciclo {cid} ({falha}): gcttb176={nota_176_np} difere de gcttb199={nota_199_np}."
                    )
                if nota_199_np is None:
                    res["alertas"].append(
                        f"IEQNP ciclo {cid} ({falha}, fat={nf}): sem avaliacao em gcttb199 (NULL)."
                    )
                elif r15 is None or r15["vr_calculo_indicador"] is None:
                    res["erros"].append(
                        f"IEQNP ausente/NULL em gcttb171 no ciclo {cid} (falha={falha}, fat={nf}, nota_199={nota_199_np})."
                    )
                else:
                    esp15 = nota_199_np * vr_fat_np
                    if abs(r15["vr_calculo_indicador"] - esp15) > Decimal("0.0001"):
                        res["erros"].append(
                            f"IEQNP ciclo {cid}: gravado={r15['vr_calculo_indicador']} vs esperado={esp15}."
                        )
                    else:
                        res["ieqnp_ok"] += 1

    if log_info["nao_calculado_ieqpr"]:
        res["alertas"].append(f"Log reportou IEQPR NAO CALCULADO nos ciclos: {sorted(set(log_info['nao_calculado_ieqpr']))}")

    # 6. Validacao IEQDEP (21), Faixas FNS e Aplicacao Financeira fatura a fatura (gcttb172)
    cur.execute(
        """
        SELECT nu_fatura_ajuste, dt_referencia, nu_tipo_indicador,
               vr_calculo_indicador, vr_faixa_fns
        FROM gct.gcttb172_valor_indicador_equipe
        WHERE nu_ajuste = %s AND nu_equipe = %s
        ORDER BY dt_referencia, nu_fatura_ajuste, nu_tipo_indicador
        """,
        (nu_ajuste, nu_equipe),
    )
    rows_172 = cur.fetchall()
    map_172 = {}
    for r in rows_172:
        if r["nu_fatura_ajuste"] is not None:
            map_172[(int(r["nu_fatura_ajuste"]), int(r["nu_tipo_indicador"]))] = r

    qt_fat_janela = int(cfg[21]["qt_faturamento"]) if (21 in cfg and cfg[21]["qt_faturamento"] is not None) else 3
    prod_esperada = cfg[16]["vr_fator_ajuste"] if (16 in cfg and cfg[16]["vr_fator_ajuste"] is not None) else Decimal("0.53333")
    peso_pr = cfg[16]["vr_peso_tipo_indicador"] if (16 in cfg and cfg[16]["vr_peso_tipo_indicador"] is not None) else Decimal("4")
    peso_va = cfg[14]["vr_peso_tipo_indicador"] if (14 in cfg and cfg[14]["vr_peso_tipo_indicador"] is not None) else Decimal("3")
    peso_np = cfg[15]["vr_peso_tipo_indicador"] if (15 in cfg and cfg[15]["vr_peso_tipo_indicador"] is not None) else Decimal("3")
    soma_fic_calc = Decimal("0")

    def prof_ativos_fatura(dt_ini, dt_fim):
        tbl = "gct.gcttb525_amostra_qntde_membros_perfil" if eq["ic_distribui_profissional"] == "D" else "gct.gcttb183_amostra_qntde_membros_equipe"
        cur.execute(
            f"""
            SELECT dt_inicio_vigencia_membros, coalesce(dt_final_vigencia_membros, %s) AS dt_fim, qt_membros_equipe
            FROM {tbl}
            WHERE nu_equipe = %s AND nu_ajuste = %s
              AND dt_inicio_vigencia_membros <= %s
              AND (dt_final_vigencia_membros IS NULL OR dt_final_vigencia_membros >= %s)
            """,
            (dt_fim, nu_equipe, nu_ajuste, dt_fim, dt_ini),
        )
        mrows = cur.fetchall()
        if not mrows:
            return None
        cur.execute(
            "SELECT gct.gctfn305_dias_entre_data(%s, %s, %s, %s) AS d",
            (dt_ini, dt_fim, eq["co_sitio"], eq["ic_dias_calculo_pagamento"]),
        )
        dias_fat = cur.fetchone()["d"]
        if not dias_fat or dias_fat <= 0:
            return None
        tot_m = Decimal("0")
        for mr in mrows:
            di = max(mr["dt_inicio_vigencia_membros"], dt_ini)
            df = min(mr["dt_fim"], dt_fim)
            if eq["ic_calculo_pro_rata"] == "S":
                cur.execute(
                    "SELECT gct.gctfn305_dias_entre_data(%s, %s, %s, %s) AS d",
                    (di, df, eq["co_sitio"], eq["ic_dias_calculo_pagamento"]),
                )
                dv = cur.fetchone()["d"] or Decimal("0")
                tot_m += (mr["qt_membros_equipe"] * dv) / dias_fat
            else:
                tot_m += mr["qt_membros_equipe"]
        return tot_m

    for t in termos_fic:
        nf = int(t["nu_fatura_paga"])
        dti = t["dt_inicio_fatura"]
        dtf = t["dt_final_fatura"]
        termo_id = int(t["nu_termo_equipe"])
        vr_termo_db = t["vr_financeiro_termo"] or Decimal("0")
        soma_fic_calc += vr_termo_db

        r14_172 = map_172.get((nf, 14))
        r15_172 = map_172.get((nf, 15))
        r16_172 = map_172.get((nf, 16))
        r21 = map_172.get((nf, 21))

        # PF produzidos, profissionais e capacidade de PF na fatura (ciclos elegiveis de IEQPR)
        cur.execute(
            """
            SELECT
                count(*) AS qtd_ciclos,
                coalesce(sum(c_pr.pf_fns), 0) AS pf_mes,
                avg(c_pr.qt_membros) AS prof_mes,
                coalesce(sum((c_pr.qt_membros * c_pr.dias_sprint + c_pr.qt_extra) * %s), 0) AS pf_meta_100
            FROM (
                SELECT
                    v.nu_ciclo_trabalho,
                    gct.gctfn415_calcl_quantidade_membros_sprint_ajuste(v.nu_equipe::integer, v.nu_ciclo_trabalho::integer, %s, v.nu_ajuste::integer) AS qt_membros,
                    gct.gctfn305_dias_entre_data(ct.dt_inicio_ciclo_trabalho::date, ct.dt_alvo_ciclo_trabalho::date, %s, %s) AS dias_sprint,
                    coalesce((
                        SELECT sum(coalesce(a.qt_dia_servico_extra, 0))
                        FROM gct.gcttb180_amostra_ausencia_servico_extra a
                        JOIN gct.gcttb102_fatura f180 ON f180.nu_fatura = a.nu_fatura
                        WHERE a.nu_ajuste = v.nu_ajuste AND a.nu_equipe = v.nu_equipe
                          AND a.nu_ciclo_trabalho = v.nu_ciclo_trabalho
                    ), 0) AS qt_extra,
                    coalesce((
                        SELECT sum(coalesce(se.nu_tamanho_servico, 0))
                        FROM gct.gcttb177_amostra_solicitacao_equipe se
                        WHERE se.nu_ajuste = v.nu_ajuste AND se.nu_equipe = v.nu_equipe
                          AND se.nu_ciclo_trabalho = v.nu_ciclo_trabalho
                          AND se.ic_solicitacao_compoe_fns = 'S'
                    ), 0) AS pf_fns
                FROM gct.gcttb171_valor_indicador_ciclo_trabalho v
                JOIN gct.gcttb176_amostra_ciclo_trabalho ct
                  ON ct.nu_ajuste = v.nu_ajuste AND ct.nu_equipe = v.nu_equipe AND ct.nu_ciclo_trabalho = v.nu_ciclo_trabalho
                WHERE v.nu_ajuste = %s AND v.nu_equipe = %s AND v.nu_tipo_indicador = 16
                  AND v.dt_referencia = %s
            ) c_pr
            """,
            (prod_esperada, nf, eq["co_sitio"], eq["ic_dias_calculo_pagamento"], nu_ajuste, nu_equipe, dtf),
        )
        pf_row = cur.fetchone()
        qtd_cic_pr = int(pf_row["qtd_ciclos"])
        pf_mes = pf_row["pf_mes"] if qtd_cic_pr > 0 else None
        prof_mes = pf_row["prof_mes"] if qtd_cic_pr > 0 else prof_ativos_fatura(dti, dtf)
        pf_meta_100 = pf_row["pf_meta_100"] if qtd_cic_pr > 0 else None

        if int(t["nu_situacao_termo"] or 0) != 2:
            if r21 is not None and r21["vr_calculo_indicador"] is not None:
                res["erros"].append(
                    f"Fatura {nf} (termo ficticio situacao={t['nu_situacao_termo']}) possui IEQDEP gravado."
                )
            continue

        if dtf < dt_considerar_fns:
            if r21 is not None:
                res["erros"].append(f"Fatura {nf} ({dtf} < dt_considerar_fns {dt_considerar_fns}) possui IEQDEP gravado.")
            continue

        # Recalculo independente do IEQDEP (janela movel via gctvw076)
        cur.execute(
            """
            SELECT vict.nu_tipo_indicador, vict.vr_peso_tipo_indicador,
                   avg(vict.vr_calculo_indicador) AS media
            FROM gct.gctvw076_valor_indicador_ciclo_trabalho_ajuste vict
            WHERE vict.nu_ajuste = %s
              AND vict.nu_equipe = %s
              AND vict.nu_tipo_grupo = %s
              AND vict.vr_calculo_indicador IS NOT NULL
              AND vict.co_falha_ciclo_trabalho IN ('NF', 'SF')
              AND vict.nu_tipo_indicador IN (
                  SELECT DISTINCT ti.nu_tipo_indicador
                  FROM gct.gcttb112_tipo_indicador ti
                  JOIN gct.gcttb115_grupo_indicador gi ON gi.nu_tipo_indicador = ti.nu_tipo_indicador
                  WHERE gi.nu_contrato = vict.nu_contrato
                    AND gi.nu_tipo_grupo = vict.nu_tipo_grupo
                    AND trim(ti.sg_tipo_indicador) <> 'IEQDEP'
                    AND coalesce(gi.ic_apenas_faturamento_atual, 'N') <> 'S'
              )
              AND vict.dt_referencia::date <= %s
              AND vict.dt_referencia::date >= (%s - ((%s - 1) * interval '1 month'))::date
            GROUP BY vict.nu_tipo_indicador, vict.vr_peso_tipo_indicador
            """,
            (nu_ajuste, nu_equipe, nu_tipo_grupo, dtf, dtf, qt_fat_janela),
        )
        comps = cur.fetchall()
        comps_map = {int(cp["nu_tipo_indicador"]): cp for cp in comps}

        # Calcula PF minimo para "zerar" (atingir FNS=1,00 => IEQDEP >= faixa_fns_100_min)
        pf_zerar = None
        if pf_meta_100 is not None and pf_meta_100 > 0:
            val_va = r14_172["vr_calculo_indicador"] if (r14_172 and r14_172["vr_calculo_indicador"] is not None) else (
                comps_map[14]["media"] if 14 in comps_map else None
            )
            val_np = r15_172["vr_calculo_indicador"] if (r15_172 and r15_172["vr_calculo_indicador"] is not None) else (
                comps_map[15]["media"] if 15 in comps_map else None
            )
            outros_soma = Decimal("0")
            outros_peso = Decimal("0")
            if val_va is not None:
                outros_soma += val_va * peso_va
                outros_peso += peso_va
            if val_np is not None:
                outros_soma += val_np * peso_np
                outros_peso += peso_np
            peso_eff = peso_pr + outros_peso
            ieqpr_min = (peso_eff * faixa_fns_100_min - outros_soma) / peso_pr
            if ieqpr_min < 0:
                ieqpr_min = Decimal("0")
            pf_zerar = ieqpr_min * pf_meta_100

        if pf_mes is not None:
            res["pf_produzido_total"] += pf_mes
        if pf_zerar is not None:
            res["pf_zerar_total"] += pf_zerar

        if any(x is not None for x in (r14_172, r15_172, r16_172, r21)):
            res["tb172_detalhe"].append(
                {
                    "nu_fatura": nf,
                    "dt_referencia": dtf,
                    "prof": prof_mes,
                    "pf_prod": pf_mes,
                    "pf_zerar": pf_zerar,
                    "ieqva": r14_172["vr_calculo_indicador"] if r14_172 else None,
                    "ieqnp": r15_172["vr_calculo_indicador"] if r15_172 else None,
                    "ieqpr": r16_172["vr_calculo_indicador"] if r16_172 else None,
                    "ieqdep": r21["vr_calculo_indicador"] if r21 else None,
                    "vr_faixa_fns": r21["vr_faixa_fns"] if r21 else None,
                    "vr_termo": vr_termo_db,
                }
            )

        if not comps:
            if r21 is not None and r21["vr_calculo_indicador"] is not None:
                res["erros"].append(f"Fatura {nf} sem componentes na janela mas com IEQDEP gravado ({r21['vr_calculo_indicador']}).")
            continue

        res["ieqdep_total"] += 1
        soma_5d = Decimal("0")
        peso_tot = Decimal("0")
        for cp in comps:
            w = cp["vr_peso_tipo_indicador"]
            soma_5d = (soma_5d + (cp["media"] * w)).quantize(Decimal("0.00001"), rounding=ROUND_HALF_UP)
            peso_tot += w
        esp_ieqdep = soma_5d / peso_tot
        esp_fns = buscar_faixa_fns(esp_ieqdep)

        if r21 is None or r21["vr_calculo_indicador"] is None:
            res["erros"].append(f"IEQDEP ausente/NULL em gcttb172 na fatura {nf} (esperado={esp_ieqdep:.5f}).")
            continue

        v21 = r21["vr_calculo_indicador"]
        fns21 = r21["vr_faixa_fns"]
        ok_fat = True
        if abs(v21 - esp_ieqdep) > Decimal("0.00005"):
            res["erros"].append(f"IEQDEP fatura {nf}: banco={v21:.6f} vs recalculado={esp_ieqdep:.6f}.")
            ok_fat = False
        if fns21 != esp_fns:
            res["erros"].append(f"FNS fatura {nf}: banco={fns21} vs faixa esperada={esp_fns} (IEQDEP={v21:.5f}).")
            ok_fat = False

        # Confere aplicacao do FNS no termo ficticio (via log)
        if termo_id in log_info["aplicacao_fns"]:
            ap = log_info["aplicacao_fns"][termo_id]
            esp_termo = ap["vr_antes"] * (fns21 or Decimal("0"))
            if abs(vr_termo_db - esp_termo) > Decimal("0.01"):
                res["erros"].append(
                    f"Termo ficticio {termo_id} (fat={nf}): banco={vr_termo_db:.2f} vs antes({ap['vr_antes']:.2f})*FNS({fns21})={esp_termo:.2f}."
                )
                ok_fat = False

        if ok_fat:
            res["ieqdep_ok"] += 1

    if log_info["soma_ficticios_log"] is not None:
        if abs(soma_fic_calc - log_info["soma_ficticios_log"]) > Decimal("0.01"):
            res["erros"].append(
                f"Soma termos ficticios banco ({soma_fic_calc:.2f}) difere do log ({log_info['soma_ficticios_log']:.2f})."
            )

    # 7. Comparativo de regressao contra ultimo ajuste anterior com termos ficticios
    cur.execute(
        """
        SELECT max(t.nu_ajuste) AS nu_ajuste_ant
        FROM gct.gcttb170_termo_equipe t
        JOIN gct.gcttb184_ajuste_agil a ON a.nu_ajuste = t.nu_ajuste
        WHERE t.nu_equipe = %s
          AND t.nu_tipo_termo = 90
          AND t.nu_ajuste < %s
          AND coalesce(a.de_justificativa_alteracao, '') <> %s
        """,
        (nu_equipe, nu_ajuste, justificativa),
    )
    row_ant = cur.fetchone()
    nu_ajuste_ant = int(row_ant["nu_ajuste_ant"]) if row_ant and row_ant["nu_ajuste_ant"] is not None else None
    res["nu_ajuste_ant"] = nu_ajuste_ant

    if nu_ajuste_ant is not None:
        cur.execute(
            """
            SELECT t.nu_fatura_paga, t.vr_financeiro_termo
            FROM gct.gcttb170_termo_equipe t
            WHERE t.nu_ajuste = %s AND t.nu_equipe = %s AND t.nu_tipo_termo = 90
              AND t.nu_fatura_paga IS NOT NULL
            """,
            (nu_ajuste_ant, nu_equipe),
        )
        fic_ant = {int(r["nu_fatura_paga"]): (r["vr_financeiro_termo"] or Decimal("0")) for r in cur.fetchall()}

        cur.execute(
            """
            SELECT nu_fatura_ajuste, vr_calculo_indicador, vr_faixa_fns
            FROM gct.gcttb172_valor_indicador_equipe
            WHERE nu_ajuste = %s AND nu_equipe = %s AND nu_tipo_indicador = 21
              AND nu_fatura_ajuste IS NOT NULL
            """,
            (nu_ajuste_ant, nu_equipe),
        )
        r21_ant_map = {int(r["nu_fatura_ajuste"]): r for r in cur.fetchall()}

        diff_fic_comuns = Decimal("0")
        for t in termos_fic:
            nf = int(t["nu_fatura_paga"])
            if nf not in fic_ant:
                res["reg_faturas_novas"] += 1
                continue
            res["reg_faturas_comuns"] += 1
            vr_novo = t["vr_financeiro_termo"] or Decimal("0")
            vr_ant = fic_ant[nf]
            delta_vr = vr_novo - vr_ant
            diff_fic_comuns += delta_vr

            r21_n = map_172.get((nf, 21))
            r21_a = r21_ant_map.get(nf)
            fns_n = r21_n["vr_faixa_fns"] if r21_n else None
            fns_a = r21_a["vr_faixa_fns"] if r21_a else None
            ieq_n = r21_n["vr_calculo_indicador"] if r21_n else None
            ieq_a = r21_a["vr_calculo_indicador"] if r21_a else None

            fns_mudou = fns_n != fns_a
            ieq_mudou = (ieq_n is None) != (ieq_a is None) or (
                ieq_n is not None and ieq_a is not None and abs(ieq_n - ieq_a) > Decimal("0.0001")
            )
            vr_mudou = abs(delta_vr) > Decimal("0.01")

            if fns_mudou:
                res["reg_diffs_fns"] += 1
            if fns_mudou or ieq_mudou or vr_mudou:
                res["reg_detalhes"].append(
                    f"fat {nf} ({t['dt_final_fatura']}): IEQDEP {fmt_num(ieq_a)}->{fmt_num(ieq_n)}, "
                    f"FNS {fmt_fns(fns_a)}->{fmt_fns(fns_n)}, termo {fmt_brl(vr_ant)}->{fmt_brl(vr_novo)} ({delta_vr:+.2f})"
                )

        res["reg_diff_fic"] = diff_fic_comuns
        if res["reg_detalhes"]:
            res["notas"].append(
                f"Regressao vs ajuste anterior {nu_ajuste_ant} ({res['reg_faturas_comuns']} faturas comuns, "
                f"{res['reg_faturas_novas']} novas): {res['reg_diffs_fns']} fatura(s) com FNS alterado, "
                f"delta termos comuns = {fmt_brl(diff_fic_comuns)}."
            )
        else:
            extra_novas = f", {res['reg_faturas_novas']} fatura(s) nova(s)" if res["reg_faturas_novas"] else ""
            res["notas"].append(
                f"Regressao vs ajuste anterior {nu_ajuste_ant}: identico nas {res['reg_faturas_comuns']} faturas comuns{extra_novas}."
            )

    return res


def calcular_totais(resultados):
    tot = {
        "equipes": len(resultados),
        "ok": 0,
        "alerta": 0,
        "erro": 0,
        "nf": 0,
        "fc": 0,
        "sf": 0,
        "ab": 0,
        "ieqpr_ok": 0,
        "ieqpr_total": 0,
        "ieqva_ok": 0,
        "ieqva_total": 0,
        "ieqnp_ok": 0,
        "ieqnp_total": 0,
        "ieqdep_ok": 0,
        "ieqdep_total": 0,
        "vw076": 0,
        "tb171": 0,
        "pf_prod": Decimal("0"),
        "pf_zerar": Decimal("0"),
        "soma_tmae": Decimal("0"),
        "reg_com_ant": 0,
        "reg_com_diff": 0,
        "reg_diffs_fns": 0,
        "reg_diff_fic": Decimal("0"),
    }
    for r in resultados:
        if r["erros"]:
            tot["erro"] += 1
        elif r["alertas"]:
            tot["alerta"] += 1
        else:
            tot["ok"] += 1
        tot["nf"] += r["ciclos_nf"]
        tot["fc"] += r["ciclos_fc"]
        tot["sf"] += r["ciclos_sf"]
        tot["ab"] += r["ciclos_abertos"]
        tot["ieqpr_ok"] += r["ieqpr_ok"]
        tot["ieqpr_total"] += r["ieqpr_total"]
        tot["ieqva_ok"] += r["ieqva_ok"]
        tot["ieqva_total"] += r["ieqva_total"]
        tot["ieqnp_ok"] += r["ieqnp_ok"]
        tot["ieqnp_total"] += r["ieqnp_total"]
        tot["ieqdep_ok"] += r["ieqdep_ok"]
        tot["ieqdep_total"] += r["ieqdep_total"]
        tot["vw076"] += r["vw076_rows"]
        tot["tb171"] += r["tb171_rows"]
        tot["pf_prod"] += r["pf_produzido_total"]
        tot["pf_zerar"] += r["pf_zerar_total"]
        if r["vr_tmae"] is not None:
            tot["soma_tmae"] += r["vr_tmae"]
        if r["nu_ajuste_ant"] is not None:
            tot["reg_com_ant"] += 1
            if r["reg_detalhes"]:
                tot["reg_com_diff"] += 1
            tot["reg_diffs_fns"] += r["reg_diffs_fns"]
            if r["reg_diff_fic"] is not None:
                tot["reg_diff_fic"] += r["reg_diff_fic"]
    return tot


def formatar_markdown(resultados):
    tot = calcular_totais(resultados)
    linhas = [
        "# Relatório de Validação — Ajustes Equipes G1",
        "",
        "| Equipe | Contrato | Ajuste | Ciclos (NF/FC/SF/Ab) | IEQPR | IEQVA | IEQNP | IEQDEP | vw076/171 | PF Prod. | PF Mín. Zerar | Termo | TMAE | Regressão | Status |",
        "|---|---:|---:|:---:|:---:|:---:|:---:|:---:|:---:|---:|---:|---|---:|:---:|:---:|",
    ]
    for r in resultados:
        status = "ERRO" if r["erros"] else ("ALERTA" if r["alertas"] else "OK")
        ciclos_str = f"{r['ciclos_nf']}/{r['ciclos_fc']}/{r['ciclos_sf']}/{r['ciclos_abertos']}"
        linhas.append(
            f"| {r['co_equipe']} | {r['co_contrato'] or '-'} | {r['nu_ajuste'] or '-'} | {ciclos_str} "
            f"| {r['ieqpr_ok']}/{r['ieqpr_total']} | {r['ieqva_ok']}/{r['ieqva_total']} "
            f"| {r['ieqnp_ok']}/{r['ieqnp_total']} | {r['ieqdep_ok']}/{r['ieqdep_total']} "
            f"| {r['vw076_rows']}/{r['tb171_rows']} "
            f"| {fmt_num(r['pf_produzido_total'], 2)} | {fmt_num(r['pf_zerar_total'], 2)} "
            f"| {r['co_termo']} | {fmt_brl(r['vr_tmae'])} | {fmt_reg_resumo(r)} | **{status}** |"
        )

    tot_ciclos = f"{tot['nf']}/{tot['fc']}/{tot['sf']}/{tot['ab']}"
    tot_reg = (
        f"{tot['reg_com_diff']}/{tot['reg_com_ant']} ({fmt_brl(tot['reg_diff_fic'])})"
        if tot["reg_com_ant"] > 0
        else "-"
    )
    linhas.append(
        f"| **TOTAL ({tot['equipes']})** | — | — | **{tot_ciclos}** "
        f"| **{tot['ieqpr_ok']}/{tot['ieqpr_total']}** | **{tot['ieqva_ok']}/{tot['ieqva_total']}** "
        f"| **{tot['ieqnp_ok']}/{tot['ieqnp_total']}** | **{tot['ieqdep_ok']}/{tot['ieqdep_total']}** "
        f"| **{tot['vw076']}/{tot['tb171']}** "
        f"| **{fmt_num(tot['pf_prod'], 2)}** | **{fmt_num(tot['pf_zerar'], 2)}** "
        f"| — | **{fmt_brl(tot['soma_tmae'])}** | **{tot_reg}** | **OK={tot['ok']} / AL={tot['alerta']} / ER={tot['erro']}** |"
    )

    linhas.append("")
    linhas.append(
        "> *Nota sobre `PF Mín. Zerar`: quantidade mínima de PF no mês necessária para atingir `FNS = 1,00` (`IEQDEP >= 0,80`), "
        "considerando o `IEQVA` e o `IEQNP` (quando aplicável) do mês/janela e a capacidade efetiva (`profissionais × dias trabalhados × fator contratual de produtividade`).*"
    )
    linhas.append("")
    for r in resultados:
        status = "ERRO" if r["erros"] else ("ALERTA" if r["alertas"] else "OK")
        linhas.append(f"## {r['co_equipe']} (ajuste {r['nu_ajuste']} — {status})")
        for e in r["erros"]:
            linhas.append(f"- **ERRO**: {e}")
        for a in r["alertas"]:
            linhas.append(f"- **ALERTA**: {a}")
        for n in r["notas"]:
            linhas.append(f"- Nota: {n}")
        for rd in r["reg_detalhes"]:
            linhas.append(f"  - Regressão: `{rd}`")

        if r["tb172_detalhe"]:
            linhas.append("")
            linhas.append("### `gcttb172_valor_indicador_equipe` (`vr_calculo_indicador`, `vr_faixa_fns` e PF mês a mês)")
            linhas.append("")
            linhas.append("| Fatura | Dt. Referência | Prof. | PF Prod. | PF Mín. Zerar | IEQVA (14) | IEQNP (15) | IEQPR (16) | IEQDEP (21) | `vr_faixa_fns` | Termo Fictício |")
            linhas.append("|---:|:---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|")
            profs_validos = [d["prof"] for d in r["tb172_detalhe"] if d["prof"] is not None]
            prof_med = (sum(profs_validos) / len(profs_validos)) if profs_validos else None
            soma_termos_eq = sum((d["vr_termo"] or Decimal("0")) for d in r["tb172_detalhe"])
            for d in r["tb172_detalhe"]:
                linhas.append(
                    f"| {d['nu_fatura']} | {d['dt_referencia']} "
                    f"| {fmt_num(d['prof'], 2)} | {fmt_num(d['pf_prod'], 2)} | {fmt_num(d['pf_zerar'], 2)} "
                    f"| {fmt_num(d['ieqva'])} | {fmt_num(d['ieqnp'])} "
                    f"| {fmt_num(d['ieqpr'])} | {fmt_num(d['ieqdep'])} "
                    f"| {fmt_fns(d['vr_faixa_fns'])} | {fmt_brl(d['vr_termo'])} |"
                )
            saldo_pf = r["pf_produzido_total"] - r["pf_zerar_total"]
            linhas.append(
                f"| **TOTAL** | — | **{fmt_num(prof_med, 2)}** | **{fmt_num(r['pf_produzido_total'], 2)}** "
                f"| **{fmt_num(r['pf_zerar_total'], 2)}** | — | — | — | — | — | **{fmt_brl(soma_termos_eq)}** |"
            )
            linhas.append("")
            linhas.append(
                f"- **Saldo de PF para zerar (`PF Prod. - PF Mín. Zerar`)**: `{saldo_pf:+.2f} PF`"
            )
        linhas.append("")

    linhas.extend(
        [
            "---",
            "",
            "## Totalizador Final",
            "",
            f"- **Equipes validadas**: {tot['equipes']} (`OK={tot['ok']}`, `ALERTA={tot['alerta']}`, `ERRO={tot['erro']}`)",
            f"- **Ciclos (NF/FC/SF/Ab)**: `{tot_ciclos}`",
            f"- **Indicadores**: `IEQPR={tot['ieqpr_ok']}/{tot['ieqpr_total']}` | `IEQVA={tot['ieqva_ok']}/{tot['ieqva_total']}` | `IEQNP={tot['ieqnp_ok']}/{tot['ieqnp_total']}` | `IEQDEP={tot['ieqdep_ok']}/{tot['ieqdep_total']}` | `vw076/tb171={tot['vw076']}/{tot['tb171']}`",
            f"- **PF Produzidos vs PF Mínimo para Zerar**: `{fmt_num(tot['pf_prod'], 2)} PF` vs `{fmt_num(tot['pf_zerar'], 2)} PF` (saldo: `{(tot['pf_prod'] - tot['pf_zerar']):+.2f} PF`)",
            f"- **Regressão vs ajuste anterior**: `{tot['reg_com_diff']}/{tot['reg_com_ant']}` equipe(s) com divergência (`{tot['reg_diffs_fns']}` fatura(s) com FNS alterado; delta termos comuns: `{fmt_brl(tot['reg_diff_fic'])}`)",
            f"- **Soma TMAE**: **{fmt_brl(tot['soma_tmae'])}**",
            "",
        ]
    )
    return "\n".join(linhas)


def main():
    parser = argparse.ArgumentParser(description="Valida ajustes das equipes G1 (banco + logs).")
    parser.add_argument("equipes", nargs="*", help="Codigos de equipes especificas (padrao: equipes.txt).")
    parser.add_argument("--equipes-file", default="equipes.txt", help="Arquivo com lista de equipes.")
    parser.add_argument("--logs-dir", default="tests/logs", help="Diretorio dos logs de teste.")
    parser.add_argument("--justificativa", default="TESTE AJUSTE", help="Justificativa do ajuste de teste.")
    parser.add_argument("--relatorio", help="Caminho opcional para salvar relatorio Markdown.")
    parser.add_argument("--resumo", action="store_true", help="Oculta a tabela detalhada de gcttb172 no terminal.")
    parser.add_argument("--detalhe", action="store_true", help="Exibe tambem notas para equipes OK.")
    args = parser.parse_args()

    equipes = carregar_equipes(args)
    resultados = []

    with db.readonly_cursor() as cur:
        for co_equipe in equipes:
            resultados.append(validar_equipe(cur, co_equipe, args.logs_dir, args.justificativa))

    tot = calcular_totais(resultados)
    tot_ok, tot_alerta, tot_erro, soma_tmae = tot["ok"], tot["alerta"], tot["erro"], tot["soma_tmae"]

    # Impressao tabular no terminal
    hdr = (
        f"{'EQUIPE':<13} {'AJUSTE':>8} {'NF/FC/SF/AB':>11} {'IEQPR':>7} {'IEQVA':>7} {'IEQNP':>7} "
        f"{'IEQDEP':>7} {'VW76/171':>9} {'PF_PROD':>9} {'PF_ZERAR':>9} {'TERMO':<11} {'TMAE':>15} {'REGRESSAO':>16}  STATUS"
    )
    print(hdr)
    print("-" * len(hdr))
    for r in resultados:
        status = "ERRO" if r["erros"] else ("ALERTA" if r["alertas"] else "OK")
        ciclos_str = f"{r['ciclos_nf']}/{r['ciclos_fc']}/{r['ciclos_sf']}/{r['ciclos_abertos']}"
        print(
            f"{r['co_equipe']:<13} {str(r['nu_ajuste'] or '-'):>8} {ciclos_str:>11} "
            f"{str(r['ieqpr_ok'])+'/'+str(r['ieqpr_total']):>7} "
            f"{str(r['ieqva_ok'])+'/'+str(r['ieqva_total']):>7} "
            f"{str(r['ieqnp_ok'])+'/'+str(r['ieqnp_total']):>7} "
            f"{str(r['ieqdep_ok'])+'/'+str(r['ieqdep_total']):>7} "
            f"{str(r['vw076_rows'])+'/'+str(r['tb171_rows']):>9} "
            f"{fmt_num(r['pf_produzido_total'], 2):>9} "
            f"{fmt_num(r['pf_zerar_total'], 2):>9} "
            f"{r['co_termo']:<11} {fmt_brl(r['vr_tmae']):>15} {fmt_reg_term(r):>16}  {status}"
        )

    tot_ciclos_str = f"{tot['nf']}/{tot['fc']}/{tot['sf']}/{tot['ab']}"
    tot_reg_term = f"{tot['reg_com_diff']}/{tot['reg_com_ant']} ({tot['reg_diff_fic']:+.2f})" if tot["reg_com_ant"] > 0 else "-"
    print("-" * len(hdr))
    print(
        f"{'TOTAL ('+str(tot['equipes'])+')':<13} {'-':>8} {tot_ciclos_str:>11} "
        f"{str(tot['ieqpr_ok'])+'/'+str(tot['ieqpr_total']):>7} "
        f"{str(tot['ieqva_ok'])+'/'+str(tot['ieqva_total']):>7} "
        f"{str(tot['ieqnp_ok'])+'/'+str(tot['ieqnp_total']):>7} "
        f"{str(tot['ieqdep_ok'])+'/'+str(tot['ieqdep_total']):>7} "
        f"{str(tot['vw076'])+'/'+str(tot['tb171']):>9} "
        f"{fmt_num(tot['pf_prod'], 2):>9} "
        f"{fmt_num(tot['pf_zerar'], 2):>9} "
        f"{'-':<11} {fmt_brl(soma_tmae):>15} {tot_reg_term:>16}  OK={tot_ok} AL={tot_alerta} ER={tot_erro}"
    )

    # Detalhamento de erros/alertas e tabela gcttb172 por equipe
    for r in resultados:
        mostrar_bloco = (
            r["erros"]
            or r["alertas"]
            or r["reg_detalhes"]
            or (args.detalhe and r["notas"])
            or (not args.resumo and r["tb172_detalhe"])
        )
        if not mostrar_bloco:
            continue

        print(f"\n[{r['co_equipe']} | ajuste={r['nu_ajuste']} | termo={r['co_termo']} | TMAE={fmt_brl(r['vr_tmae'])} | reg={fmt_reg_term(r)}]")
        for e in r["erros"]:
            print(f"  [ERRO]   {e}")
        for a in r["alertas"]:
            print(f"  [ALERTA] {a}")
        if args.detalhe or r["erros"] or r["alertas"] or r["reg_detalhes"]:
            for n in r["notas"]:
                print(f"  [NOTA]   {n}")
            for rd in r["reg_detalhes"]:
                print(f"  [REGR]   {rd}")

        if not args.resumo and r["tb172_detalhe"]:
            sub_hdr = (
                f"  {'FATURA':>6} {'DT_REF':>10} {'PROF':>6} {'PF_PROD':>8} {'PF_ZERAR':>9} "
                f"{'IEQVA(14)':>10} {'IEQNP(15)':>10} {'IEQPR(16)':>10} {'IEQDEP(21)':>10} "
                f"{'FAIXA_FNS':>9} {'TERMO_FICTICIO':>16}"
            )
            print(sub_hdr)
            print("  " + "-" * (len(sub_hdr) - 2))
            profs_validos = [d["prof"] for d in r["tb172_detalhe"] if d["prof"] is not None]
            prof_med = (sum(profs_validos) / len(profs_validos)) if profs_validos else None
            soma_termos_eq = sum((d["vr_termo"] or Decimal("0")) for d in r["tb172_detalhe"])
            for d in r["tb172_detalhe"]:
                print(
                    f"  {d['nu_fatura']:>6} {str(d['dt_referencia']):>10} "
                    f"{fmt_num(d['prof'], 2):>6} {fmt_num(d['pf_prod'], 2):>8} {fmt_num(d['pf_zerar'], 2):>9} "
                    f"{fmt_num(d['ieqva']):>10} {fmt_num(d['ieqnp']):>10} "
                    f"{fmt_num(d['ieqpr']):>10} {fmt_num(d['ieqdep']):>10} "
                    f"{fmt_fns(d['vr_faixa_fns']):>9} {fmt_brl(d['vr_termo']):>16}"
                )
            print("  " + "-" * (len(sub_hdr) - 2))
            saldo_pf = r["pf_produzido_total"] - r["pf_zerar_total"]
            print(
                f"  {'TOTAL':>6} {'':>10} {fmt_num(prof_med, 2):>6} "
                f"{fmt_num(r['pf_produzido_total'], 2):>8} {fmt_num(r['pf_zerar_total'], 2):>9} "
                f"{'Saldo PF: ' + f'{saldo_pf:+.2f}':>43} {'':>9} {fmt_brl(soma_termos_eq):>16}"
            )

    # Totalizador ao final da validacao
    print("\n" + "=" * len(hdr))
    print(
        f"TOTALIZADOR FINAL: {tot['equipes']} equipe(s) | OK={tot_ok} | ALERTA={tot_alerta} | ERRO={tot_erro} | "
        f"IEQPR={tot['ieqpr_ok']}/{tot['ieqpr_total']} | IEQVA={tot['ieqva_ok']}/{tot['ieqva_total']} | "
        f"IEQNP={tot['ieqnp_ok']}/{tot['ieqnp_total']} | IEQDEP={tot['ieqdep_ok']}/{tot['ieqdep_total']} | "
        f"VW76/171={tot['vw076']}/{tot['tb171']} | "
        f"PF={fmt_num(tot['pf_prod'], 2)}/{fmt_num(tot['pf_zerar'], 2)} (saldo {(tot['pf_prod'] - tot['pf_zerar']):+.2f}) | "
        f"Reg={tot['reg_com_diff']}/{tot['reg_com_ant']} ({fmt_brl(tot['reg_diff_fic'])}) | "
        f"Soma TMAE={fmt_brl(soma_tmae)}"
    )
    print("=" * len(hdr))

    if args.relatorio:
        os.makedirs(os.path.dirname(args.relatorio) or ".", exist_ok=True)
        with open(args.relatorio, "w", encoding="utf-8") as f:
            f.write(formatar_markdown(resultados))
        print(f"\nRelatorio salvo em: {args.relatorio}")

    sys.exit(1 if tot_erro > 0 else 0)


if __name__ == "__main__":
    main()
