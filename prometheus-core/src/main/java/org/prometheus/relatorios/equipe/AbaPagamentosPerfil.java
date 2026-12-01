package org.prometheus.relatorios.equipe;

import java.math.BigDecimal;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.TermoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.springframework.stereotype.Component;

/**
 * Pagamentos para distribuição por PERFIL. Além da aba, registra em
 * {@code insumos} o valor pago de cada fatura, usado depois no cálculo do
 * valor devido.
 */
@Component
public class AbaPagamentosPerfil extends AbaPagamentosBase {

	private static final long TERMO_AJUSTE = 12L;
	private static final long TERMO_AJUSTE_AGIL = 21L;

	private static final Coluna[] COLUNAS = { //
			Coluna.de("Faturamento", 80), //
			Coluna.de("Termo"), //
			Coluna.de("Data Emissão"), //
			Coluna.de("Valor Equipe"), //
			Coluna.de("Qtd. de Membros"), //
			Coluna.de("Extras"), //
			Coluna.de("Ausências"), //
			Coluna.de("FNS"), //
			Coluna.de("Valor Previsto"), //
			Coluna.de("Fatura Paga", 80), //
			Coluna.de("Valor Termo") };

	@Override
	protected int quantidadeColunasLayout() {
		return 15;
	}

	@Override
	protected int larguraColunas() {
		return DEFAULT_COLUMNS_WIDTH;
	}

	@Override
	Coluna[] colunas() {
		return COLUNAS;
	}

	public XSSFCell gerar(XSSFWorkbook workBook, String coEquipe, Map<Long, InsumosFaturamentoDTO> insumos)
			throws Exception {
		return gerarAba(workBook, coEquipe, insumos);
	}

	@Override
	protected XSSFCell escreverTermo(XSSFSheet sheet, XSSFRow row, TermoDTO termo, EquipeDTO equipe,
			Map<Long, InsumosFaturamentoDTO> insumos) {

		boolean faturamento = isTermoFaturamento(termo);

		int pos = 0;

		addCell(row, pos++, termo.getNuFaturaGerada() + " - " + termo.getDeFatura());
		addCell(row, pos++, termo.getCoTermo());
		addCell(row, pos++, termo.getDhEmissaoTermo());

		XSSFCell cellVrPrevisto = addCell(row, pos++, faturamento ? termo.getVrPrevistoEquipe() : null,
				CellStylesEnum.DECIMAL);

		addCell(row, pos++, faturamento ? termo.getQtMembroEquipeVigente() : null, CellStylesEnum.DECIMAL);

		XSSFCell cellVrAcrescimo = addCell(row, pos++, faturamento ? termo.getVrAcrescimo() : null,
				CellStylesEnum.DECIMAL);

		XSSFCell cellVrDecrescimo = addCell(row, pos++, faturamento ? termo.getVrDecrescimo() : null,
				CellStylesEnum.DECIMAL);

		// FNS (sem FNS, usa 1)
		BigDecimal fns = termo.getVrFns() == null ? BigDecimal.ONE : termo.getVrFns();
		XSSFCell cellVrFNS = addCell(row, pos++, faturamento ? fns : null, CellStylesEnum.DECIMAL);

		// Valor Previsto
		if (faturamento) {
			setCellFormula(sheet, row, //
					String.format("(%s+%s-%s)*%s", //
							cellVrPrevisto.getReference(), //
							cellVrAcrescimo.getReference(), //
							cellVrDecrescimo.getReference(), //
							cellVrFNS.getReference()), //
					pos++, CellStylesEnum.DECIMAL);
		}

		if (termo.getNuTipoTermo() == TERMO_AJUSTE || termo.getNuTipoTermo() == TERMO_AJUSTE_AGIL) {
			addCell(row, pos++);
		}

		addCell(row, pos++, termo.getNuFaturaPaga() + " - " + termo.getDeFaturaPaga());

		XSSFCell valorTermo = addCell(row, pos++, termo.getVrFinanceiroTermo(), CellStylesEnum.DECIMAL);

		InsumosFaturamentoDTO insumo = new InsumosFaturamentoDTO();
		insumo.setVrPago(valorTermo);
		insumo.setNuFatura(termo.getNuFaturaGerada());
		insumo.setNuEquipe(equipe.getNuEquipe());

		insumos.put(termo.getNuFaturaGerada(), insumo);

		return valorTermo;
	}

}
