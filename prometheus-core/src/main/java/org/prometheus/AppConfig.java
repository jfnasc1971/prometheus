package org.prometheus;

import org.apache.commons.dbcp2.BasicDataSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.prometheus.utils.Utils;
import org.springframework.beans.BeansException;
import org.springframework.context.support.GenericXmlApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Cria o contexto Spring a partir de profile-&lt;perfil&gt;.xml. O perfil vem de
 * -Dspring.profiles.active (padrão: local). A varredura de componentes é feita
 * pelo próprio XML (org.prometheus).
 */
public class AppConfig {

	private static final Logger LOG = LogManager.getLogger(AppConfig.class.getSimpleName());

	static final String VAR_SENHA = "PROMETHEUS_DB_PASSWORD";

	private static GenericXmlApplicationContext ctx;

	public static final synchronized GenericXmlApplicationContext getApplicationContext() {

		if (ctx == null) {

			GenericXmlApplicationContext novo = new GenericXmlApplicationContext();

			ConfigurableEnvironment env = novo.getEnvironment();

			String perfil = Utils.isEmpty(env.getActiveProfiles()) ? "local" : env.getActiveProfiles()[0];

			LOG.info("ARQUIVO DE CONFIGURACAO: profile-" + perfil + ".xml");
			novo.load("profile-" + perfil + ".xml");

			try {
				novo.refresh();
			} catch (BeansException e) {
				if (String.valueOf(e.getMessage()).contains(VAR_SENHA)) {
					throw new PrometheusException("Senha do banco não informada. Defina a variável de ambiente " //
							+ VAR_SENHA + " (ou -D" + VAR_SENHA + "=...). Opcional: PROMETHEUS_DB_USER (padrão gct).");
				}
				throw e;
			}

			logarBanco(novo, perfil);

			ctx = novo;
		}

		return ctx;
	}

	private static void logarBanco(GenericXmlApplicationContext contexto, String perfil) {
		if (contexto.containsBean("dataSource")) {
			Object ds = contexto.getBean("dataSource");
			if (ds instanceof BasicDataSource) {
				String url = ((BasicDataSource) ds).getUrl();
				LOG.info("PERFIL: " + perfil + " | BANCO: " + nomeBanco(url) + " | USUARIO: "
						+ ((BasicDataSource) ds).getUsername());
			}
		}
	}

	/** jdbc:postgresql://host:5432/banco?opcoes -> banco@host */
	static String nomeBanco(String url) {
		if (url == null) {
			return "?";
		}
		String semPrefixo = url.replaceFirst("^jdbc:[a-z]+://", "");
		String host = semPrefixo.split("[:/]")[0];
		String banco = semPrefixo.contains("/") ? semPrefixo.substring(semPrefixo.indexOf('/') + 1) : "";
		banco = banco.split("\\?")[0];
		return banco + "@" + host;
	}
}
