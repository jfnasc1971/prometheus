package org.prometheus.relatorios.equipe;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.relatorios.RelatorioEquipe;
import org.springframework.stereotype.Component;

/** Cálculo do valor devido para distribuição GLOBAL: uma linha por fatura. */
@Component
public class AbaCalculoValorDevido extends AbaCalculoValorDevidoBase {

	private static final Coluna[] COLUNAS = { //
			Coluna.de("Faturamento", 80), //
			Coluna.de("Qtd. Dias Fat."), //
			Coluna.de("Preço"), //
			Coluna.de("Qtd. Efetiva"), //
			Coluna.de("Valor Equipe"), //
			Coluna.de("Qtd. Dias Extras"), //
			Coluna.de("APEC"), //
			Coluna.de("Qtd. Dias Ausências"), //
			Coluna.de("DPEC"), //
			Coluna.de("Vr. Previsto Termo"), //
			Coluna.de("FNS", 50), //
			Coluna.de("Vr. Financeiro") };

	@Override
	protected int larguraColunas() {
		return 60;
	}

	@Override
	protected CellStylesEnum estiloCabecalho() {
		return CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD;
	}

	@Override
	Coluna[] colunas() {
		return COLUNAS;
	}

	@Override
	protected String formulaValorFinanceiro() {
		// J20*K20
		return "IF(K%s=\"N/A\",J%s,J%s*K%s)";
	}

	public XSSFCell write(XSSFWorkbook workBook, String coEquipe, List<FaturamentoDTO> faturamentos,
			Map<Long, InsumosFaturamentoDTO> insumos) throws IOException {

		XSSFSheet sheet = criarAba(workBook);

		IntervaloFaturas intervalo = new IntervaloFaturas();

		int pos = quantidadeColunas();

		for (FaturamentoDTO faturamento : faturamentos) {

			InsumosFaturamentoDTO insumo = insumos.get(faturamento.getNuFatura());

			if (insumo != null) {

				XSSFRow row = addNewRow(sheet);
				String linha = String.valueOf(row.getRowNum() + 1);

				pos = 0;

				addCell(row, pos++, faturamento.getNuFatura() + " - " + faturamento.getDeFatura());
				addCell(row, pos++, faturamento.getQtDiasFaturamento());
				addCell(row, pos++, insumo.getVrPreco(), CellStylesEnum.DECIMAL);

				if (insumo.getQtEfetiva() != null) {
					setCellFormula(sheet, row, getCellReference(RelatorioEquipe.ABA_CALCULOS, //
							insumo.getQtEfetiva().getReference()), pos++, CellStylesEnum.DECIMAL);
				}

				setCellFormula(sheet, row, String.format("C%s*D%s", linha, linha), //
						pos++, CellStylesEnum.DECIMAL);

				setCellFormula(sheet, row, getCellReference(RelatorioEquipe.ABA_CALCULOS, //
						insumo.getQtDiasExtra().getReference()), pos++, CellStylesEnum.DECIMAL);

				// =(C20/B20)*F20
				setCellFormula(sheet, row, String.format("(C%s/B%s)*F%s", linha, linha, linha), //
						pos++, CellStylesEnum.DECIMAL);

				setCellFormula(sheet, row, getCellReference(RelatorioEquipe.ABA_CALCULOS, //
						insumo.getQtDiasAusencia().getReference()), pos++, CellStylesEnum.DECIMAL);

				setCellFormula(sheet, row, String.format("(C%s/B%s)*H%s", linha, linha, linha), //
						pos++, CellStylesEnum.DECIMAL);

				// E20+(G20-I20)
				setCellFormula(sheet, row, String.format("E%s+(G%s-I%s)", linha, linha, linha), //
						pos++, CellStylesEnum.DECIMAL);

				if (insumo.getVrFns() != null && !"N/A".equalsIgnoreCase(insumo.getVrFns().toString())) {
					setCellFormula(sheet, row,
							getCellReference(RelatorioEquipe.ABA_CALCULOS, insumo.getVrFns().getReference()), pos++,
							CellStylesEnum.DECIMAL);
				} else {
					addCell(row, pos++, "N/A", CellStylesEnum.NORMAL_ALIGN_CENTER);
				}

				escreverValorFinanceiro(sheet, row, pos++, intervalo);
			}
		}

		return escreverTotal(sheet, pos, intervalo);
	}

}
