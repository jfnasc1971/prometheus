package org.prometheus.utils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fecha recursos JDBC. Aceita null (por exemplo, quando a conexão falhou) para
 * não esconder a exceção original com um NullPointerException no finally.
 */
public class DBUtil {

	private static final Logger LOG = LogManager.getLogger(DBUtil.class.getSimpleName());

	public static final void close(final Connection conn, final Statement stmt, final ResultSet rs) {
		try {
			if (rs != null) {
				rs.close();
			}
		} catch (SQLException e) {
			LOG.warn("Erro ao fechar ResultSet", e);
		} finally {
			close(conn, stmt);
		}
	}

	public static final void close(final Connection conn, final Statement stmt) {
		try {
			if (stmt != null) {
				stmt.close();
			}
		} catch (SQLException e) {
			LOG.warn("Erro ao fechar Statement", e);
		} finally {
			close(conn);
		}
	}

	public static final void close(final Connection conn) {
		try {
			if (conn != null) {
				conn.close();
			}
		} catch (SQLException e) {
			LOG.warn("Erro ao fechar Connection", e);
		}
	}

}
