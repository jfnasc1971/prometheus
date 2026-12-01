package org.prometheus;

/**
 * Erro de execução do Prometheus (falha de banco, de configuração ou de geração
 * da planilha). Deve ser propagada até o laço de geração, que registra a falha
 * da equipe e segue para a próxima.
 */
public class PrometheusException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public PrometheusException(String message) {
		super(message);
	}

	public PrometheusException(String message, Throwable cause) {
		super(message, cause);
	}
}
