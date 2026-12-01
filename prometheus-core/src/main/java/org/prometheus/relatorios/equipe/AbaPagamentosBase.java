package org.prometheus.relatorios.equipe;

import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.TermoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.relatorios.Relatorio;
import org.prometheus.relatorios.RelatorioEquipe;
import org.prometheus.service.EquipeService;
import org.prometheus.service.TermoService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Estrutura comum da aba "Pagamentos": uma linha por termo emitido para a
 * equipe e o TOTAL pago. As subclasses (GLOBAL e PERFIL) definem as colunas e
 * escrevem cada termo.
 */
public abstract class AbaPagamentosBase extends Relatorio {

	/** Tipo de termo de faturamento (os demais são ajustes). */
	protected static final long TERMO_FATURAMENTO = 11L;

	@Autowired
	private TermoService termoService;

	@Autowired
	private EquipeService equipeService;

	protected abstract int quantidadeColunasLayout();

	protected abstract int larguraColunas();

	abstract Coluna[] colunas();

	/**
	 * Escreve o termo na linha, a partir da coluna 0.
	 *
	 * @return a célula com o valor financeiro do termo (última coluna da linha)
	 */
	protected abstract XSSFCell escreverTermo(XSSFSheet sheet, XSSFRow row, TermoDTO termo, EquipeDTO equipe,
			Map<Long, InsumosFaturamentoDTO> insumos);

	protected static boolean isTermoFaturamento(TermoDTO termo) {
		return termo.getNuTipoTermo() == TERMO_FATURAMENTO;
	}

	/**
	 * @param insumos preenchido pela variante PERFIL; null na GLOBAL
	 * @return célula com o total pago (ou "N/A" se não houver termos)
	 */
	protected final XSSFCell gerarAba(XSSFWorkbook workBook, String coEquipe,
			Map<Long, InsumosFaturamentoDTO> insumos) {

		EquipeDTO equipe = equipeService.findBy(coEquipe);

		carregarFontes(workBook);

		carregarEstilos(workBook);

		XSSFSheet sheet = workBook.createSheet(RelatorioEquipe.ABA_PAGAMENTOS);

		sheet.setDisplayGridlines(false);

		setAllColumnsWidth(sheet, quantidadeColunasLayout(), larguraColunas());

		XSSFRow row = addNewRow(sheet);

		int pos = 0;

		for (Coluna coluna : colunas()) {
			if (coluna.largura == null) {
				addCell(row, pos++, coluna.titulo, CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
			} else {
				addCell(row, pos++, coluna.titulo, CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD, coluna.largura);
			}
		}

		List<TermoDTO> termos = termoService.listar(equipe.getNuEquipe());

		IntervaloFaturas intervalo = new IntervaloFaturas();

		for (TermoDTO termo : termos) {
			row = addNewRow(sheet);
			XSSFCell valor = intervalo.registrar(escreverTermo(sheet, row, termo, equipe, insumos));
			pos = valor.getColumnIndex() + 1;
		}

		row = addNewRow(sheet);
		addCell(row, pos - 2, "TOTAL", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
		XSSFCell result = addCell(row, pos - 1, "N/A");

		if (!intervalo.isVazio()) {
			setCellFormula(result, intervalo.formulaSoma(), CellStylesEnum.DECIMAL);
		}

		return result;
	}
}
