package org.prometheus.relatorios.equipe;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.relatorios.Relatorio;
import org.prometheus.relatorios.RelatorioEquipe;

/**
 * Estrutura comum da aba "Cálculo Valor Devido": criação da aba, cabeçalho,
 * coluna "Vr. Financeiro" e linha de TOTAL. As subclasses (GLOBAL e PERFIL)
 * escrevem as linhas de cada fatura.
 */
public abstract class AbaCalculoValorDevidoBase extends Relatorio {

	private static final int LAYOUT_COLUMNS_COUNT = 14;

	/** Largura padrão das colunas da aba. */
	protected abstract int larguraColunas();

	/** Estilo do cabeçalho e do rótulo TOTAL. */
	protected abstract CellStylesEnum estiloCabecalho();

	abstract Coluna[] colunas();

	/**
	 * Fórmula do "Vr. Financeiro" da linha, com %s no lugar do número da linha
	 * (ex.: IF(K%s="N/A",J%s,J%s*K%s)).
	 */
	protected abstract String formulaValorFinanceiro();

	/** Ajustes de largura específicos da variante (chamado após a largura padrão). */
	protected void ajustarLarguras(XSSFSheet sheet) {
	}

	protected final XSSFSheet criarAba(XSSFWorkbook workBook) {

		carregarFontes(workBook);

		carregarEstilos(workBook);

		XSSFSheet sheet = workBook.createSheet(RelatorioEquipe.ABA_CALCULO_VALOR_DEVIDO);

		sheet.setDisplayGridlines(false);

		setAllColumnsWidth(sheet, LAYOUT_COLUMNS_COUNT, larguraColunas());

		ajustarLarguras(sheet);

		XSSFRow row = addNewRow(sheet);

		int pos = 0;

		for (Coluna coluna : colunas()) {
			if (coluna.largura == null) {
				addCell(row, pos++, coluna.titulo, estiloCabecalho());
			} else {
				addCell(row, pos++, coluna.titulo, estiloCabecalho(), coluna.largura);
			}
		}

		return sheet;
	}

	/** Número de colunas do cabeçalho (posição inicial do TOTAL quando não há linhas). */
	protected final int quantidadeColunas() {
		return colunas().length;
	}

	protected final XSSFCell escreverValorFinanceiro(XSSFSheet sheet, XSSFRow row, int pos,
			IntervaloFaturas intervalo) {
		return intervalo.registrar(setCellFormula(sheet, row,
				formulaValorFinanceiro().replaceAll("%s", String.valueOf(row.getRowNum() + 1)), //
				pos, CellStylesEnum.DECIMAL));
	}

	/**
	 * Linha de TOTAL: rótulo em pos-2 e soma em pos-1, onde pos é a coluna
	 * seguinte à última escrita.
	 */
	protected final XSSFCell escreverTotal(XSSFSheet sheet, int pos, IntervaloFaturas intervalo) {

		XSSFRow row = addNewRow(sheet);
		addCell(row, pos - 2, "TOTAL", estiloCabecalho());

		if (intervalo.isVazio()) {
			return addCell(row, pos - 1, "N/A");
		}

		return setCellFormula(sheet, row, intervalo.formulaSoma(), pos - 1, CellStylesEnum.DECIMAL);
	}
}
