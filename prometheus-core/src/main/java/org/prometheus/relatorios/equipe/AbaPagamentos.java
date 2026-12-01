package org.prometheus.relatorios.equipe;

import java.io.IOException;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.TermoDTO;
import org.springframework.stereotype.Component;

/** Pagamentos para distribuição GLOBAL. */
@Component
public class AbaPagamentos extends AbaPagamentosBase {

	private static final Coluna[] COLUNAS = { //
			Coluna.de("Faturamento", 80), //
			Coluna.de("Termo"), //
			Coluna.de("Data Emissão"), //
			Coluna.de("Preço"), //
			Coluna.de("Qtd. Efetiva"), //
			Coluna.de("Vr. Previsto Equipe"), //
			Coluna.de("Qtd. Dias Extras"), //
			Coluna.de("APEC"), //
			Coluna.de("Qtd. Dias Ausência"), //
			Coluna.de("DPEC"), //
			Coluna.de("Vr. Previsto Termo"), //
			Coluna.de("FNS", 40), //
			Coluna.de("Fatura Paga", 80), //
			Coluna.de("Vr. Termo") };

	@Override
	protected int quantidadeColunasLayout() {
		return 14;
	}

	@Override
	protected int larguraColunas() {
		return 60;
	}

	@Override
	Coluna[] colunas() {
		return COLUNAS;
	}

	public XSSFCell write(XSSFWorkbook workBook, String coEquipe) throws IOException {
		return gerarAba(workBook, coEquipe, null);
	}

	@Override
	protected XSSFCell escreverTermo(XSSFSheet sheet, XSSFRow row, TermoDTO termo, EquipeDTO equipe,
			Map<Long, InsumosFaturamentoDTO> insumos) {

		boolean faturamento = isTermoFaturamento(termo);

		int pos = 0;

		addCell(row, pos++, termo.getNuFaturaGerada() + " - " + termo.getDeFatura());
		addCell(row, pos++, termo.getCoTermo());
		addCell(row, pos++, termo.getDhEmissaoTermo());
		addCell(row, pos++, faturamento ? termo.getVrPrecoGrupo() : null);
		addCell(row, pos++, faturamento ? termo.getQtMembroEquipeVigente() : null);
		addCell(row, pos++, faturamento ? termo.getVrPrevistoEquipe() : null);
		addCell(row, pos++, faturamento ? termo.getDiaServicoExtra() : null);
		addCell(row, pos++, faturamento ? termo.getVrAcrescimo() : null);
		addCell(row, pos++, faturamento ? termo.getQtDiaAusencia() : null);
		addCell(row, pos++, faturamento ? termo.getVrDecrescimo() : null);
		addCell(row, pos++, faturamento ? termo.getVrFinanceiroTermoOriginal() : null);

		if (termo.getVrFns() == null) {
			addCell(row, pos++);
		} else {
			addCell(row, pos++, faturamento ? termo.getVrFns() : null);
		}

		addCell(row, pos++, termo.getNuFaturaPaga() + " - " + termo.getDeFaturaPaga());

		return addCell(row, pos++, termo.getVrFinanceiroTermo());
	}

}
