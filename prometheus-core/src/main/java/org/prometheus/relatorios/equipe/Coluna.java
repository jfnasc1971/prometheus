package org.prometheus.relatorios.equipe;

/** Título de coluna do cabeçalho de uma aba e, opcionalmente, sua largura. */
final class Coluna {

	final String titulo;
	final Integer largura;

	private Coluna(String titulo, Integer largura) {
		this.titulo = titulo;
		this.largura = largura;
	}

	static Coluna de(String titulo) {
		return new Coluna(titulo, null);
	}

	static Coluna de(String titulo, int largura) {
		return new Coluna(titulo, largura);
	}
}
