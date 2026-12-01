package org.prometheus;

/**
 * A equipe não é processada nesta versão (por exemplo, tipo de contratação
 * Milheiros, ainda não implementado). Não é tratada como erro.
 */
public class EquipeIgnoradaException extends PrometheusException {

	private static final long serialVersionUID = 1L;

	public EquipeIgnoradaException(String message) {
		super(message);
	}
}
