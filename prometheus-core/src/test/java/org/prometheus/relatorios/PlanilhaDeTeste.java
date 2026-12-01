package org.prometheus.relatorios;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CellValue;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFFormulaEvaluator;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.EquipeDTO;

/**
 * Utilitários de teste: workbook em memória com as fontes e estilos do
 * Prometheus, e avaliação de fórmulas como o Excel faria.
 */
public final class PlanilhaDeTeste extends Relatorio {

	private PlanilhaDeTeste() {
	}

	/** Workbook vazio com fontes e estilos carregados (como em RelatorioEquipe). */
	public static XSSFWorkbook novoWorkbook() {
		XSSFWorkbook wb = new XSSFWorkbook();
		PlanilhaDeTeste p = new PlanilhaDeTeste();
		p.carregarFontes(wb);
		p.carregarEstilos(wb);
		return wb;
	}

	/** Contexto de indicador numa aba nova, começando na linha 0. */
	public static RelatorioContext novoContexto() {
		XSSFWorkbook wb = novoWorkbook();
		XSSFSheet sheet = wb.createSheet("Indicadores");
		EquipeDTO equipe = new EquipeDTO();
		equipe.setCoEquipe("TESTE");
		return new RelatorioContext(equipe, wb, sheet);
	}

	/** Valor numérico da célula, avaliando a fórmula se houver. */
	public static double numero(XSSFCell cell) {
		CellValue v = avaliar(cell);
		if (v.getCellType() != CellType.NUMERIC) {
			throw new AssertionError(cell.getReference() + " não é numérica: " + v.formatAsString()
					+ (cell.getCellType() == CellType.FORMULA ? " (fórmula " + cell.getCellFormula() + ")" : ""));
		}
		return v.getNumberValue();
	}

	/** Texto da célula, avaliando a fórmula se houver. */
	public static String texto(XSSFCell cell) {
		CellValue v = avaliar(cell);
		return v.getCellType() == CellType.STRING ? v.getStringValue() : v.formatAsString();
	}

	public static boolean temFormula(XSSFCell cell) {
		return cell.getCellType() == CellType.FORMULA;
	}

	private static CellValue avaliar(XSSFCell cell) {
		XSSFFormulaEvaluator evaluator = cell.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator();
		evaluator.clearAllCachedResultValues();
		return evaluator.evaluate(cell);
	}
}
