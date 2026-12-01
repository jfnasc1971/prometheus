package org.prometheus.relatorios.equipe;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.CalculoValorDevidoDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.service.CalculoValorDevidoService;
import org.prometheus.utils.XSSFUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** Cálculo do valor devido para distribuição por PERFIL: uma linha por perfil em cada fatura. */
@Component
public class AbaCalculoValorDevidoPerfil extends AbaCalculoValorDevidoBase {

	private static final Coluna[] COLUNAS = { //
			Coluna.de("Faturamento", 80), //
			Coluna.de("Perfil"), //
			Coluna.de("Dias Fat.", 50), //
			Coluna.de("Preço"), //
			Coluna.de("Qtd. Efetiva"), //
			Coluna.de("Valor Perfil"), //
			Coluna.de("Qtd. Dias Extras"), //
			Coluna.de("APEC"), //
			Coluna.de("Qtd. Dias Ausências"), //
			Coluna.de("DPEC"), //
			Coluna.de("Vr. Previsto"), //
			Coluna.de("FNS", 30), //
			Coluna.de("Vr. Financeiro") };

	@Autowired
	private CalculoValorDevidoService service;

	@Override
	protected int larguraColunas() {
		return 70;
	}

	@Override
	protected void ajustarLarguras(XSSFSheet sheet) {
		setColumnWidth(sheet, 1, 120);
	}

	@Override
	protected CellStylesEnum estiloCabecalho() {
		return CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD;
	}

	@Override
	Coluna[] colunas() {
		return COLUNAS;
	}

	@Override
	protected String formulaValorFinanceiro() {
		return "IF(L%s=\"N/A\",K%s,L%s*K%s)";
	}

	public XSSFCell write(XSSFWorkbook workBook, String coEquipe, List<FaturamentoDTO> faturamentos,
			Map<Long, InsumosFaturamentoDTO> insumos) throws IOException {

		XSSFSheet sheet = criarAba(workBook);

		IntervaloFaturas intervalo = new IntervaloFaturas();

		int pos = quantidadeColunas();

		for (FaturamentoDTO faturamento : faturamentos) {

			InsumosFaturamentoDTO insumo = insumos.get(faturamento.getNuFatura());

			if (insumo == null) {
				continue;
			}

			List<CalculoValorDevidoDTO> valores = service.listar(insumo.getNuFatura(), insumo.getNuEquipe());

			for (CalculoValorDevidoDTO vigencia : valores) {
				XSSFRow row = addNewRow(sheet);

				pos = 0;

				addCell(row, pos++, faturamento.getNuFatura() + " - " + faturamento.getDeFatura());
				addCell(row, pos++, vigencia.getNuPerfil() + " - " + vigencia.getDePerfil());

				XSSFCell cellQtDiasFaturamento = addCell(row, pos++, faturamento.getQtDiasFaturamento());

				XSSFCell cellVrPrecoPerfil = addCell(row, pos++, vigencia.getVrPrecoGrupo(), CellStylesEnum.DECIMAL);

				XSSFCell cellQtEfetivaPerfil = addCell(row, pos++, vigencia.getQtMembrosEfetiva(),
						CellStylesEnum.DECIMAL);

				XSSFCell cellVrPrevistoPerfil = setCellFormula(sheet, row, //
						String.format("%s*%s", //
								cellVrPrecoPerfil.getReference(), //
								cellQtEfetivaPerfil.getReference()), //
						pos++, //
						CellStylesEnum.DECIMAL);

				// EXTRAS
				XSSFCell cellQtDiasExtraPerfil = addCell(row, pos++, vigencia.getQtDiasExtra(), CellStylesEnum.DECIMAL);

				XSSFCell cellVrDiasExtraPerfil = setCellFormula(sheet, row, //
						String.format("(%s/%s)*%s", //
								cellQtDiasExtraPerfil.getReference(), //
								cellQtDiasFaturamento.getReference(), //
								cellVrPrecoPerfil.getReference()), //
						pos++, //
						CellStylesEnum.DECIMAL);

				// AUSENCIAS
				XSSFCell cellQtDiasAusenciaPerfil = addCell(row, pos++, vigencia.getQtDiasAusencia(),
						CellStylesEnum.DECIMAL);

				XSSFCell cellVrDiasAusenciaPerfil = setCellFormula(sheet, row, //
						String.format("(%s/%s)*%s", //
								cellQtDiasAusenciaPerfil.getReference(), //
								cellQtDiasFaturamento.getReference(), //
								cellVrPrecoPerfil.getReference()), //
						pos++, //
						CellStylesEnum.DECIMAL);

				// VALOR PREVISTO
				setCellFormula(sheet, row, //
						String.format("%s+%s-%s", //
								cellVrPrevistoPerfil.getReference(), //
								cellVrDiasExtraPerfil.getReference(), //
								cellVrDiasAusenciaPerfil.getReference()), //
						pos++, //
						CellStylesEnum.DECIMAL);

				// FNS
				if (!XSSFUtils.isNumericValue(insumo.getVrFns())) {
					addCell(row, pos++, "N/A", CellStylesEnum.NORMAL_ALIGN_CENTER);
				} else {
					addCell(row, pos++, BigDecimal.valueOf(insumo.getVrFns().getNumericCellValue()),
							CellStylesEnum.DECIMAL);
				}

				escreverValorFinanceiro(sheet, row, pos++, intervalo);
			}
		}

		return escreverTotal(sheet, pos, intervalo);
	}

}
