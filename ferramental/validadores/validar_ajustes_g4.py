#!/projetos/caixa/sigct/sustentacao/bin/.venv/bin/python
"""
Validador de ajustes das equipes G4 (IEQQL, IEQQPZ, IEQQET, IEQDES, IEQDEP, FNS, gctvw052 e TMAE).
Executa consultas estritamente somente-leitura via /projetos/caixa/sigct/sustentacao/bin/db.py
e cruza com os logs gerados por ./teste.sh em tests/logs/<CO_EQUIPE>_teste_ajuste.log.

Uso:
  ./validar_ajustes_g4.py                          # valida todas as equipes de equipes.txt
  ./validar_ajustes_g4.py BRE202500161             # valida equipe(s) especifica(s)
  ./validar_ajustes_g4.py --relatorio tests/relatorio_validacao_g4.md
  ./validar_ajustes_g4.py --resumo                 # oculta tabela detalhada de gcttb172 no terminal
"""

import argparse
import os
import re
import sys
from collections import Counter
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


def parse_opt_dec(txt):
    if txt is None:
        return None
    s = txt.strip()
    if not s or s.upper() == "<NULL>" or s.upper() == "(NAO GRAVADO)":
        return None
    return Decimal(s)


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


def analisar_log(log_path):
    info = {
        "existe": os.path.exists(log_path),
        "commit": False,
        "erros_log": [],
        "nu_ajuste_log": None,
        "nu_equipe_log": None,
        "faturas_nao_habilitadas": set(),
        "faturas_habilitadas": set(),
        "indicadores_nao_configurados": set(),
        "faturas_log": {},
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
    re_fat = re.compile(
        r"INDICADOR - FATURA:\s*(\d+)\s*\|\s*DT\. FINAL FATURA:\s*(\d{4}-\d{2}-\d{2})\s*\|\s*DT\. CONSIDERA FNS:\s*(\d{4}-\d{2}-\d{2})(.*)"
    )
    re_nao_cfg = re.compile(r"INDICADOR (IEQQL|IEQQPZ|IEQQET|IEQDES|IEQDEP)\s*-\s*NAO CONFIGURADO")

    # IEQQL (17)
    re_ql_ent = re.compile(r"INDICADOR IEQQL - QUANTIDADE DE SERVIÇOS ENTREGUES:\s*(\d+)")
    re_ql_dev = re.compile(r"INDICADOR IEQQL - QUANTIDADE DE SERVIÇOS DEVOLVIDOS:\s*(\d+)")
    re_ql_val = re.compile(r"INDICADOR IEQQL - CALCULO INDICADOR EQUIPE:\s*\d+\s+VALOR:\s*([-\d.]+)")

    # IEQQPZ (18)
    re_pz_ent = re.compile(r"INDICADOR IEQQPZ - .*QUANT\. SERVIÇOS ENTREGUES:\s*(\d+)")
    re_pz_atr = re.compile(r"INDICADOR IEQQPZ - .*QUANT\. SERVIÇOS ENTREGUES COM ATRASO:\s*(\d+)")
    re_pz_val = re.compile(r"INDICADOR IEQQPZ - .*GRUPO:\s*\d+\s+VALOR:\s*(\S+)")

    # IEQQET (19)
    re_et_ent = re.compile(r"INDICADOR IEQQET - QUANTIDADE DE SERVIÇOS ENTREGUES:\s*(\d+)")
    re_et_con = re.compile(r"INDICADOR IEQQET - QUANTIDADE DE SERVIÇOS CONTRATADOS:\s*(\d+)")
    re_et_val = re.compile(r"INDICADOR IEQQET - RESULTADO EQUIPE:\s*\d+\s+VALOR:\s*([-\d.]+)")

    # IEQDES (20)
    re_des_eq = re.compile(
        r"INDICADOR IEQDES - AJUSTE:\s*\d+\s+EQUIPE:\s*\d+\s+FATURA:\s*(\d+)\s+GRUPO:\s*\d+\s+EQUIPE:\s*([-\d.]+)\s+(\S+)\s+(\d{4}-\d{2}-\d{2})"
    )
    re_des_calc = re.compile(
        r"INDICADOR IEQDES - AJUSTE:\s*\d+\s+EQUIPE:\s*\d+\s+FATURA:\s*(\d+)\s+GRUPO:\s*\d+\s+CALCULO:\s*\(([-\d.]+)/(\d+)\)\s+VALOR INDICADOR:\s*(\S+)"
    )
    re_des_nao = re.compile(r"INDICADOR IEQDES - .*VALOR INDICADOR:.*\(NAO GRAVADO\)")

    # IEQDEP (21)
    re_dep_hdr = re.compile(
        r"INDICADOR IEQDEP - EQUIPE:\s*\d+\s*\|\s*AJUSTE:\s*\d+\s*\|\s*GRUPO:\s*\d+\s*\|\s*TIPO ATENDIMENTO:\s*(\S+)"
    )
    re_dep_comp = re.compile(
        r"INDICADOR IEQDEP - .*TP\. INDICADOR:\s*(\d+)\s*\|\s*SOMENTE FATURAMENTO ATUAL:\s*([SN])\s*\|\s*MEDIA:\s*([-\d.]+)\s*\|\s*PESO:\s*([-\d.]+)"
    )
    re_dep_res = re.compile(
        r"INDICADOR IEQDEP - .*INDICADOR:\s*21\s*\|\s*GRUPO:\s*\d+\s*\|\s*SOMA INDICADOR:\s*([-\d.]+)\s*\|\s*PESO INDICADOR:\s*([-\d.]+)\s*\|\s*VALOR INDICADOR:\s*(.+)$"
    )

    re_fns_calc = re.compile(r"FNS CALCULADO:\s*(\d+)\s+(\d+)\s+(\d+)\s+(\S+)")
    re_aplica = re.compile(
        r"APLICANDO INDICADORES - AJUSTE:\s*(\d+)\s*\|\s*EQUIPE:\s*(\d+)\s+\d+\s+\d+\s+(\d+)\s+([-\d.]+)\s+([-\d.]+)\s+([-\d.]+)"
    )
    re_soma_fic = re.compile(r"GERACAO TMAE - SOMA TERMOS FICTICIOS:\s*VR:\s*([-\d.]+)")
    re_soma_pag = re.compile(r"GERACAO TMAE - SOMA TERMOS PAGOS\s*:\s*VR:\s*([-\d.]+)")
    re_vr_tmae = re.compile(r"GERACAO TMAE - VALOR TERMO AJUSTE\s*:\s*VR:\s*([-\d.]+)")
    re_co_termo = re.compile(r"GERACAO TMAE - AJUSTE:\s*(\d+).*TERMO:\s*(\S+)\s+VR:")

    cur_fat = None

    def get_fat_entry(nf):
        if nf not in info["faturas_log"]:
            info["faturas_log"][nf] = {
                "ql": {"ent": None, "dev": None, "val": None, "fns": None},
                "pz": {"ent": None, "atr": None, "val": None, "fns": None},
                "et": {"ent": None, "con": None, "val": None, "fns": None},
                "des": {
                    "equipes": {},
                    "duplicadas": [],
                    "soma": None,
                    "qtd": None,
                    "val": None,
                    "nao_gravado": False,
                    "fns": None,
                },
                "dep": {
                    "tipo_atend": None,
                    "comps": {},
                    "soma": None,
                    "peso": None,
                    "val": None,
                    "nao_gravado": False,
                    "fns": None,
                },
            }
        return info["faturas_log"][nf]

    for idx, line in enumerate(lines, start=1):
        s = line.strip()
        if s == "COMMIT":
            info["commit"] = True
        if s.startswith("ERROR:") or s.startswith("FATAL:") or "division by zero" in s.lower():
            info["erros_log"].append(f"L{idx}: {s}")

        m = re_ajuste.search(s)
        if m:
            info["nu_ajuste_log"] = int(m.group(1))
            info["nu_equipe_log"] = int(m.group(2))

        m = re_fat.search(s)
        if m:
            nf = int(m.group(1))
            resto = m.group(4) or ""
            if "NAO HABILITADO" in resto:
                info["faturas_nao_habilitadas"].add(nf)
                cur_fat = None
            else:
                info["faturas_habilitadas"].add(nf)
                cur_fat = nf
                get_fat_entry(nf)
            continue

        m = re_nao_cfg.search(s)
        if m:
            info["indicadores_nao_configurados"].add(m.group(1))

        if cur_fat is not None:
            fe = get_fat_entry(cur_fat)

            m = re_ql_ent.search(s)
            if m:
                fe["ql"]["ent"] = int(m.group(1))
            m = re_ql_dev.search(s)
            if m:
                fe["ql"]["dev"] = int(m.group(1))
            m = re_ql_val.search(s)
            if m:
                fe["ql"]["val"] = parse_opt_dec(m.group(1))

            m = re_pz_ent.search(s)
            if m:
                fe["pz"]["ent"] = int(m.group(1))
            m = re_pz_atr.search(s)
            if m:
                fe["pz"]["atr"] = int(m.group(1))
            m = re_pz_val.search(s)
            if m:
                fe["pz"]["val"] = parse_opt_dec(m.group(1))

            m = re_et_ent.search(s)
            if m:
                fe["et"]["ent"] = int(m.group(1))
            m = re_et_con.search(s)
            if m:
                fe["et"]["con"] = int(m.group(1))
            m = re_et_val.search(s)
            if m:
                fe["et"]["val"] = parse_opt_dec(m.group(1))

            m = re_des_eq.search(s)
            if m:
                nf_d = int(m.group(1))
                fe_d = get_fat_entry(nf_d)
                val_eq = Decimal(m.group(2))
                co_eq = m.group(3)
                dt_ger = m.group(4)
                if co_eq in fe_d["des"]["equipes"]:
                    fe_d["des"]["duplicadas"].append(co_eq)
                fe_d["des"]["equipes"][co_eq] = {"val": val_eq, "dt_geracao": dt_ger}
            m = re_des_calc.search(s)
            if m:
                nf_d = int(m.group(1))
                fe_d = get_fat_entry(nf_d)
                fe_d["des"]["soma"] = Decimal(m.group(2))
                fe_d["des"]["qtd"] = int(m.group(3))
                fe_d["des"]["val"] = parse_opt_dec(m.group(4))
            if re_des_nao.search(s):
                fe["des"]["nao_gravado"] = True

            m = re_dep_hdr.search(s)
            if m:
                fe["dep"]["tipo_atend"] = m.group(1)
            m = re_dep_comp.search(s)
            if m:
                tp = int(m.group(1))
                fe["dep"]["comps"][tp] = {
                    "somente_atual": m.group(2),
                    "media_peso": Decimal(m.group(3)),
                    "peso": Decimal(m.group(4)),
                }
            m = re_dep_res.search(s)
            if m:
                fe["dep"]["soma"] = Decimal(m.group(1))
                fe["dep"]["peso"] = Decimal(m.group(2))
                raw_val = m.group(3).strip()
                if "NAO GRAVADO" in raw_val.upper():
                    fe["dep"]["nao_gravado"] = True
                    fe["dep"]["val"] = None
                else:
                    fe["dep"]["val"] = parse_opt_dec(raw_val)

            m = re_fns_calc.search(s)
            if m:
                nf_c = int(m.group(2))
                tp_c = int(m.group(3))
                fns_c = parse_opt_dec(m.group(4))
                fe_c = get_fat_entry(nf_c)
                if tp_c == 17:
                    fe_c["ql"]["fns"] = fns_c
                elif tp_c == 18:
                    fe_c["pz"]["fns"] = fns_c
                elif tp_c == 19:
                    fe_c["et"]["fns"] = fns_c
                elif tp_c == 20:
                    fe_c["des"]["fns"] = fns_c
                elif tp_c == 21:
                    fe_c["dep"]["fns"] = fns_c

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
            co = m.group(2)
            info["co_termo_log"] = None if co.upper() == "<NULL>" else co

    return info


def validar_equipe(cur, co_equipe, logs_dir, justificativa):
    res = {
        "co_equipe": co_equipe,
        "nu_equipe": None,
        "co_contrato": None,
        "nu_tipo_grupo": None,
        "nu_ajuste": None,
        "sol_tot": 0,
        "sol_fns_s": 0,
        "sol_fns_nf": 0,
        "sol_fc": 0,
        "sol_entregues": 0,
        "sol_devolucoes": 0,
        "ieqql_ok": 0,
        "ieqql_total": 0,
        "ieqqpz_ok": 0,
        "ieqqpz_total": 0,
        "ieqqet_ok": 0,
        "ieqqet_total": 0,
        "ieqdes_ok": 0,
        "ieqdes_total": 0,
        "ieqdep_ok": 0,
        "ieqdep_total": 0,
        "vw052_ok": True,
        "co_termo": "-",
        "vr_tmae": None,
        "tb172_detalhe": [],
        "erros": [],
        "alertas": [],
        "notas": [],
    }

    # 1. Metadados da equipe e contrato
    cur.execute(
        """
        SELECT e.nu_equipe, e.nu_contrato, c.co_contrato, c.ic_distribui_profissional,
               c.nu_faturamento, e.nu_tipo_grupo, tg.no_tipo_grupo, ai.co_sitio,
               e.dt_considerar_fns AS eq_dt_considerar_fns,
               gc.dt_considerar_fns AS gc_dt_considerar_fns,
               coalesce(e.dt_considerar_fns, gc.dt_considerar_fns) AS dt_considerar_fns,
               gc.ic_tipo_atendimento, gc.ic_dias_calculo_pagamento, gc.ic_calculo_pro_rata
        FROM gct.gcttb087_equipe e
        JOIN gct.gcttb010_contrato c ON c.nu_contrato = e.nu_contrato
        JOIN gct.gcttb032_tipo_grupo tg ON tg.nu_tipo_grupo = e.nu_tipo_grupo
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
    dt_considerar_fns = eq["gc_dt_considerar_fns"]
    res["nu_equipe"] = nu_equipe
    res["co_contrato"] = eq["co_contrato"]
    res["nu_tipo_grupo"] = nu_tipo_grupo

    if eq["ic_tipo_atendimento"] != "A":
        res["erros"].append(
            f"Equipe {co_equipe} tem ic_tipo_atendimento='{eq['ic_tipo_atendimento']}' (esperado 'A' para Grupo 4)."
        )
    if nu_tipo_grupo != 65:
        res["alertas"].append(
            f"Equipe {co_equipe} pertence ao grupo {nu_tipo_grupo} ({eq['no_tipo_grupo']}), diferente de 65 (Grupo 04)."
        )
    if eq["eq_dt_considerar_fns"] is not None and eq["eq_dt_considerar_fns"] != eq["gc_dt_considerar_fns"]:
        res["alertas"].append(
            f"dt_considerar_fns da equipe ({eq['eq_dt_considerar_fns']}) difere do grupo ({eq['gc_dt_considerar_fns']}); "
            "gctfn334 e gctvw052 usam gc.dt_considerar_fns."
        )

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
    log_info = analisar_log(log_path)

    if not log_info["existe"]:
        res["alertas"].append(f"Log nao encontrado: {log_path}")
    else:
        if not log_info["commit"]:
            res["erros"].append("Log nao terminou com COMMIT.")
        for err in log_info["erros_log"]:
            res["erros"].append(f"Erro no log: {err}")
        for ind_nc in sorted(log_info["indicadores_nao_configurados"]):
            res["erros"].append(f"Log reportou {ind_nc} NAO CONFIGURADO para o grupo {nu_tipo_grupo}.")
        if nu_ajuste is not None and log_info["nu_ajuste_log"] is not None and log_info["nu_ajuste_log"] != nu_ajuste:
            res["alertas"].append(
                f"nu_ajuste no log ({log_info['nu_ajuste_log']}) difere do ultimo no banco ({nu_ajuste})."
            )

    if nu_ajuste is None:
        res["erros"].append(f"Nenhum ajuste encontrado no banco com justificativa '{justificativa}'.")
        return res

    # 3. Configuracoes dos indicadores (gcttb115), vinculo IEQDES (gcttb173), servicos FNS (gcttb055), situacoes (gcttb192) e faixas (gcttb057)
    cur.execute(
        """
        SELECT gi.nu_tipo_indicador, trim(ti.sg_tipo_indicador) AS sg,
               gi.vr_fator_ajuste, gi.vr_peso_tipo_indicador,
               gi.vr_limite_maximo_indicador, gi.qt_faturamento,
               gi.ic_apenas_faturamento_atual, gi.ic_aplica_indicador
        FROM gct.gcttb115_grupo_indicador gi
        JOIN gct.gcttb112_tipo_indicador ti ON ti.nu_tipo_indicador = gi.nu_tipo_indicador
        WHERE gi.nu_contrato = %s AND gi.nu_tipo_grupo = %s
        """,
        (nu_contrato, nu_tipo_grupo),
    )
    cfg = {int(r["nu_tipo_indicador"]): r for r in cur.fetchall()}

    for ind_req, sg_req in ((17, "IEQQL"), (18, "IEQQPZ"), (19, "IEQQET"), (20, "IEQDES"), (21, "IEQDEP")):
        if ind_req not in cfg:
            res["erros"].append(
                f"Indicador {sg_req} ({ind_req}) nao configurado em gcttb115 para contrato={nu_contrato}, grupo={nu_tipo_grupo}."
            )

    aplica_ieqdep = 21 in cfg and cfg[21]["ic_aplica_indicador"] == "S"
    if 21 in cfg and not aplica_ieqdep:
        res["alertas"].append(
            f"IEQDEP (21) com ic_aplica_indicador='{cfg[21]['ic_aplica_indicador']}' em gcttb115 "
            f"para contrato={nu_contrato}, grupo={nu_tipo_grupo} (gctfn345/gctfn304 nao aplicam FNS nos termos)."
        )

    # Vinculo do IEQDES (gcttb173_grupo_indicador_vinculo)
    cur.execute(
        """
        SELECT giv.nu_contrato_vinculado, giv.nu_tipo_grupo_vinculado, giv.nu_tipo_indicador_vinculado,
               tg.no_tipo_grupo AS no_grupo_vinculado, trim(ti.sg_tipo_indicador) AS sg_vinculado
        FROM gct.gcttb173_grupo_indicador_vinculo giv
        JOIN gct.gcttb032_tipo_grupo tg ON tg.nu_tipo_grupo = giv.nu_tipo_grupo_vinculado
        JOIN gct.gcttb112_tipo_indicador ti ON ti.nu_tipo_indicador = giv.nu_tipo_indicador_vinculado
        WHERE giv.nu_contrato = %s AND giv.nu_tipo_grupo = %s AND giv.nu_tipo_indicador = 20
        """,
        (nu_contrato, nu_tipo_grupo),
    )
    vinculos_des = cur.fetchall()
    if 20 in cfg and not vinculos_des:
        res["erros"].append(
            f"Indicador IEQDES (20) sem vinculo em gcttb173_grupo_indicador_vinculo para contrato={nu_contrato}, grupo={nu_tipo_grupo}."
        )

    cur.execute(
        """
        SELECT count(*) AS tot_serv,
               sum(CASE WHEN ic_servico_compoe_calculo_fns = 'S' THEN 1 ELSE 0 END) AS serv_fns_s
        FROM gct.gcttb055_servico_contrato
        WHERE nu_contrato = %s AND nu_tipo_grupo = %s
        """,
        (nu_contrato, nu_tipo_grupo),
    )
    row_serv = cur.fetchone()
    tot_serv = int(row_serv["tot_serv"] or 0)
    serv_fns_s = int(row_serv["serv_fns_s"] or 0)
    if serv_fns_s == 0:
        res["alertas"].append(
            f"Nenhum dos {tot_serv} servico(s) em gcttb055_servico_contrato esta com ic_servico_compoe_calculo_fns='S' "
            f"para contrato={nu_contrato}, grupo={nu_tipo_grupo} (IEQQL/IEQQPZ/IEQQET ficam NULL e IEQDEP depende apenas de IEQDES)."
        )

    cur.execute(
        """
        SELECT DISTINCT nu_situacao_atendimento
        FROM gct.gcttb192_servico_contratado
        WHERE nu_contrato = %s AND nu_tipo_grupo = %s AND nu_tipo_indicador = 19
        """,
        (nu_contrato, nu_tipo_grupo),
    )
    sits_192 = {int(r["nu_situacao_atendimento"]) for r in cur.fetchall()}
    if not sits_192:
        res["alertas"].append(
            f"Nenhuma situacao parametrizada em gcttb192_servico_contratado para contrato={nu_contrato}, grupo={nu_tipo_grupo}, indicador=19."
        )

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

    # 4. Termos ficticios (faturas pagas do ajuste) e TMAE
    cur.execute(
        """
        SELECT t.nu_termo_equipe, t.nu_tipo_termo, t.co_termo, t.nu_fatura_paga,
               t.nu_situacao_termo, f.dt_inicio_fatura, f.dt_final_fatura,
               t.vr_financeiro_termo_original, t.vr_financeiro_termo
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

    if termos_tmae:
        res["co_termo"] = termos_tmae[0]["co_termo"] or "-"
        res["vr_tmae"] = termos_tmae[0]["vr_financeiro_termo"]
        if log_info["vr_tmae_log"] is not None and res["vr_tmae"] is not None:
            if abs(res["vr_tmae"] - log_info["vr_tmae_log"]) > Decimal("0.01"):
                res["erros"].append(
                    f"TMAE divergente: banco={res['vr_tmae']} vs log={log_info['vr_tmae_log']}"
                )
        if res["co_termo"] == "-" and res["vr_tmae"] is not None and abs(res["vr_tmae"]) <= Decimal("0.005"):
            res["notas"].append("TMAE zerado (diferenca R$ 0,00 entre termos ficticios e pagos).")
    else:
        res["notas"].append("Sem TMAE (tipo 12) gerado (diferenca zero ou sem faturas).")

    # 5. Amostra de solicitacoes (gcttb177 + gcttb178) e devolucoes (gcttb181)
    cur.execute(
        """
        SELECT se.nu_solicitacao, se.nu_tipo_servico, se.no_tipo_servico,
               se.ic_solicitacao_compoe_fns, se.co_falha_solicitacao,
               s.co_solicitacao, s.nu_situacao_solicitacao, s.de_situacao_solicitacao,
               date(s.dh_prevista) AS dt_prevista,
               gct.gctfn316_calc_dt_prevista(s.nu_solicitacao, date(s.dh_prevista)) AS dt_prev_calc,
               date(s.dh_efetiva) AS dt_efetiva
        FROM gct.gcttb177_amostra_solicitacao_equipe se
        JOIN gct.gcttb178_amostra_solicitacao s
          ON s.nu_solicitacao = se.nu_solicitacao AND s.nu_ajuste = se.nu_ajuste
        WHERE se.nu_ajuste = %s AND se.nu_equipe = %s
        """,
        (nu_ajuste, nu_equipe),
    )
    sols = cur.fetchall()

    cur.execute(
        """
        SELECT ds.nu_solicitacao, date(ds.dh_modificacao) AS dt_dev,
               se.ic_solicitacao_compoe_fns, se.co_falha_solicitacao
        FROM gct.gcttb181_amostra_devolucao_solicitacao ds
        JOIN gct.gcttb177_amostra_solicitacao_equipe se
          ON se.nu_solicitacao = ds.nu_solicitacao AND se.nu_ajuste = ds.nu_ajuste
        JOIN gct.gcttb178_amostra_solicitacao s
          ON s.nu_solicitacao = se.nu_solicitacao AND s.nu_ajuste = se.nu_ajuste
        WHERE ds.nu_ajuste = %s AND se.nu_equipe = %s
        """,
        (nu_ajuste, nu_equipe),
    )
    devs = cur.fetchall()

    res["sol_tot"] = len(sols)
    sols_fns = [s for s in sols if s["ic_solicitacao_compoe_fns"] == "S"]
    sols_fns_nf = [s for s in sols_fns if s["co_falha_solicitacao"] == "NF"]
    res["sol_fns_s"] = len(sols_fns)
    res["sol_fns_nf"] = len(sols_fns_nf)
    res["sol_fc"] = sum(1 for s in sols if s["co_falha_solicitacao"] == "FC")
    res["sol_entregues"] = sum(1 for s in sols_fns_nf if s["dt_efetiva"] is not None)
    devs_fns_nf = [
        d for d in devs if d["ic_solicitacao_compoe_fns"] == "S" and d["co_falha_solicitacao"] == "NF"
    ]
    res["sol_devolucoes"] = len(devs_fns_nf)

    # Alertas de qualidade de dados na amostra FNS
    concluidas_sem_efetiva = [
        s for s in sols_fns_nf
        if s["dt_efetiva"] is None
        and s["nu_situacao_solicitacao"] is not None
        and int(s["nu_situacao_solicitacao"]) in sits_192
        and (s["de_situacao_solicitacao"] or "").lower() in ("concluído", "concluido", "implantado", "pronto", "encerrado", "aceito")
    ]
    if concluidas_sem_efetiva:
        cods = ", ".join((s["co_solicitacao"] or str(s["nu_solicitacao"])) for s in concluidas_sem_efetiva[:5])
        extra = f" (+{len(concluidas_sem_efetiva) - 5})" if len(concluidas_sem_efetiva) > 5 else ""
        res["alertas"].append(
            f"{len(concluidas_sem_efetiva)} solicitacao(oes) FNS='S' em situacao concluida/contratada mas com dh_efetiva IS NULL "
            f"(impacta IEQQET=0 e omite IEQQL/IEQQPZ): {cods}{extra}."
        )

    entregues_fora_192 = [
        s for s in sols_fns_nf
        if s["dt_efetiva"] is not None
        and (s["nu_situacao_solicitacao"] is None or int(s["nu_situacao_solicitacao"]) not in sits_192)
    ]
    if entregues_fora_192:
        cods = ", ".join(
            f"{s['co_solicitacao'] or s['nu_solicitacao']}(sit={s['nu_situacao_solicitacao']}-{s['de_situacao_solicitacao']})"
            for s in entregues_fora_192[:5]
        )
        res["alertas"].append(
            f"{len(entregues_fora_192)} solicitacao(oes) FNS='S' entregue(s) com situacao fora de gcttb192 "
            f"(entra no numerador de IEQQET mas nao no denominador): {cods}."
        )

    if res["sol_tot"] > 0 and res["sol_fns_s"] == 0:
        cnt_serv = Counter((s["no_tipo_servico"] or str(s["nu_tipo_servico"])) for s in sols)
        top_serv = ", ".join(f"{nome}={qtd}" for nome, qtd in cnt_serv.most_common(4))
        tot_ent_all = sum(1 for s in sols if s["dt_efetiva"] is not None)
        tot_fora_192 = sum(
            1 for s in sols
            if s["dt_efetiva"] is not None
            and (s["nu_situacao_solicitacao"] is None or int(s["nu_situacao_solicitacao"]) not in sits_192)
        )
        tot_concl_sem_efet = sum(
            1 for s in sols
            if s["dt_efetiva"] is None
            and (s["de_situacao_solicitacao"] or "").lower() in ("concluído", "concluido")
        )
        res["notas"].append(
            f"Amostra possui {res['sol_tot']} solicitacao(oes) ({top_serv}), nenhuma com ic_solicitacao_compoe_fns='S'; "
            f"entre todas: {tot_ent_all} com dh_efetiva ({tot_fora_192} em situacao fora de gcttb192), "
            f"{tot_concl_sem_efet} 'Concluido' sem dh_efetiva e {len(devs)} devolucao(oes) em gcttb181."
        )

    # 6. Registros gravados em gcttb172 para o ajuste e checagem de integridade de gctvw052
    cur.execute(
        """
        SELECT nu_valor_indicador, nu_fatura_ajuste, dt_referencia, nu_tipo_indicador,
               vr_calculo_indicador, vr_peso_tipo_indicador, vr_faixa_fns
        FROM gct.gcttb172_valor_indicador_equipe
        WHERE nu_ajuste = %s AND nu_equipe = %s
        ORDER BY dt_referencia, nu_fatura_ajuste, nu_tipo_indicador, nu_valor_indicador
        """,
        (nu_ajuste, nu_equipe),
    )
    rows_172 = cur.fetchall()
    map_172 = {}
    for r in rows_172:
        if r["nu_fatura_ajuste"] is not None:
            k = (int(r["nu_fatura_ajuste"]), int(r["nu_tipo_indicador"]))
            if k in map_172:
                res["erros"].append(f"Duplicidade em gcttb172 para fatura={k[0]}, indicador={k[1]}.")
            map_172[k] = r

    # Checa se existem linhas de previa mascarando gctvw052 para a equipe
    cur.execute(
        """
        SELECT v.dt_referencia, v.nu_tipo_indicador,
               max(CASE WHEN v.nu_fatura_previa IS NOT NULL THEN v.nu_valor_indicador END) AS max_previa,
               max(CASE WHEN v.nu_fatura_previa IS NULL THEN v.nu_valor_indicador END) AS max_real
        FROM gct.gcttb172_valor_indicador_equipe v
        WHERE v.nu_equipe = %s
        GROUP BY v.dt_referencia, v.nu_tipo_indicador
        HAVING max(CASE WHEN v.nu_fatura_previa IS NOT NULL THEN v.nu_valor_indicador END) >
               coalesce(max(CASE WHEN v.nu_fatura_previa IS NULL THEN v.nu_valor_indicador END), 0)
        """,
        (nu_equipe,),
    )
    prev_masked = cur.fetchall()
    if prev_masked:
        res["vw052_ok"] = False
        res["erros"].append(
            f"gctvw052 mascarada por previa em {len(prev_masked)} chave(s) (dt_referencia, indicador) "
            f"(ex.: {prev_masked[0]['dt_referencia']} ind={prev_masked[0]['nu_tipo_indicador']})."
        )

    # Checa o que gctvw052 retorna atualmente para a equipe
    cur.execute(
        """
        SELECT dt_referencia, nu_fatura, nu_ajuste, nu_tipo_indicador,
               vr_calculo_indicador, vr_peso_tipo_indicador, vr_faixa_fns
        FROM gct.gctvw052_valor_indicador_equipe
        WHERE nu_equipe = %s AND nu_tipo_grupo = %s
        ORDER BY dt_referencia, nu_tipo_indicador
        """,
        (nu_equipe, nu_tipo_grupo),
    )
    rows_vw052 = cur.fetchall()
    map_vw052 = {(r["dt_referencia"], int(r["nu_tipo_indicador"])): r for r in rows_vw052}

    # Verifica se existe ajuste mais recente em gcttb172 (para distinguir de defeito real em gctvw052)
    cur.execute(
        """
        SELECT max(nu_ajuste) AS max_aj
        FROM gct.gcttb172_valor_indicador_equipe
        WHERE nu_equipe = %s AND nu_ajuste IS NOT NULL
        """,
        (nu_equipe,),
    )
    max_aj_172 = cur.fetchone()["max_aj"]
    eh_ultimo_ajuste = (max_aj_172 is None) or (int(max_aj_172) == nu_ajuste)

    # Pre-carrega ultimos ajustes das equipes vinculadas ao IEQDES (para detectar registros obsoletos em gctvw052)
    max_aj_vinc = {}
    if vinculos_des:
        grupos_vinc = list({int(v["nu_tipo_grupo_vinculado"]) for v in vinculos_des})
        contratos_vinc = list({int(v["nu_contrato_vinculado"]) for v in vinculos_des})
        cur.execute(
            """
            SELECT nu_equipe, max(nu_ajuste) AS max_aj
            FROM gct.gcttb172_valor_indicador_equipe
            WHERE nu_contrato = ANY(%s)
              AND nu_tipo_grupo = ANY(%s)
              AND nu_ajuste IS NOT NULL
            GROUP BY nu_equipe
            """,
            (contratos_vinc, grupos_vinc),
        )
        max_aj_vinc = {int(r["nu_equipe"]): int(r["max_aj"]) for r in cur.fetchall()}

    qt_fat_janela = int(cfg[21]["qt_faturamento"]) if (21 in cfg and cfg[21]["qt_faturamento"] is not None) else 3
    soma_fic_calc = Decimal("0")
    faturas_so_ieqdes = 0

    # 7. Validacao fatura a fatura (IEQQL, IEQQPZ, IEQQET, IEQDES, IEQDEP, FNS, Termo Ficticio)
    for t in termos_fic:
        nf = int(t["nu_fatura_paga"])
        dti = t["dt_inicio_fatura"]
        dtf = t["dt_final_fatura"]
        termo_id = int(t["nu_termo_equipe"])
        vr_termo_db = t["vr_financeiro_termo"] or Decimal("0")
        soma_fic_calc += vr_termo_db

        r17 = map_172.get((nf, 17))
        r18 = map_172.get((nf, 18))
        r19 = map_172.get((nf, 19))
        r20 = map_172.get((nf, 20))
        r21 = map_172.get((nf, 21))

        # Termo ficticio fora da situacao 2 (Previo) — ex.: 5 (Pendente, sem membros/preco) — ignorado por gctfn334
        if int(t["nu_situacao_termo"] or 0) != 2:
            for ind_id, row_ind in ((17, r17), (18, r18), (19, r19), (20, r20), (21, r21)):
                if row_ind is not None and row_ind["vr_calculo_indicador"] is not None:
                    res["erros"].append(
                        f"Fatura {nf} (termo ficticio situacao={t['nu_situacao_termo']}) possui indicador {ind_id} gravado em gcttb172."
                    )
            continue

        # Fatura anterior a dt_considerar_fns
        if dtf < dt_considerar_fns:
            for ind_id, row_ind in ((17, r17), (18, r18), (19, r19), (20, r20), (21, r21)):
                if row_ind is not None:
                    res["erros"].append(
                        f"Fatura {nf} ({dtf} < dt_considerar_fns {dt_considerar_fns}) possui indicador {ind_id} gravado em gcttb172."
                    )
            if log_info["existe"] and nf in log_info["faturas_habilitadas"]:
                res["erros"].append(
                    f"Fatura {nf} ({dtf} < dt_considerar_fns {dt_considerar_fns}) foi marcada como habilitada no log."
                )
            continue

        # Edge case: dtf == dt_considerar_fns (gctfn334 usa >= mas gctvw052 usa >)
        if dtf == dt_considerar_fns:
            res["vw052_ok"] = False
            res["alertas"].append(
                f"Fatura {nf} tem dt_final_fatura == dt_considerar_fns ({dtf}): gctfn334 calcula (>=), mas gctvw052 filtra (>)."
            )

        fe_log = log_info["faturas_log"].get(nf) if log_info["existe"] else None
        if log_info["existe"] and nf not in log_info["faturas_habilitadas"]:
            res["erros"].append(f"Fatura {nf} ({dtf}) nao encontrada como habilitada no log.")

        # --- Recalculo independente de IEQQL (17), IEQQPZ (18), IEQQET (19) a partir da amostra ---
        ent_ql = sum(
            1 for s in sols_fns_nf
            if s["dt_efetiva"] is not None and dti <= s["dt_efetiva"] <= dtf
        )
        dev_ql = sum(
            1 for d in devs_fns_nf
            if d["dt_dev"] is not None and dti <= d["dt_dev"] <= dtf
        )
        esp_17 = (Decimal(ent_ql) / Decimal(ent_ql + dev_ql)) if ent_ql > 0 else None

        ent_pz = ent_ql
        atr_pz = sum(
            1 for s in sols_fns_nf
            if s["dt_efetiva"] is not None
            and dti <= s["dt_efetiva"] <= dtf
            and s["dt_prev_calc"] is not None
            and s["dt_efetiva"] > s["dt_prev_calc"]
        )
        esp_18 = (Decimal("1") - (Decimal(atr_pz) / Decimal(ent_pz))) if ent_pz > 0 else None

        ent_et = sum(
            1 for s in sols_fns_nf
            if s["dt_prev_calc"] is not None
            and dti <= s["dt_prev_calc"] <= dtf
            and s["dt_efetiva"] is not None
        )
        con_et = sum(
            1 for s in sols_fns_nf
            if s["dt_prev_calc"] is not None
            and dti <= s["dt_prev_calc"] <= dtf
            and s["nu_situacao_solicitacao"] is not None
            and int(s["nu_situacao_solicitacao"]) in sits_192
        )
        esp_19 = (Decimal(ent_et) / Decimal(con_et)) if con_et > 0 else None

        if ent_ql == 0 and dev_ql > 0:
            res["alertas"].append(
                f"IEQQL fatura {nf}: {dev_ql} devolucao(oes) no periodo sem nenhuma entrega (IEQQL=NULL)."
            )
        if ent_et > con_et:
            res["alertas"].append(
                f"IEQQET fatura {nf}: entregues ({ent_et}) > contratados ({con_et}) -> valor={fmt_num(esp_19)} "
                "(solicitacao entregue com situacao fora de gcttb192)."
            )

        # --- Conferencia IEQQL (17): banco + log ---
        if 17 in cfg:
            res["ieqql_total"] += 1
            ok_17 = True
            if r17 is None:
                res["erros"].append(f"IEQQL ausente em gcttb172 na fatura {nf}.")
                ok_17 = False
            else:
                v17 = r17["vr_calculo_indicador"]
                if (v17 is None) != (esp_17 is None) or (
                    v17 is not None and esp_17 is not None and abs(v17 - esp_17) > Decimal("0.00005")
                ):
                    res["erros"].append(
                        f"IEQQL fatura {nf}: banco={v17} vs recalculado={esp_17} (ent={ent_ql}, dev={dev_ql})."
                    )
                    ok_17 = False
                if r17["vr_peso_tipo_indicador"] != cfg[17]["vr_peso_tipo_indicador"]:
                    res["erros"].append(
                        f"IEQQL fatura {nf}: peso banco={r17['vr_peso_tipo_indicador']} vs gcttb115={cfg[17]['vr_peso_tipo_indicador']}."
                    )
                    ok_17 = False
            if fe_log is not None:
                lql = fe_log["ql"]
                if lql["ent"] != ent_ql or lql["dev"] != dev_ql:
                    res["erros"].append(
                        f"IEQQL fatura {nf} (log vs amostra): log ent/dev={lql['ent']}/{lql['dev']} vs amostra={ent_ql}/{dev_ql}."
                    )
                    ok_17 = False
                if (lql["val"] is None) != (esp_17 is None) or (
                    lql["val"] is not None and esp_17 is not None and abs(lql["val"] - esp_17) > Decimal("0.00005")
                ):
                    res["erros"].append(
                        f"IEQQL fatura {nf} (log vs esperado): log={lql['val']} vs esperado={esp_17}."
                    )
                    ok_17 = False
            if ok_17:
                res["ieqql_ok"] += 1

        # --- Conferencia IEQQPZ (18): banco + log ---
        if 18 in cfg:
            res["ieqqpz_total"] += 1
            ok_18 = True
            if r18 is None:
                res["erros"].append(f"IEQQPZ ausente em gcttb172 na fatura {nf}.")
                ok_18 = False
            else:
                v18 = r18["vr_calculo_indicador"]
                if (v18 is None) != (esp_18 is None) or (
                    v18 is not None and esp_18 is not None and abs(v18 - esp_18) > Decimal("0.00005")
                ):
                    res["erros"].append(
                        f"IEQQPZ fatura {nf}: banco={v18} vs recalculado={esp_18} (ent={ent_pz}, atr={atr_pz})."
                    )
                    ok_18 = False
                if r18["vr_peso_tipo_indicador"] != cfg[18]["vr_peso_tipo_indicador"]:
                    res["erros"].append(
                        f"IEQQPZ fatura {nf}: peso banco={r18['vr_peso_tipo_indicador']} vs gcttb115={cfg[18]['vr_peso_tipo_indicador']}."
                    )
                    ok_18 = False
            if fe_log is not None:
                lpz = fe_log["pz"]
                if lpz["ent"] != ent_pz or lpz["atr"] != atr_pz:
                    res["erros"].append(
                        f"IEQQPZ fatura {nf} (log vs amostra): log ent/atr={lpz['ent']}/{lpz['atr']} vs amostra={ent_pz}/{atr_pz}."
                    )
                    ok_18 = False
                if (lpz["val"] is None) != (esp_18 is None) or (
                    lpz["val"] is not None and esp_18 is not None and abs(lpz["val"] - esp_18) > Decimal("0.00005")
                ):
                    res["erros"].append(
                        f"IEQQPZ fatura {nf} (log vs esperado): log={lpz['val']} vs esperado={esp_18}."
                    )
                    ok_18 = False
            if ok_18:
                res["ieqqpz_ok"] += 1

        # --- Conferencia IEQQET (19): banco + log ---
        if 19 in cfg:
            res["ieqqet_total"] += 1
            ok_19 = True
            if r19 is None:
                res["erros"].append(f"IEQQET ausente em gcttb172 na fatura {nf}.")
                ok_19 = False
            else:
                v19 = r19["vr_calculo_indicador"]
                if (v19 is None) != (esp_19 is None) or (
                    v19 is not None and esp_19 is not None and abs(v19 - esp_19) > Decimal("0.00005")
                ):
                    res["erros"].append(
                        f"IEQQET fatura {nf}: banco={v19} vs recalculado={esp_19} (ent={ent_et}, con={con_et})."
                    )
                    ok_19 = False
                if r19["vr_peso_tipo_indicador"] != cfg[19]["vr_peso_tipo_indicador"]:
                    res["erros"].append(
                        f"IEQQET fatura {nf}: peso banco={r19['vr_peso_tipo_indicador']} vs gcttb115={cfg[19]['vr_peso_tipo_indicador']}."
                    )
                    ok_19 = False
            if fe_log is not None:
                let = fe_log["et"]
                if let["ent"] != ent_et or let["con"] != con_et:
                    res["erros"].append(
                        f"IEQQET fatura {nf} (log vs amostra): log ent/con={let['ent']}/{let['con']} vs amostra={ent_et}/{con_et}."
                    )
                    ok_19 = False
                if (let["val"] is None) != (esp_19 is None) or (
                    let["val"] is not None and esp_19 is not None and abs(let["val"] - esp_19) > Decimal("0.00005")
                ):
                    res["erros"].append(
                        f"IEQQET fatura {nf} (log vs esperado): log={let['val']} vs esperado={esp_19}."
                    )
                    ok_19 = False
            if ok_19:
                res["ieqqet_ok"] += 1

        # --- Recalculo independente e conferencia de IEQDES (20): banco + log + checagem de obsoletos em gctvw052 ---
        qtd_eq_des = 0
        if 20 in cfg:
            res["ieqdes_total"] += 1
            cur.execute(
                """
                SELECT e.nu_equipe, e.co_equipe, vie.nu_ajuste,
                       vie.vr_calculo_indicador, vie.dt_referencia,
                       vie.dh_geracao_indicador_equipe::date AS dt_geracao
                FROM gct.gctvw052_valor_indicador_equipe vie
                JOIN gct.gcttb087_equipe e
                  ON e.nu_equipe = vie.nu_equipe AND e.nu_contrato = %s
                JOIN gct.gcttb001_area_interna ai ON ai.nu_area_interna = e.nu_area_interna
                JOIN gct.gcttb010_contrato c ON c.nu_contrato = e.nu_contrato
                JOIN gct.gcttb102_fatura f
                  ON f.nu_faturamento = c.nu_faturamento
                 AND f.dt_final_fatura = vie.dt_referencia
                 AND f.co_sitio = ai.co_sitio
                JOIN gct.gcttb173_grupo_indicador_vinculo giv
                  ON giv.nu_tipo_grupo_vinculado = vie.nu_tipo_grupo
                 AND giv.nu_contrato_vinculado = vie.nu_contrato
                 AND giv.nu_tipo_indicador_vinculado = vie.nu_tipo_indicador
                WHERE vie.vr_calculo_indicador IS NOT NULL
                  AND giv.nu_tipo_indicador = 20
                  AND giv.nu_contrato = %s
                  AND giv.nu_tipo_grupo = %s
                  AND f.dt_final_fatura = %s
                """,
                (nu_contrato, nu_contrato, nu_tipo_grupo, dtf),
            )
            des_rows = cur.fetchall()
            qtd_eq_des = len(des_rows)
            soma_des = sum((dr["vr_calculo_indicador"] for dr in des_rows), Decimal("0"))
            esp_20 = (soma_des / Decimal(qtd_eq_des)) if qtd_eq_des > 0 else None

            # Checa registros obsoletos (de ajuste anterior) nas equipes vinculadas em gctvw052
            obsoletos = [
                dr for dr in des_rows
                if int(dr["nu_equipe"]) in max_aj_vinc
                and (dr["nu_ajuste"] is None or int(dr["nu_ajuste"]) < max_aj_vinc[int(dr["nu_equipe"])])
            ]
            if obsoletos:
                vivos = [dr for dr in des_rows if dr not in obsoletos]
                media_sem_obs = (
                    sum((dr["vr_calculo_indicador"] for dr in vivos), Decimal("0")) / Decimal(len(vivos))
                    if vivos else None
                )
                det_obs = ", ".join(
                    f"{dr['co_equipe']}(aj={dr['nu_ajuste']}<{max_aj_vinc[int(dr['nu_equipe'])]}, val={fmt_num(dr['vr_calculo_indicador'])})"
                    for dr in obsoletos
                )
                res["alertas"].append(
                    f"IEQDES fatura {nf} ({dtf}): gctvw052 incluiu {len(obsoletos)} registro(s) obsoleto(s) de ajuste anterior "
                    f"em equipe vinculada [{det_obs}]; media com obsoleto={fmt_num(esp_20)} (n={qtd_eq_des}) vs "
                    f"sem obsoleto={fmt_num(media_sem_obs)} (n={len(vivos)})."
                )

            ok_20 = True
            if esp_20 is None:
                if r20 is not None:
                    res["erros"].append(
                        f"IEQDES fatura {nf} ({dtf}): 0 equipes vinculadas em gctvw052 mas gravou {r20['vr_calculo_indicador']}."
                    )
                    ok_20 = False
                if fe_log is not None and not fe_log["des"]["nao_gravado"] and fe_log["des"]["val"] is not None:
                    res["erros"].append(
                        f"IEQDES fatura {nf} ({dtf}): 0 equipes vinculadas mas log gravou {fe_log['des']['val']}."
                    )
                    ok_20 = False
            else:
                if r20 is None or r20["vr_calculo_indicador"] is None:
                    res["erros"].append(
                        f"IEQDES ausente/NULL em gcttb172 na fatura {nf} ({dtf}) (esperado={fmt_num(esp_20)}, n={qtd_eq_des})."
                    )
                    ok_20 = False
                else:
                    v20 = r20["vr_calculo_indicador"]
                    if abs(v20 - esp_20) > Decimal("0.00005"):
                        res["erros"].append(
                            f"IEQDES fatura {nf} ({dtf}): banco={v20:.6f} vs recalculado={esp_20:.6f} (n={qtd_eq_des})."
                        )
                        ok_20 = False
                    if r20["vr_peso_tipo_indicador"] != cfg[20]["vr_peso_tipo_indicador"]:
                        res["erros"].append(
                            f"IEQDES fatura {nf}: peso banco={r20['vr_peso_tipo_indicador']} vs gcttb115={cfg[20]['vr_peso_tipo_indicador']}."
                        )
                        ok_20 = False
                if fe_log is not None:
                    ldes = fe_log["des"]
                    if ldes["duplicadas"]:
                        res["erros"].append(
                            f"IEQDES fatura {nf} (log): equipe(s) vinculada(s) duplicada(s): {ldes['duplicadas']}."
                        )
                        ok_20 = False
                    map_db_des = {dr["co_equipe"]: dr["vr_calculo_indicador"] for dr in des_rows}
                    if set(ldes["equipes"].keys()) != set(map_db_des.keys()):
                        res["erros"].append(
                            f"IEQDES fatura {nf} (log vs gctvw052): equipes log={sorted(ldes['equipes'].keys())} "
                            f"vs gctvw052={sorted(map_db_des.keys())}."
                        )
                        ok_20 = False
                    else:
                        for eq_v, val_db in map_db_des.items():
                            val_lg = ldes["equipes"][eq_v]["val"]
                            if abs(val_lg - val_db) > Decimal("0.00005"):
                                res["erros"].append(
                                    f"IEQDES fatura {nf} eq vinculada {eq_v}: log={val_lg} vs gctvw052={val_db}."
                                )
                                ok_20 = False
                    if ldes["qtd"] != qtd_eq_des:
                        res["erros"].append(
                            f"IEQDES fatura {nf} (log vs gctvw052): qtd log={ldes['qtd']} vs gctvw052={qtd_eq_des}."
                        )
                        ok_20 = False
                    if ldes["val"] is None or abs(ldes["val"] - esp_20) > Decimal("0.00005"):
                        res["erros"].append(
                            f"IEQDES fatura {nf} (log vs esperado): log={ldes['val']} vs esperado={esp_20:.6f}."
                        )
                        ok_20 = False
            if ok_20:
                res["ieqdes_ok"] += 1

        # Checa aderencia de gctvw052 ao ajuste (quando este for o ultimo ajuste da equipe)
        if eh_ultimo_ajuste and dtf > dt_considerar_fns:
            for ind_id, row_ind in ((17, r17), (18, r18), (19, r19), (20, r20), (21, r21)):
                if row_ind is None:
                    continue
                vw_row = map_vw052.get((dtf, ind_id))
                if vw_row is None:
                    res["vw052_ok"] = False
                    res["erros"].append(
                        f"gctvw052 sem registro para fatura {nf} ({dtf}), indicador {ind_id} (presente em gcttb172)."
                    )
                elif vw_row["nu_ajuste"] is None or int(vw_row["nu_ajuste"]) != nu_ajuste:
                    res["vw052_ok"] = False
                    res["erros"].append(
                        f"gctvw052 fatura {nf} ({dtf}) ind={ind_id} aponta para nu_ajuste={vw_row['nu_ajuste']} em vez de {nu_ajuste}."
                    )

        # --- Recalculo independente do IEQDEP (21) via janela movel + faturamento atual sobre gcttb172 do ajuste ---
        cur.execute(
            """
            SELECT vict.nu_tipo_indicador, vict.vr_peso_tipo_indicador,
                   avg(vict.vr_calculo_indicador) AS media,
                   'N'::text AS somente_atual
            FROM gct.gcttb172_valor_indicador_equipe vict
            WHERE vict.nu_ajuste = %s
              AND vict.nu_equipe = %s
              AND vict.nu_tipo_grupo = %s
              AND vict.vr_calculo_indicador IS NOT NULL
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
            UNION ALL
            SELECT vict.nu_tipo_indicador, vict.vr_peso_tipo_indicador,
                   avg(vict.vr_calculo_indicador) AS media,
                   'S'::text AS somente_atual
            FROM gct.gcttb172_valor_indicador_equipe vict
            WHERE vict.nu_ajuste = %s
              AND vict.nu_equipe = %s
              AND vict.nu_tipo_grupo = %s
              AND vict.vr_calculo_indicador IS NOT NULL
              AND vict.nu_tipo_indicador IN (
                  SELECT DISTINCT ti.nu_tipo_indicador
                  FROM gct.gcttb112_tipo_indicador ti
                  JOIN gct.gcttb115_grupo_indicador gi ON gi.nu_tipo_indicador = ti.nu_tipo_indicador
                  WHERE gi.nu_contrato = vict.nu_contrato
                    AND gi.nu_tipo_grupo = vict.nu_tipo_grupo
                    AND trim(ti.sg_tipo_indicador) <> 'IEQDEP'
                    AND coalesce(gi.ic_apenas_faturamento_atual, 'N') = 'S'
              )
              AND vict.dt_referencia::date = %s
            GROUP BY vict.nu_tipo_indicador, vict.vr_peso_tipo_indicador
            """,
            (
                nu_ajuste, nu_equipe, nu_tipo_grupo, dtf, dtf, qt_fat_janela,
                nu_ajuste, nu_equipe, nu_tipo_grupo, dtf,
            ),
        )
        comps = cur.fetchall()

        res["tb172_detalhe"].append(
            {
                "nu_fatura": nf,
                "dt_referencia": dtf,
                "ent_ql": ent_ql,
                "dev_ql": dev_ql,
                "ent_pz": ent_pz,
                "atr_pz": atr_pz,
                "ent_et": ent_et,
                "con_et": con_et,
                "qtd_des": qtd_eq_des,
                "ieqql": r17["vr_calculo_indicador"] if r17 else None,
                "ieqqpz": r18["vr_calculo_indicador"] if r18 else None,
                "ieqqet": r19["vr_calculo_indicador"] if r19 else None,
                "ieqdes": r20["vr_calculo_indicador"] if r20 else None,
                "ieqdep": r21["vr_calculo_indicador"] if r21 else None,
                "vr_faixa_fns": r21["vr_faixa_fns"] if r21 else None,
                "vr_termo": vr_termo_db,
            }
        )

        if not comps:
            if r21 is not None and r21["vr_calculo_indicador"] is not None:
                res["erros"].append(
                    f"Fatura {nf} sem componentes na janela mas com IEQDEP gravado ({r21['vr_calculo_indicador']})."
                )
            if fe_log is not None and not fe_log["dep"]["nao_gravado"] and fe_log["dep"]["val"] is not None:
                res["erros"].append(
                    f"Fatura {nf} sem componentes na janela mas log gravou IEQDEP={fe_log['dep']['val']}."
                )
            continue

        res["ieqdep_total"] += 1
        soma_5d = Decimal("0")
        peso_tot = Decimal("0")
        comps_esp = {}
        for cp in comps:
            tp = int(cp["nu_tipo_indicador"])
            w = cp["vr_peso_tipo_indicador"]
            mp = cp["media"] * w
            comps_esp[tp] = (mp, w, cp["somente_atual"])
            soma_5d = (soma_5d + mp).quantize(Decimal("0.00001"), rounding=ROUND_HALF_UP)
            peso_tot += w
        esp_ieqdep = soma_5d / peso_tot
        esp_fns = buscar_faixa_fns(esp_ieqdep)

        if set(comps_esp.keys()) == {20}:
            faturas_so_ieqdes += 1

        ok_fat = True

        # Verifica componentes IEQDEP no log
        if fe_log is not None:
            ldep = fe_log["dep"]
            if ldep["tipo_atend"] is not None and ldep["tipo_atend"] != "A":
                res["erros"].append(
                    f"IEQDEP fatura {nf} (log): TIPO ATENDIMENTO='{ldep['tipo_atend']}' (esperado 'A')."
                )
                ok_fat = False
            if set(ldep["comps"].keys()) != set(comps_esp.keys()):
                res["erros"].append(
                    f"IEQDEP fatura {nf} (log vs janela ajuste): indicadores log={sorted(ldep['comps'].keys())} "
                    f"vs janela ajuste={sorted(comps_esp.keys())} (possivel contaminacao em gctvw052)."
                )
                ok_fat = False
            else:
                for tp, (mp_esp, w_esp, sa_esp) in comps_esp.items():
                    lc = ldep["comps"][tp]
                    if (
                        abs(lc["media_peso"] - mp_esp) > Decimal("0.0001")
                        or lc["peso"] != w_esp
                        or lc["somente_atual"] != sa_esp
                    ):
                        res["erros"].append(
                            f"IEQDEP fatura {nf} ind={tp} (log vs janela): log media*peso={lc['media_peso']} "
                            f"(peso={lc['peso']}, atual={lc['somente_atual']}) vs esperado={mp_esp:.5f} "
                            f"(peso={w_esp}, atual={sa_esp})."
                        )
                        ok_fat = False

        if r21 is None or r21["vr_calculo_indicador"] is None:
            motivo = ""
            if soma_5d == 0 and peso_tot > 0:
                motivo = " — possivel bloqueio 'vrSomaIndicador <> 0' em gctfn342 quando soma=0"
            res["erros"].append(
                f"IEQDEP ausente/NULL em gcttb172 na fatura {nf} (esperado={esp_ieqdep:.5f}, peso={peso_tot}{motivo})."
            )
            continue

        v21 = r21["vr_calculo_indicador"]
        fns21 = r21["vr_faixa_fns"]
        if abs(v21 - esp_ieqdep) > Decimal("0.00005"):
            res["erros"].append(
                f"IEQDEP fatura {nf}: banco={v21:.6f} vs recalculado={esp_ieqdep:.6f}."
            )
            ok_fat = False
        if fns21 != esp_fns:
            res["erros"].append(
                f"FNS fatura {nf}: banco={fns21} vs faixa esperada={esp_fns} (IEQDEP={v21:.5f})."
            )
            ok_fat = False
        if fe_log is not None:
            ldep = fe_log["dep"]
            if ldep["val"] is None or abs(ldep["val"] - esp_ieqdep) > Decimal("0.00005"):
                res["erros"].append(
                    f"IEQDEP fatura {nf} (log vs esperado): log={ldep['val']} vs esperado={esp_ieqdep:.6f}."
                )
                ok_fat = False
            if ldep["fns"] != esp_fns:
                res["erros"].append(
                    f"FNS fatura {nf} (log vs esperado): log={ldep['fns']} vs esperado={esp_fns}."
                )
                ok_fat = False

        # Confere aplicacao do FNS no termo ficticio (respeitando ic_aplica_indicador em gcttb115)
        if aplica_ieqdep:
            if termo_id in log_info["aplicacao_fns"]:
                ap = log_info["aplicacao_fns"][termo_id]
                esp_termo = ap["vr_antes"] * (fns21 or Decimal("0"))
                if abs(vr_termo_db - esp_termo) > Decimal("0.01"):
                    res["erros"].append(
                        f"Termo ficticio {termo_id} (fat={nf}): banco={vr_termo_db:.2f} vs antes({ap['vr_antes']:.2f})*FNS({fns21})={esp_termo:.2f}."
                    )
                    ok_fat = False
            elif log_info["existe"] and fns21 is not None:
                res["erros"].append(
                    f"Termo ficticio {termo_id} (fat={nf}) com FNS={fns21} nao apareceu em 'APLICANDO INDICADORES' no log."
                )
                ok_fat = False
        else:
            if termo_id in log_info["aplicacao_fns"]:
                res["erros"].append(
                    f"Termo ficticio {termo_id} (fat={nf}) apareceu em 'APLICANDO INDICADORES' no log apesar de IEQDEP estar com ic_aplica_indicador<>'S'."
                )
                ok_fat = False

        if ok_fat:
            res["ieqdep_ok"] += 1

    if faturas_so_ieqdes > 0:
        res["notas"].append(
            f"Em {faturas_so_ieqdes}/{res['ieqdep_total']} fatura(s), IEQDEP foi composto exclusivamente por IEQDES "
            f"(peso 3,0/10,0 = 100% do peso efetivo), pois IEQQL/IEQQPZ/IEQQET ficaram NULL."
        )

    if log_info["soma_ficticios_log"] is not None:
        if abs(soma_fic_calc - log_info["soma_ficticios_log"]) > Decimal("0.01"):
            res["erros"].append(
                f"Soma termos ficticios banco ({soma_fic_calc:.2f}) difere do log ({log_info['soma_ficticios_log']:.2f})."
            )
    if (
        log_info["soma_ficticios_log"] is not None
        and log_info["soma_pagos_log"] is not None
        and log_info["vr_tmae_log"] is not None
    ):
        diff_log = log_info["soma_ficticios_log"] - log_info["soma_pagos_log"]
        if abs(diff_log - log_info["vr_tmae_log"]) > Decimal("0.01"):
            res["erros"].append(
                f"Fechamento TMAE no log inconsistente: ficticios({log_info['soma_ficticios_log']:.2f}) - "
                f"pagos({log_info['soma_pagos_log']:.2f}) = {diff_log:.2f} vs TMAE={log_info['vr_tmae_log']:.2f}."
            )

    return res


def calcular_totais(resultados):
    tot = {
        "equipes": len(resultados),
        "ok": 0,
        "alerta": 0,
        "erro": 0,
        "sol_tot": 0,
        "sol_fns_s": 0,
        "sol_entregues": 0,
        "sol_devolucoes": 0,
        "ieqql_ok": 0,
        "ieqql_total": 0,
        "ieqqpz_ok": 0,
        "ieqqpz_total": 0,
        "ieqqet_ok": 0,
        "ieqqet_total": 0,
        "ieqdes_ok": 0,
        "ieqdes_total": 0,
        "ieqdep_ok": 0,
        "ieqdep_total": 0,
        "vw052_ok": 0,
        "soma_tmae": Decimal("0"),
    }
    for r in resultados:
        if r["erros"]:
            tot["erro"] += 1
        elif r["alertas"]:
            tot["alerta"] += 1
        else:
            tot["ok"] += 1
        tot["sol_tot"] += r["sol_tot"]
        tot["sol_fns_s"] += r["sol_fns_s"]
        tot["sol_entregues"] += r["sol_entregues"]
        tot["sol_devolucoes"] += r["sol_devolucoes"]
        tot["ieqql_ok"] += r["ieqql_ok"]
        tot["ieqql_total"] += r["ieqql_total"]
        tot["ieqqpz_ok"] += r["ieqqpz_ok"]
        tot["ieqqpz_total"] += r["ieqqpz_total"]
        tot["ieqqet_ok"] += r["ieqqet_ok"]
        tot["ieqqet_total"] += r["ieqqet_total"]
        tot["ieqdes_ok"] += r["ieqdes_ok"]
        tot["ieqdes_total"] += r["ieqdes_total"]
        tot["ieqdep_ok"] += r["ieqdep_ok"]
        tot["ieqdep_total"] += r["ieqdep_total"]
        if r["vw052_ok"]:
            tot["vw052_ok"] += 1
        if r["vr_tmae"] is not None:
            tot["soma_tmae"] += r["vr_tmae"]
    return tot


def formatar_markdown(resultados):
    tot = calcular_totais(resultados)
    linhas = [
        "# Relatório de Validação — Ajustes Equipes G4",
        "",
        "| Equipe | Contrato | Ajuste | Sol. (Tot/FNS/Ent/Dev) | IEQQL | IEQQPZ | IEQQET | IEQDES | IEQDEP | vw052 | Termo | TMAE | Status |",
        "|---|---:|---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|---|---:|:---:|",
    ]
    for r in resultados:
        status = "ERRO" if r["erros"] else ("ALERTA" if r["alertas"] else "OK")
        sol_str = f"{r['sol_tot']}/{r['sol_fns_s']}/{r['sol_entregues']}/{r['sol_devolucoes']}"
        vw_str = "OK" if r["vw052_ok"] else "ERRO"
        linhas.append(
            f"| {r['co_equipe']} | {r['co_contrato'] or '-'} | {r['nu_ajuste'] or '-'} | {sol_str} "
            f"| {r['ieqql_ok']}/{r['ieqql_total']} | {r['ieqqpz_ok']}/{r['ieqqpz_total']} "
            f"| {r['ieqqet_ok']}/{r['ieqqet_total']} | {r['ieqdes_ok']}/{r['ieqdes_total']} "
            f"| {r['ieqdep_ok']}/{r['ieqdep_total']} "
            f"| {vw_str} | {r['co_termo']} | {fmt_brl(r['vr_tmae'])} | **{status}** |"
        )

    tot_sol = f"{tot['sol_tot']}/{tot['sol_fns_s']}/{tot['sol_entregues']}/{tot['sol_devolucoes']}"
    linhas.append(
        f"| **TOTAL ({tot['equipes']})** | — | — | **{tot_sol}** "
        f"| **{tot['ieqql_ok']}/{tot['ieqql_total']}** | **{tot['ieqqpz_ok']}/{tot['ieqqpz_total']}** "
        f"| **{tot['ieqqet_ok']}/{tot['ieqqet_total']}** | **{tot['ieqdes_ok']}/{tot['ieqdes_total']}** "
        f"| **{tot['ieqdep_ok']}/{tot['ieqdep_total']}** "
        f"| **{tot['vw052_ok']}/{tot['equipes']}** | — | **{fmt_brl(tot['soma_tmae'])}** "
        f"| **OK={tot['ok']} / AL={tot['alerta']} / ER={tot['erro']}** |"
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

        if r["tb172_detalhe"]:
            linhas.append("")
            linhas.append("### `gcttb172_valor_indicador_equipe` (contagens e indicadores mês a mês)")
            linhas.append("")
            linhas.append(
                "| Fatura | Dt. Referência | QL (Ent/Dev) | PZ (Ent/Atr) | ET (Ent/Con) | DES (Eq) "
                "| IEQQL (17) | IEQQPZ (18) | IEQQET (19) | IEQDES (20) | IEQDEP (21) | `vr_faixa_fns` | Termo Fictício |"
            )
            linhas.append("|---:|:---:|:---:|:---:|:---:|---:|---:|---:|---:|---:|---:|---:|---:|")
            soma_termos_eq = sum((d["vr_termo"] or Decimal("0")) for d in r["tb172_detalhe"])
            t_ql_e = sum(d["ent_ql"] for d in r["tb172_detalhe"])
            t_ql_d = sum(d["dev_ql"] for d in r["tb172_detalhe"])
            t_pz_e = sum(d["ent_pz"] for d in r["tb172_detalhe"])
            t_pz_a = sum(d["atr_pz"] for d in r["tb172_detalhe"])
            t_et_e = sum(d["ent_et"] for d in r["tb172_detalhe"])
            t_et_c = sum(d["con_et"] for d in r["tb172_detalhe"])
            for d in r["tb172_detalhe"]:
                linhas.append(
                    f"| {d['nu_fatura']} | {d['dt_referencia']} "
                    f"| {d['ent_ql']}/{d['dev_ql']} | {d['ent_pz']}/{d['atr_pz']} | {d['ent_et']}/{d['con_et']} | {d['qtd_des']} "
                    f"| {fmt_num(d['ieqql'])} | {fmt_num(d['ieqqpz'])} | {fmt_num(d['ieqqet'])} "
                    f"| {fmt_num(d['ieqdes'])} | {fmt_num(d['ieqdep'])} | {fmt_fns(d['vr_faixa_fns'])} | {fmt_brl(d['vr_termo'])} |"
                )
            linhas.append(
                f"| **TOTAL** | — | **{t_ql_e}/{t_ql_d}** | **{t_pz_e}/{t_pz_a}** | **{t_et_e}/{t_et_c}** | — "
                f"| — | — | — | — | — | — | **{fmt_brl(soma_termos_eq)}** |"
            )
        linhas.append("")

    linhas.extend(
        [
            "---",
            "",
            "## Totalizador Final",
            "",
            f"- **Equipes validadas**: {tot['equipes']} (`OK={tot['ok']}`, `ALERTA={tot['alerta']}`, `ERRO={tot['erro']}`)",
            f"- **Solicitações (Tot/FNS/Ent/Dev)**: `{tot_sol}`",
            f"- **Indicadores**: `IEQQL={tot['ieqql_ok']}/{tot['ieqql_total']}` | "
            f"`IEQQPZ={tot['ieqqpz_ok']}/{tot['ieqqpz_total']}` | "
            f"`IEQQET={tot['ieqqet_ok']}/{tot['ieqqet_total']}` | "
            f"`IEQDES={tot['ieqdes_ok']}/{tot['ieqdes_total']}` | "
            f"`IEQDEP={tot['ieqdep_ok']}/{tot['ieqdep_total']}` | "
            f"`vw052={tot['vw052_ok']}/{tot['equipes']}`",
            f"- **Soma TMAE**: **{fmt_brl(tot['soma_tmae'])}**",
            "",
        ]
    )
    return "\n".join(linhas)


def main():
    parser = argparse.ArgumentParser(description="Valida ajustes das equipes G4 (banco + logs).")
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
        f"{'EQUIPE':<13} {'AJUSTE':>8} {'SOL(T/F/E/D)':>14} {'IEQQL':>7} {'IEQQPZ':>7} "
        f"{'IEQQET':>7} {'IEQDES':>7} {'IEQDEP':>7} {'VW52':>5} {'TERMO':<11} {'TMAE':>16}  STATUS"
    )
    print(hdr)
    print("-" * len(hdr))
    for r in resultados:
        status = "ERRO" if r["erros"] else ("ALERTA" if r["alertas"] else "OK")
        sol_str = f"{r['sol_tot']}/{r['sol_fns_s']}/{r['sol_entregues']}/{r['sol_devolucoes']}"
        vw_str = "OK" if r["vw052_ok"] else "ERRO"
        print(
            f"{r['co_equipe']:<13} {str(r['nu_ajuste'] or '-'):>8} {sol_str:>14} "
            f"{str(r['ieqql_ok'])+'/'+str(r['ieqql_total']):>7} "
            f"{str(r['ieqqpz_ok'])+'/'+str(r['ieqqpz_total']):>7} "
            f"{str(r['ieqqet_ok'])+'/'+str(r['ieqqet_total']):>7} "
            f"{str(r['ieqdes_ok'])+'/'+str(r['ieqdes_total']):>7} "
            f"{str(r['ieqdep_ok'])+'/'+str(r['ieqdep_total']):>7} "
            f"{vw_str:>5} {r['co_termo']:<11} {fmt_brl(r['vr_tmae']):>16}  {status}"
        )

    tot_sol_str = f"{tot['sol_tot']}/{tot['sol_fns_s']}/{tot['sol_entregues']}/{tot['sol_devolucoes']}"
    print("-" * len(hdr))
    print(
        f"{'TOTAL ('+str(tot['equipes'])+')':<13} {'-':>8} {tot_sol_str:>14} "
        f"{str(tot['ieqql_ok'])+'/'+str(tot['ieqql_total']):>7} "
        f"{str(tot['ieqqpz_ok'])+'/'+str(tot['ieqqpz_total']):>7} "
        f"{str(tot['ieqqet_ok'])+'/'+str(tot['ieqqet_total']):>7} "
        f"{str(tot['ieqdes_ok'])+'/'+str(tot['ieqdes_total']):>7} "
        f"{str(tot['ieqdep_ok'])+'/'+str(tot['ieqdep_total']):>7} "
        f"{str(tot['vw052_ok'])+'/'+str(tot['equipes']):>5} {'-':<11} {fmt_brl(soma_tmae):>16}  "
        f"OK={tot_ok} AL={tot_alerta} ER={tot_erro}"
    )

    # Detalhamento de erros/alertas e tabela gcttb172 por equipe
    for r in resultados:
        mostrar_bloco = (
            r["erros"]
            or r["alertas"]
            or (args.detalhe and r["notas"])
            or (not args.resumo and r["tb172_detalhe"])
        )
        if not mostrar_bloco:
            continue

        print(f"\n[{r['co_equipe']} | ajuste={r['nu_ajuste']} | termo={r['co_termo']} | TMAE={fmt_brl(r['vr_tmae'])}]")
        for e in r["erros"]:
            print(f"  [ERRO]   {e}")
        for a in r["alertas"]:
            print(f"  [ALERTA] {a}")
        if args.detalhe or r["erros"] or r["alertas"]:
            for n in r["notas"]:
                print(f"  [NOTA]   {n}")

        if not args.resumo and r["tb172_detalhe"]:
            sub_hdr = (
                f"  {'FATURA':>6} {'DT_REF':>10} {'QL(E/D)':>8} {'PZ(E/A)':>8} {'ET(E/C)':>8} {'DES':>4} "
                f"{'IEQQL(17)':>10} {'IEQQPZ(18)':>10} {'IEQQET(19)':>10} {'IEQDES(20)':>10} {'IEQDEP(21)':>10} "
                f"{'FAIXA_FNS':>9} {'TERMO_FICTICIO':>16}"
            )
            print(sub_hdr)
            print("  " + "-" * (len(sub_hdr) - 2))
            soma_termos_eq = sum((d["vr_termo"] or Decimal("0")) for d in r["tb172_detalhe"])
            t_ql_e = sum(d["ent_ql"] for d in r["tb172_detalhe"])
            t_ql_d = sum(d["dev_ql"] for d in r["tb172_detalhe"])
            t_pz_e = sum(d["ent_pz"] for d in r["tb172_detalhe"])
            t_pz_a = sum(d["atr_pz"] for d in r["tb172_detalhe"])
            t_et_e = sum(d["ent_et"] for d in r["tb172_detalhe"])
            t_et_c = sum(d["con_et"] for d in r["tb172_detalhe"])
            for d in r["tb172_detalhe"]:
                print(
                    f"  {d['nu_fatura']:>6} {str(d['dt_referencia']):>10} "
                    f"{str(d['ent_ql'])+'/'+str(d['dev_ql']):>8} "
                    f"{str(d['ent_pz'])+'/'+str(d['atr_pz']):>8} "
                    f"{str(d['ent_et'])+'/'+str(d['con_et']):>8} "
                    f"{d['qtd_des']:>4} "
                    f"{fmt_num(d['ieqql']):>10} {fmt_num(d['ieqqpz']):>10} "
                    f"{fmt_num(d['ieqqet']):>10} {fmt_num(d['ieqdes']):>10} {fmt_num(d['ieqdep']):>10} "
                    f"{fmt_fns(d['vr_faixa_fns']):>9} {fmt_brl(d['vr_termo']):>16}"
                )
            print("  " + "-" * (len(sub_hdr) - 2))
            print(
                f"  {'TOTAL':>6} {'':>10} "
                f"{str(t_ql_e)+'/'+str(t_ql_d):>8} "
                f"{str(t_pz_e)+'/'+str(t_pz_a):>8} "
                f"{str(t_et_e)+'/'+str(t_et_c):>8} "
                f"{'':>4} {'':>64} {fmt_brl(soma_termos_eq):>16}"
            )

    # Totalizador ao final da validacao
    print("\n" + "=" * len(hdr))
    print(
        f"TOTALIZADOR FINAL: {tot['equipes']} equipe(s) | OK={tot_ok} | ALERTA={tot_alerta} | ERRO={tot_erro} | "
        f"IEQQL={tot['ieqql_ok']}/{tot['ieqql_total']} | IEQQPZ={tot['ieqqpz_ok']}/{tot['ieqqpz_total']} | "
        f"IEQQET={tot['ieqqet_ok']}/{tot['ieqqet_total']} | IEQDES={tot['ieqdes_ok']}/{tot['ieqdes_total']} | "
        f"IEQDEP={tot['ieqdep_ok']}/{tot['ieqdep_total']} | "
        f"VW52={tot['vw052_ok']}/{tot['equipes']} | Soma TMAE={fmt_brl(soma_tmae)}"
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
