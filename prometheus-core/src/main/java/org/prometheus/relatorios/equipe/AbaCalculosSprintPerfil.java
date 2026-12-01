package org.prometheus.relatorios.equipe;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.prometheus.dto.AusenciaExtraFaturamentoDTO;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.VigenciaMembrosDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.indicador.Indicador;
import org.prometheus.service.AusenciaExtraFaturamentoService;
import org.prometheus.service.PrecosEquipeService;
import org.prometheus.service.VigenciaMembrosService;
import org.prometheus.utils.Utils;
import org.prometheus.utils.XSSFSheetUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Memória de cálculo do atendimento por SPRINT com distribuição por PERFIL. A
 * parte comum (sprints, indicadores, média, desempenho e FNS) está em
 * {@link AbaCalculosSprintBase}; aqui ficam as ausências/extras e as vigências
 * por perfil de cada fatura.
 */
@Component
public class AbaCalculosSprintPerfil extends AbaCalculosSprintBase {

	private static final int LAYOUT_COLUMNS_COUNT = 19;

	@Autowired
	private VigenciaMembrosService vigenciasMembrosService;

	@Autowired
	private PrecosEquipeService precoEquipeService;

	@Autowired
	private AusenciaExtraFaturamentoService ausenciExtraService;

	@Override
	protected int quantidadeColunas() {
		return LAYOUT_COLUMNS_COUNT;
	}

	@Override
	protected void configurarAba(XSSFSheet sheet) {
		setAllColumnsWidth(sheet, LAYOUT_COLUMNS_COUNT, DEFAULT_COLUMNS_WIDTH);
		setColumnWidth(sheet, 9, 5);
	}

