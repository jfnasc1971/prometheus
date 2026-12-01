package org.prometheus.relatorios.equipe;

import org.apache.poi.xssf.usermodel.XSSFCell;

/** Primeira e última célula de valor de uma coluna, para a fórmula sum() do TOTAL. */
final class IntervaloFaturas {

	private XSSFCell primeira;
	private XSSFCell ultima;

	XSSFCell registrar(XSSFCell celula) {
		if (primeira == null) {
			primeira = celula;
		} else {
			ultima = celula;
		}
		return celula;
	}

	boolean isVazio() {
		return primeira == null;
	}

	/** sum(primeira:última), ou sum(primeira:primeira) quando há uma só. */
	String formulaSoma() {
		return String.format("sum(%s:%s)", primeira.getReference(),
				(ultima == null ? primeira : ultima).getReference());
	}
}
