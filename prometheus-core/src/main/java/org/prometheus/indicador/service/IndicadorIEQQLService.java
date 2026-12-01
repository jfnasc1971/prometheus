package org.prometheus.indicador.service;

import org.prometheus.PrometheusException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.utils.DBUtil;
import org.prometheus.utils.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class IndicadorIEQQLService {

	@Autowired
	private DatabaseService databaseService;

	public BigDecimal contarEntreguesNoPeriodo(RelatorioContext context) {

		BigDecimal result = BigDecimal.ZERO;

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {

			conn = databaseService.getDataSource().getConnection();

			StringBuilder sb = new StringBuilder();

			sb.append("select ");
			sb.append("  count(*) ");
			sb.append("from ");
			sb.append("  gct.gcttb086_solicitacao_equipe se ");
			sb.append("  inner join gct.gcttb087_equipe e on e.nu_equipe = se.nu_equipe ");
			sb.append("  inner join gct.gcttb102_fatura f on f.nu_fatura = ? ");
			sb.append("  inner join gct.gcttb005_solicitacao s on (se.nu_solicitacao = s.nu_solicitacao) ");
			sb.append("  inner join gct.gcttb055_servico_contrato sc on( ");
			sb.append("    sc.nu_contrato = e.nu_contrato ");
			sb.append("    and sc.nu_tipo_grupo = e.nu_tipo_grupo ");
			sb.append("    and sc.nu_tipo_servico = se.nu_tipo_servico ");
			sb.append("  ) ");
			sb.append("where ");
			sb.append("  se.nu_equipe = ? ");
			sb.append("  and cast(s.dh_efetiva as date) between f.dt_inicio_fatura ");
			sb.append("  and f.dt_final_fatura ");
			sb.append("  and (se.co_falha_solicitacao is null or se.co_falha_solicitacao = 'NF') ");
			sb.append("  and sc.ic_servico_compoe_calculo_fns = 'S' ");

			pstmt = conn.prepareStatement(sb.toString());
			pstmt.setLong(1, context.getFaturamento().getNuFatura());
			pstmt.setLong(2, context.getEquipe().getNuEquipe());

			rs = pstmt.executeQuery();

			if (rs.next()) {
				result = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			throw new PrometheusException("Erro ao consultar o banco em IndicadorIEQQLService", e);
		} finally {
			DBUtil.close(conn, pstmt, rs);
		}

		return result;
	}

	public BigDecimal contarDevolucoesNoPeriodo(RelatorioContext context) {

		BigDecimal result = BigDecimal.ZERO;

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {

			conn = databaseService.getDataSource().getConnection();

			StringBuilder sb = new StringBuilder();

			sb.append("select ");
			sb.append("  count(*) ");
			sb.append("from ");
			sb.append("  gct.gcttb086_solicitacao_equipe se ");
			sb.append("  inner join gct.gcttb087_equipe e on e.nu_equipe = se.nu_equipe ");
			sb.append("  inner join gct.gcttb102_fatura f on f.nu_fatura = ? ");
			sb.append("  inner join gct.gcttb005_solicitacao s on (se.nu_solicitacao = s.nu_solicitacao) ");
			sb.append("  inner join gct.gcttb055_servico_contrato sc on( ");
			sb.append("    sc.nu_contrato = e.nu_contrato ");
			sb.append("    and sc.nu_tipo_grupo = e.nu_tipo_grupo ");
			sb.append("    and sc.nu_tipo_servico = se.nu_tipo_servico ");
			sb.append("  ) ");
			sb.append("  inner join gct.gcttb181_amostra_devolucao_solicitacao ds on ( ");
			sb.append("    ds.nu_solicitacao = se.nu_solicitacao ");
			sb.append("    and cast(ds.dh_modificacao as date) between f.dt_inicio_fatura and f.dt_final_fatura ");
			sb.append("  ) ");
			sb.append("where ");
			sb.append("  se.nu_equipe = ? ");
			sb.append("  and cast(s.dh_efetiva as date) between f.dt_inicio_fatura and f.dt_final_fatura ");
			sb.append("  and ( ");
			sb.append("    se.co_falha_solicitacao is null ");
			sb.append("    or se.co_falha_solicitacao = 'NF' ");
			sb.append("  ) ");
			sb.append("  and sc.ic_servico_compoe_calculo_fns = 'S' ");

			pstmt = conn.prepareStatement(sb.toString());
			pstmt.setLong(1, context.getFaturamento().getNuFatura());
			pstmt.setLong(2, context.getEquipe().getNuEquipe());

			rs = pstmt.executeQuery();

			if (rs.next()) {
				result = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			throw new PrometheusException("Erro ao consultar o banco em IndicadorIEQQLService", e);
		} finally {
			DBUtil.close(conn, pstmt, rs);
		}

		return result;
	}
}