	@Override
	protected void processarFaturamento(EquipeDTO equipe, FaturamentoDTO faturamento, XSSFRow rowReferencia,
			Map<Long, InsumosFaturamentoDTO> result) {

		List<VigenciaMembrosDTO> vigencias = vigenciasMembrosService.listar(faturamento.getNuFatura(),
				equipe.getNuEquipe());

		InsumosFaturamentoDTO insumo = new InsumosFaturamentoDTO();

		insumo.setNuFatura(faturamento.getNuFatura());
		insumo.setConsiderarFNS("S".equalsIgnoreCase(faturamento.getIcConsiderarFns()));
		insumo.setVigencias(vigencias);
		insumo.setNuEquipe(equipe.getNuEquipe());

		XSSFSheetUtils.addMergedRegion(context.getSheet(), rowReferencia, 0, quantidadeColunas() - 1,
				faturamento.getNuFatura() + " - " + faturamento.getDeFatura(), //
				CellStylesEnum.LIGHT_BLUE_ALIGN_CENTER_BOLD);

		/**
		 * Dias Trabalhados no Faturamento
		 */
		context.addEmptyRow();

		XSSFRow row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, 2, "Dias Trabalhados no Faturamento", //
				CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		row = context.nextRow();
		addCell(row, 0, "Data Início", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 1, "Data Final", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 2, "Quantidade", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		row = context.nextRow();
		addCell(row, 0, faturamento.getDtInicioFatura());
		addCell(row, 1, faturamento.getDtFinalFatura());
		XSSFCell cellQtDiasFaturamento = addCell(row, 2, faturamento.getQtDiasFaturamento(), CellStylesEnum.DECIMAL);

		context.nextRow();

		/**
		 * Ausencias e extras
		 */
		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, 8, "Ausências e extras", //
				CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		row = context.nextRow();
		addCell(row, 0, "Dt. Registro", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 1, 3, "Perfil Profissional",
				CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 4, "Preço", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 5, "Ausências", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 6, "Extras", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 7, "Vr. Ausências", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);
		addCell(row, 8, "Vr. Extras", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		List<AusenciaExtraFaturamentoDTO> ausenciasExtras = ausenciExtraService
				.listarAusenciasExtrasPerfil(equipe.getCoEquipe(), faturamento.getNuFatura());

		if (Utils.isEmpty(ausenciasExtras)) {
			row = context.nextRow();
			XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, 8, "Nenhum lançamento registrado.");
		}

		XSSFCell cellInicioVrAusencias = null;
		XSSFCell cellFinalVrAusencias = null;
		XSSFCell cellInicioVrExtras = null;
		XSSFCell cellFinalVrExtras = null;

		if (Utils.isNotEmpty(ausenciasExtras)) {
			for (AusenciaExtraFaturamentoDTO ausenciaExtra : ausenciasExtras) {
				row = context.nextRow();

				BigDecimal vrPrecoGrupo = precoEquipeService.getVrPrecoGrupo(equipe.getNuEquipe(),
						faturamento.getNuFatura(), ausenciaExtra.getNuPerfil());

				addCell(row, 0, ausenciaExtra.getDhInclusaoInformacao());
				XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 1, 3, ausenciaExtra.getDePerfil());
				XSSFCell cellVrPrecoGrupo = addCell(row, 4, vrPrecoGrupo);
				XSSFCell cellQtDiaAusencia = addCell(row, 5, ausenciaExtra.getQtDiaAusencia());
				XSSFCell cellQtDiaServicoExtra = addCell(row, 6, ausenciaExtra.getQtDiaServicoExtra());

				// Vr. = (dias / dias da fatura) * preço, como fórmula (igual ao acionamento por perfil)
				if (!BigDecimal.ZERO.equals(ausenciaExtra.getQtDiaAusencia()) && vrPrecoGrupo != null) {
					cellFinalVrAusencias = addCell(row, 7, Indicador.NAO_APURADO);
					setCellFormula(cellFinalVrAusencias, String.format("(%s/%s)*%s", //
							cellQtDiaAusencia.getReference(), cellQtDiasFaturamento.getReference(),
							cellVrPrecoGrupo.getReference()), CellStylesEnum.DECIMAL);
					if (cellInicioVrAusencias == null) {
						cellInicioVrAusencias = cellFinalVrAusencias;
					}
				}

				if (!BigDecimal.ZERO.equals(ausenciaExtra.getQtDiaServicoExtra()) && vrPrecoGrupo != null) {
					cellFinalVrExtras = addCell(row, 8, Indicador.NAO_APURADO);
					setCellFormula(cellFinalVrExtras, String.format("(%s/%s)*%s", //
							cellQtDiaServicoExtra.getReference(), cellQtDiasFaturamento.getReference(),
							cellVrPrecoGrupo.getReference()), CellStylesEnum.DECIMAL);
					if (cellInicioVrExtras == null) {
						cellInicioVrExtras = cellFinalVrExtras;
					}
				}
			}
		}

		int ultimaLinhaAusencias = context.getRownum();

		int posColVigencias = 10;
		context.setRownum(rowReferencia.getRowNum() + 2);

		row = context.nextRow();

		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, posColVigencias, quantidadeColunas() - 1,
				"Vigência dos Membros", //
				CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		if (Utils.isNotEmpty(vigencias)) {

			int pos = posColVigencias;

			row = context.nextRow();
			XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos++, pos, "Perfil",
					CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			pos++;
			addCell(row, pos++, "Dt. Início", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			addCell(row, pos++, "Dt. Final", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			addCell(row, pos++, "Qt. Membros", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			addCell(row, pos++, "Qt. Dias Trab.", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			addCell(row, pos++, "Preço", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			addCell(row, pos++, "Qt. Efetiva", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			addCell(row, pos++, "Valor Membro", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);

			XSSFCell cellInicioVigencias = null;
			XSSFCell cellFinalVigencias = null;
			XSSFCell cellVrPrecoPerfil = null;
			XSSFCell cellInicioVrPrevisto = null;
			XSSFCell cellFinalVrPrevisto = null;

			for (VigenciaMembrosDTO vigencia : vigencias) {

				pos = posColVigencias;

				row = context.nextRow();

				XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos++, pos, vigencia.getDePerfil());
				pos++;
				addCell(row, pos++, vigencia.getDtInicioVigenciaMembros());
				addCell(row, pos++, vigencia.getDtFinalVigenciaMembros());
				addCell(row, pos++, vigencia.getQtMembrosEquipe());
				addCell(row, pos++, vigencia.getQtDiasTrabalhados(), CellStylesEnum.DECIMAL);

				BigDecimal vrPrecoPerfil = precoEquipeService.getVrPrecoGrupo(equipe.getNuEquipe(), //
						faturamento.getNuFatura(), vigencia.getNuPerfil());

				cellVrPrecoPerfil = addCell(row, pos++, vrPrecoPerfil, CellStylesEnum.DECIMAL);

				if (cellInicioVigencias == null) {
					cellInicioVigencias = addCell(row, pos++, vigencia.getQtEfetiva(), CellStylesEnum.DECIMAL5);
					cellInicioVrPrevisto = setCellFormula(context.getSheet(), row, String.format("%s*%s", //
							cellInicioVigencias.getReference(), cellVrPrecoPerfil.getReference()), pos++,
							CellStylesEnum.DECIMAL);
					cellFinalVrPrevisto = cellInicioVrPrevisto;
				} else {
					cellFinalVigencias = addCell(row, pos++, vigencia.getQtEfetiva(), CellStylesEnum.DECIMAL5);
					cellFinalVrPrevisto = setCellFormula(context.getSheet(), row, String.format("%s*%s", //
							cellFinalVigencias.getReference(), cellVrPrecoPerfil.getReference()), pos++,
							CellStylesEnum.DECIMAL);
				}

				insumo.addQtEfetivaPerfil(vigencia.getNuPerfil(), vigencia.getDtInicioVigenciaMembros(),
						vigencia.getQtEfetiva());
				insumo.addVrPrecoPerfil(vigencia.getNuPerfil(), vigencia.getDtInicioVigenciaMembros(), vrPrecoPerfil);

				AusenciaExtraFaturamentoDTO ausenciaExtra = ausenciExtraService.findBy(vigencia.getNuEquipe(),
						faturamento.getNuFatura(), vigencia.getNuPerfil());

				if (ausenciaExtra == null) {
					insumo.addQtDiasExtraPerfil(vigencia.getNuPerfil(), BigDecimal.ZERO);
					insumo.addQtDiasAusenciaPerfil(vigencia.getNuPerfil(), BigDecimal.ZERO);
				} else {
					insumo.addQtDiasExtraPerfil(vigencia.getNuPerfil(), ausenciaExtra.getQtDiaServicoExtra());
					insumo.addQtDiasAusenciaPerfil(vigencia.getNuPerfil(), ausenciaExtra.getQtDiaAusencia());
				}

			} // vigencias

			if (cellFinalVigencias == null) {
				cellFinalVigencias = cellInicioVigencias;
			}

			row = context.nextRow();

			addCell(row, pos - 2, "Valor Membros", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			XSSFCell cellVrMembros = addCell(row, pos - 1, BigDecimal.ZERO, CellStylesEnum.DECIMAL);
			if (cellInicioVrPrevisto != null && cellFinalVrPrevisto != null) {
				setCellFormula(cellVrMembros, String.format("sum(%s:%s)", //
						cellInicioVrPrevisto.getReference(), cellFinalVrPrevisto.getReference()), //
						CellStylesEnum.DECIMAL);
			}

			row = context.nextRow();

			addCell(row, pos - 2, "APEC", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			XSSFCell cellVrExtras = addCell(row, pos - 1, BigDecimal.ZERO, CellStylesEnum.DECIMAL);
			if (cellInicioVrExtras != null && cellFinalVrExtras != null) {
				setCellFormula(cellVrExtras, String.format("sum(%s:%s)", //
						cellInicioVrExtras.getReference(), cellFinalVrExtras.getReference()), //
						CellStylesEnum.DECIMAL);
			} else {
				addCell(row, pos - 1, BigDecimal.ZERO);
			}

			row = context.nextRow();

			addCell(row, pos - 2, "DPEC", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			XSSFCell cellVrAusencias = addCell(row, pos - 1, BigDecimal.ZERO, CellStylesEnum.DECIMAL);
			if (cellInicioVrAusencias != null && cellFinalVrAusencias != null) {
				setCellFormula(cellVrAusencias, String.format("sum(%s:%s)", //
						cellInicioVrAusencias.getReference(), cellFinalVrAusencias.getReference()), //
						CellStylesEnum.DECIMAL);
			} else {
				addCell(row, pos - 1, BigDecimal.ZERO);
			}

			row = context.nextRow();

			addCell(row, pos - 2, "Valor Previsto", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
			setCellFormula(context.getSheet(), row, String.format("(%s+%s)-%s", //
					cellVrMembros.getReference(), cellVrExtras.getReference(), cellVrAusencias.getReference()), pos - 1, //
					CellStylesEnum.DECIMAL);

		}

		if (ultimaLinhaAusencias > context.getRownum()) {
			context.setRownum(ultimaLinhaAusencias);
		}

		context.addEmptyRow();

		result.put(faturamento.getNuFatura(), insumo);
	}
}
