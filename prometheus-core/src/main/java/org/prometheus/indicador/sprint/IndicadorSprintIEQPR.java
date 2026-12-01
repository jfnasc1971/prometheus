package org.prometheus.indicador.sprint;

import java.math.BigDecimal;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.indicador.Indicador;
import org.prometheus.indicador.service.IndicadorSprintIEQPRService;
import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.utils.XSSFSheetUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

@Service("IndicadorSprintIEQPR")
@Scope("prototype")
public class IndicadorSprintIEQPR extends Indicador {

	@Autowired
	private IndicadorSprintIEQPRService service;

	public IndicadorSprintIEQPR(IndicadorContratoDTO indicador, RelatorioContext indicadorContext) {
		super(indicador, indicadorContext);
		pos = 10;
	}

	@Override
	public XSSFCell calcular() {
		escreverTitulo();

		// As consultas podem devolver nulo (ex.: sprint sem vigência de membros no período);
		// nesse caso o valor conta como zero e o indicador fica "N/A" (não apurado).
		BigDecimal nuTamanhoSprint = zeroSeNulo(service.calcularTamanhoSprint(context));
		BigDecimal qtDiasSprint = zeroSeNulo(service.contarDiasSprint(context));
		BigDecimal qtMembrosSprint = zeroSeNulo(service.contarMembrosSprint(context));
		BigDecimal qtExtrasSprint = zeroSeNulo(service.contarExtrasSprint(context));
		BigDecimal qtAusenciasSprint = zeroSeNulo(service.contarAusenciasSprint(context));
		BigDecimal vrProdutividadeEsperada = zeroSeNulo(service.recuperarProdutividadeEsperada(indicador, context));

		XSSFCell cellNuTamanhoSprint = null;
		XSSFCell cellQtDiasSprint = null;
		XSSFCell cellQtMembrosSprint = null;
		XSSFCell cellVrProdutividadeEsperada = null;
		XSSFCell cellVrLimiteMaximoIndicador = null;
		XSSFCell cellQtExtrasSprint = null;
		XSSFCell cellQtAusenciasSprint = null;
		XSSFCell cellQtDiasTrabalhados = null;

		XSSFRow row = null;

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Tamanho");
		cellNuTamanhoSprint = XSSFSheetUtils.addCell(row, pos + 2, nuTamanhoSprint);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Qt. Dias Sprint");
		cellQtDiasSprint = XSSFSheetUtils.addCell(row, pos + 2, qtDiasSprint);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Qt. Extras Sprint");
		cellQtExtrasSprint = XSSFSheetUtils.addCell(row, pos + 2, qtExtrasSprint);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Qt. Ausências Sprint");
		cellQtAusenciasSprint = XSSFSheetUtils.addCell(row, pos + 2, qtAusenciasSprint);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Qt. Membros Sprint");
		cellQtMembrosSprint = XSSFSheetUtils.addCell(row, pos + 2, qtMembrosSprint);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Qt. Dias Trabalhados");
		cellQtDiasTrabalhados = XSSFSheetUtils.addCell(row, pos + 2, BigDecimal.ZERO);

		XSSFSheetUtils.setCellFormula(cellQtDiasTrabalhados, String.format("%s+(%s/%s)", //
				cellQtDiasSprint.getReference(), //
				cellQtExtrasSprint.getReference(), //
				cellQtMembrosSprint.getReference()), //
				CellStylesEnum.DECIMAL5);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Produtividade Esperada");
		cellVrProdutividadeEsperada = XSSFSheetUtils.addCell(row, pos + 2, vrProdutividadeEsperada,
				CellStylesEnum.DECIMAL5);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Peso");
		XSSFSheetUtils.addCell(row, pos + 2, indicador.getVrPesoTipoIndicador());

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Limite Máximo");
		cellVrLimiteMaximoIndicador = XSSFSheetUtils.addCell(row, pos + 2, indicador.getVrLimiteMaximoIndicador());

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Valor Indicador");
		XSSFCell result = XSSFSheetUtils.addCell(row, pos + 2, "N/A", CellStylesEnum.NORMAL_ALIGN_CENTER);

		if ((qtDiasSprint.doubleValue() * qtMembrosSprint.doubleValue() * vrProdutividadeEsperada.doubleValue()) != 0) {
			XSSFSheetUtils.setCellFormula(result, String.format("min(%s,%s/%s/%s/%s)", //
					cellVrLimiteMaximoIndicador.getReference(), //
					cellNuTamanhoSprint.getReference(), //
					cellQtMembrosSprint.getReference(), //
					cellQtDiasTrabalhados.getReference(), //
					cellVrProdutividadeEsperada.getReference()), //
					CellStylesEnum.DECIMAL5);
		}

		return result;
	}

	private static BigDecimal zeroSeNulo(BigDecimal valor) {
		return valor == null ? BigDecimal.ZERO : valor;
	}

}
