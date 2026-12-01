package org.prometheus.relatorios.equipe;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.VigenciaMembrosDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.service.PrecosEquipeService;
import org.prometheus.service.VigenciaMembrosService;
import org.prometheus.utils.Utils;
import org.prometheus.utils.XSSFSheetUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Memória de cálculo do atendimento por SPRINT com distribuição GLOBAL. A parte
 * comum (sprints, indicadores do contrato via IndicadorSprintFactory, média,
 * desempenho e FNS) está em {@link AbaCalculosSprintBase}; aqui ficam as
 * vigências e os dias da fatura, que alimentam o Cálculo do Valor Devido.
 */
@Component
public class AbaCalculosSprint extends AbaCalculosSprintBase {

	private static final int LAYOUT_COLUMNS_COUNT = 15;

	@Autowired
	private VigenciaMembrosService vigenciasMembrosService;

	@Autowired
	private PrecosEquipeService precoEquipeService;

	/** Vigências da fatura corrente (lidas em deveProcessar e usadas em processarFaturamento). */
	private List<VigenciaMembrosDTO> vigencias;

	@Override
	protected int quantidadeColunas() {
		return LAYOUT_COLUMNS_COUNT;
	}

	@Override
	protected void configurarAba(XSSFSheet sheet) {
		setAllColumnsWidth(sheet, LAYOUT_COLUMNS_COUNT, DEFAULT_COLUMNS_WIDTH);
		setColumnWidth(sheet, 9, 5);
	}

	/** Como antes: só entram faturas com vigência de membros. */
	@Override
	protected boolean deveProcessar(EquipeDTO equipe, FaturamentoDTO faturamento) {
		vigencias = vigenciasMembrosService.listar(faturamento.getNuFatura(), equipe.getNuEquipe());
		return Utils.isNotEmpty(vigencias);
	}

	@Override
	protected void processarFaturamento(EquipeDTO equipe, FaturamentoDTO faturamento, XSSFRow rowReferencia,
			Map<Long, InsumosFaturamentoDTO> result) {

		XSSFSheet sheet = context.getSheet();

		InsumosFaturamentoDTO insumo = new InsumosFaturamentoDTO();

		insumo.setNuFatura(faturamento.getNuFatura());
		insumo.setConsiderarFNS("S".equalsIgnoreCase(faturamento.getIcConsiderarFns()));

		BigDecimal vrPrecoGrupo = precoEquipeService.getVrPrecoGrupoVigente(equipe.getNuEquipe(),
				faturamento.getNuFatura());
		insumo.setVrPreco(vrPrecoGrupo);

		XSSFSheetUtils.addMergedRegion(sheet, rowReferencia, 0, LAYOUT_COLUMNS_COUNT - 1,
				"Fatura: " + faturamento.getNuFatura() + " - " + faturamento.getDeFatura(), //
				CellStylesEnum.LIGHT_BLUE_ALIGN_CENTER_BOLD);

		context.addEmptyRow();

		/**
		 * Vigência dos Membros do Faturamento (à direita)
		 */
		XSSFRow row = context.nextRow();

		int posRowVigencias = row.getRowNum();

		XSSFSheetUtils.addMergedRegion(sheet, row, 10, 14, "Vigência dos Membros do Faturamento", //
				CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		int pos = 10;

		row = context.nextRow();
		addCell(row, pos++, "Dt. Início", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, pos++, "Dt. Final", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, pos++, "Qt. Membros", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, pos++, "Qt. Dias Trab.", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, pos++, "Qt. Efetiva", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		XSSFCell cellInicioVigencias = null;
		XSSFCell cellFinalVigencias = null;

		for (VigenciaMembrosDTO vigencia : vigencias) {
			pos = 10;
			row = context.nextRow();
			addCell(row, pos++, vigencia.getDtInicioVigenciaMembros());
			addCell(row, pos++, vigencia.getDtFinalVigenciaMembros());
			addCell(row, pos++, vigencia.getQtMembrosEquipe());
			addCell(row, pos++, vigencia.getQtDiasTrabalhados(), CellStylesEnum.DECIMAL);

			cellFinalVigencias = addCell(row, pos++, vigencia.getQtEfetiva(), CellStylesEnum.DECIMAL5);
			if (cellInicioVigencias == null) {
				cellInicioVigencias = cellFinalVigencias;
			}
		}

		// Qt. efetiva da fatura (soma das vigências): insumo do Valor Devido
		row = context.nextRow();
		insumo.setQtEfetiva(setCellFormula(sheet, row, String.format("sum(%s:%s)", //
				cellInicioVigencias.getReference(), cellFinalVigencias.getReference()), pos - 1,
				CellStylesEnum.DECIMAL5));

		int rowFimVigencias = context.getRownum();

		/**
		 * Dias Trabalhados no Faturamento (à esquerda, nas linhas das vigências)
		 */
		row = context.getRow(posRowVigencias);
		XSSFSheetUtils.addMergedRegion(sheet, row, 0, 7, "Dias Trabalhados no Faturamento",
				CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		row = context.getRow(posRowVigencias + 1);
		XSSFSheetUtils.addMergedRegion(sheet, row, 0, 1, "Dt. Início", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addMergedRegion(sheet, row, 2, 3, "Dt. Final", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 4, "Qt. Dias", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 5, "Qt. Dias Extra", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addMergedRegion(sheet, row, 6, 7, "Qt. Dias Ausência",
				CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		row = context.getRow(posRowVigencias + 2);
		XSSFSheetUtils.addMergedRegion(sheet, row, 0, 1, faturamento.getDtInicioFatura(),
				CellStylesEnum.NORMAL_ALIGN_CENTER);
		XSSFSheetUtils.addMergedRegion(sheet, row, 2, 3, faturamento.getDtFinalFatura(),
				CellStylesEnum.NORMAL_ALIGN_CENTER);
		addCell(row, 4, faturamento.getQtDiasFaturamento(), CellStylesEnum.DECIMAL);

		// extras e ausências da fatura: insumos do Valor Devido
		insumo.setQtDiasExtra(addCell(row, 5, faturamento.getQtDiasServicoExtra(), CellStylesEnum.DECIMAL));
		insumo.setQtDiasAusencia(XSSFSheetUtils.addMergedRegion(sheet, row, 6, 7, faturamento.getQtDiasAusencia(),
				CellStylesEnum.DECIMAL));

		context.setRownum(Math.max(rowFimVigencias, posRowVigencias + 3));

		context.addEmptyRow();

		result.put(faturamento.getNuFatura(), insumo);
	}
}
