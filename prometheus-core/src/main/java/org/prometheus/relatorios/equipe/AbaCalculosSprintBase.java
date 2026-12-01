package org.prometheus.relatorios.equipe;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.CicloTrabalhoDTO;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.SolicitacaoDTO;
import org.prometheus.dto.VigenciaMembrosSprintDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.indicador.Indicador;
import org.prometheus.indicador.IndicadorSprintFactory;
import org.prometheus.relatorios.Relatorio;
import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.relatorios.RelatorioEquipe;
import org.prometheus.service.CicloTrabalhoService;
import org.prometheus.service.EquipeService;
import org.prometheus.service.FaixaIndicadorService;
import org.prometheus.service.IndicadorService;
import org.prometheus.service.SolicitacaoService;
import org.prometheus.service.VigenciaMembrosSprintService;
import org.prometheus.utils.DateUtil;
import org.prometheus.utils.Utils;
import org.prometheus.utils.XSSFSheetUtils;
import org.prometheus.utils.XSSFUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Estrutura comum da aba "Memória de Cálculo" do atendimento por SPRINT, para
 * as distribuições GLOBAL e PERFIL.
 * <p>
 * Para cada fatura, a subclasse escreve a parte do faturamento (vigências,
 * dias, ausências/extras) e devolve os insumos do valor devido. Esta classe
 * escreve as sprints da fatura, apura os indicadores do contrato pelo
 * {@link IndicadorSprintFactory} (média das sprints na fatura), a média das
 * últimas N faturas, o desempenho ponderado pelos pesos e o FNS conforme as
 * faixas da aba Equipe.
 */
public abstract class AbaCalculosSprintBase extends Relatorio {

	private static final Logger LOG = LogManager.getLogger(AbaCalculosSprintBase.class.getSimpleName());

	protected RelatorioContext context;

	@Autowired
	protected EquipeService equipeService;

	@Autowired
	private SolicitacaoService solicitacaoService;

	@Autowired
	private VigenciaMembrosSprintService vigenciasMembrosSprintService;

	@Autowired
	private CicloTrabalhoService cicloTrabalhoService;

	@Autowired
	private FaixaIndicadorService faixaIndicadorService;

	@Autowired
	private IndicadorService indicadorService;

	@Autowired
	private IndicadorSprintFactory indicadorSprintFactory;

	/** Faturas já apuradas desta equipe, em ordem, para a média dos indicadores. */
	private final List<FaturamentoDTO> faturamentos = new ArrayList<FaturamentoDTO>();

	/** Quantidade de colunas do layout da aba. */
	protected abstract int quantidadeColunas();

	/** Larguras das colunas e demais ajustes visuais da aba. */
	protected abstract void configurarAba(XSSFSheet sheet);

	/** Se a fatura deve aparecer na aba (por padrão, todas). */
	protected boolean deveProcessar(EquipeDTO equipe, FaturamentoDTO faturamento) {
		return true;
	}

	/**
	 * Escreve a parte do faturamento a partir de {@code rowReferencia} (título da
	 * fatura) e coloca em {@code result} os insumos da fatura.
	 */
	protected abstract void processarFaturamento(EquipeDTO equipe, FaturamentoDTO faturamento,
			XSSFRow rowReferencia, Map<Long, InsumosFaturamentoDTO> result);

	public Map<Long, InsumosFaturamentoDTO> gerar(XSSFWorkbook wb, String coEquipe, List<FaturamentoDTO> faturamentos)
			throws IOException {

		Map<Long, InsumosFaturamentoDTO> result = new LinkedHashMap<Long, InsumosFaturamentoDTO>();

		// O componente é singleton: sem limpar, a média móvel dos indicadores usaria
		// faturas de equipes geradas antes na mesma execução.
		this.faturamentos.clear();

		EquipeDTO equipe = equipeService.findBy(coEquipe);

		XSSFSheet sheet = wb.createSheet(RelatorioEquipe.ABA_CALCULOS);

		this.context = new RelatorioContext(equipe, wb, sheet);

		carregarFontes(wb);
		carregarEstilos(wb);

		sheet.setZoom(90);
		sheet.setDisplayGridlines(false);

		configurarAba(sheet);

		// Indicadores do contrato: consultados uma vez por equipe, só se alguma fatura considera FNS
		List<IndicadorContratoDTO> indicadores = new ArrayList<IndicadorContratoDTO>();
		for (FaturamentoDTO faturamento : faturamentos) {
			if ("S".equalsIgnoreCase(faturamento.getIcConsiderarFns())) {
				indicadores = indicadorService.listarIndicadores(equipe.getCoEquipe(), false);
				break;
			}
		}

		// faturamentos
		for (FaturamentoDTO faturamento : faturamentos) {

			if (!deveProcessar(equipe, faturamento)) {
				continue;
			}

			LOG.info(equipe.getNuContrato() + " - " + equipe.getCoContrato() + //
					" - " + equipe.getNuEquipe() + " - " + equipe.getCoEquipe() + //
					" - " + equipe.getNoTipoGrupo() + //
					" - Fatura: " + faturamento.getNuFatura() + //
					" (" + faturamento.getDtFinalFatura() + ")");

			context.setFaturamento(faturamento);

			XSSFRow rowReferencia = context.nextRow();

			processarFaturamento(equipe, faturamento, rowReferencia, result);

			processarIndicadoresFaturamento(equipe, faturamento, result, indicadores);

		}

		return result;
	}

	private void processarIndicadoresFaturamento(EquipeDTO equipe, FaturamentoDTO faturamento,
			Map<Long, InsumosFaturamentoDTO> result, List<IndicadorContratoDTO> indicadores) {

		if (!"S".equalsIgnoreCase(faturamento.getIcConsiderarFns())) {
			XSSFRow row = context.nextRow();
			XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, 5,
					"Indicadores configurados para serem aplicados somente a partir de "
							+ DateUtil.format(faturamento.getDtConsiderarFns()),
					CellStylesEnum.NOTA_BOLD);
		}

		if ("S".equalsIgnoreCase(faturamento.getIcConsiderarFns())) {

			XSSFRow row = context.nextRow();

			int rowNum = row.getRowNum();

			XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, 3, //
					"Indicadores Apurados", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

			for (IndicadorContratoDTO indicador : indicadores) {
				row = context.nextRow();
				XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, 2, indicador.getDescricao());
				XSSFCell vrIndicador = XSSFSheetUtils.addCell(row, 3, Indicador.NAO_APURADO,
						CellStylesEnum.NORMAL_ALIGN_CENTER);
				faturamento.addIndicador(indicador.getSgTipoIndicador(), vrIndicador);
			}

			context.addEmptyRow();

			processarCiclosTrabalho(equipe, faturamento, indicadores);

			processarMediaIndicadores(equipe, faturamento, result, indicadores, rowNum);
		}

		context.addEmptyRow();
	}

	private void processarMediaIndicadores(EquipeDTO equipe, FaturamentoDTO faturamento,
			Map<Long, InsumosFaturamentoDTO> result, List<IndicadorContratoDTO> indicadores, int rowNum) {

		IndicadorContratoDTO indicadorFNS = indicadorService.getIndicadorFNS(equipe.getCoEquipe());

		int fromIndex = 0;
		int toIndex = this.faturamentos.size();

		if (this.faturamentos.size() > indicadorFNS.getQtFaturamento()) {
			fromIndex = (this.faturamentos.size() - indicadorFNS.getQtFaturamento());
		}

		XSSFRow row = context.getRow(rowNum++);

		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 5, 10, //
				"Média dos Indicadores (" + indicadorFNS.getQtFaturamento() + " meses)", //
				CellStylesEnum.ORANGE_ALIGN_CENTER_BOLD);

		XSSFSheetUtils.addCell(row, 12, "Desempenho", CellStylesEnum.GREEN_ALIGN_CENTER_BOLD);
		XSSFCell cellVrDesempenho = XSSFSheetUtils.addCell(row, 13, Indicador.NAO_APURADO,
				CellStylesEnum.NORMAL_ALIGN_CENTER);

		row = context.getRow(rowNum++);

		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 5, 7, //
				"Indicador", CellStylesEnum.WHITE_SMOKE_ALIGN_CENTER_BOLD);

		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 8, 9, //
				"Peso", CellStylesEnum.WHITE_SMOKE_ALIGN_CENTER_BOLD);

		XSSFSheetUtils.addCell(row, 10, "Valor", CellStylesEnum.WHITE_SMOKE_ALIGN_CENTER_BOLD);

		XSSFSheetUtils.addCell(row, 12, "FNS", CellStylesEnum.GREEN_ALIGN_CENTER_BOLD);
		XSSFCell cellVrFNS = XSSFSheetUtils.addCell(row, 13, Indicador.NAO_APURADO, CellStylesEnum.NORMAL_ALIGN_CENTER);

		StringBuilder formulaDesempenho = new StringBuilder();
		StringBuilder pesos = new StringBuilder();

		for (IndicadorContratoDTO indicador : indicadores) {

			row = context.getRow(rowNum++);

			XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 5, 7, indicador.getDescricao());

			XSSFCell cellVrPesoIndicador = XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 8, 9, //
					indicador.getVrPesoTipoIndicador(), CellStylesEnum.DECIMAL);

			XSSFCell cellVrIndicador = XSSFSheetUtils.addCell(row, 10, Indicador.NAO_APURADO,
					CellStylesEnum.NORMAL_ALIGN_CENTER);

			StringBuilder formula = new StringBuilder();

			for (FaturamentoDTO fa : this.faturamentos.subList(fromIndex, toIndex)) {
				if (XSSFUtils.isApurado(fa.getVrIndicador(indicador.getSgTipoIndicador()))) {
					formula.append(String.format(",%s", //
							fa.getVrIndicador(indicador.getSgTipoIndicador()).getReference()));
				}
			}

			if (Utils.isNotEmpty(formula.toString())) {

				pesos.append("," + cellVrPesoIndicador.getReference());

				cellVrIndicador.setCellFormula(String.format("average(%s)", //
						formula.toString().substring(1)));

				XSSFSheetUtils.setCellStyle(cellVrIndicador, CellStylesEnum.DECIMAL5);

				formulaDesempenho.append(String.format(",%s*%s", //
						cellVrIndicador.getReference(), cellVrPesoIndicador.getReference()));
			}
		}

		if (Utils.isNotEmpty(formulaDesempenho.toString())) {
			cellVrDesempenho.setCellFormula(String.format("sum(%s)/sum(%s)", //
					formulaDesempenho.toString().substring(1), //
					pesos.toString().substring(1)));
			XSSFSheetUtils.setCellStyle(cellVrDesempenho, CellStylesEnum.DECIMAL5);
		}

		setCellFormulaValorFNS(cellVrDesempenho, cellVrFNS);

		result.get(faturamento.getNuFatura()).setVrFns(cellVrFNS);
	}

	private void setCellFormulaValorFNS(XSSFCell cellVrDesempenho, XSSFCell cellVrFNS) {

		int qtFaixas = faixaIndicadorService.listar(context.getEquipe().getNuEquipe()).size();

		// essa posição fixa é o número da primeira linha das faixas
		// da seção "Valores Faixas Indicador" na aba equipe
		int pos = 15;

		if (!"N/A".equalsIgnoreCase(cellVrDesempenho.toString())) {

			StringBuilder formula = new StringBuilder();

			for (int i = 1; i <= qtFaixas; i++) {
				formula.append(String.format("+if(and(trunc(%s,2)>=Equipe!H%s,trunc(%s,2)<=Equipe!I%s),Equipe!J%s)", //
						cellVrDesempenho.getReference(), pos + i, //
						cellVrDesempenho.getReference(), pos + i, //
						pos + i));
			}

			setCellFormula(cellVrFNS, formula.toString().substring(1), CellStylesEnum.DECIMAL);
		}
	}

	private void processarCiclosTrabalho(EquipeDTO equipe, FaturamentoDTO faturamento,
			List<IndicadorContratoDTO> indicadores) {

		context.addEmptyRow();

		List<CicloTrabalhoDTO> ciclos = cicloTrabalhoService.listar(faturamento.getNuFatura(), equipe.getNuEquipe());

		if (Utils.isEmpty(ciclos)) {

			XSSFRow row = context.nextRow();
			XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, quantidadeColunas() - 1, //
					"Se não houver Sprint no período ou se os indicadores não estiverem configurados, o FNS não será apurado.", //
					CellStylesEnum.NOTA_BOLD);
		}

		if (Utils.isNotEmpty(ciclos)) {

			for (CicloTrabalhoDTO ciclo : ciclos) {

				if ("S".equalsIgnoreCase(faturamento.getIcConsiderarFns())) {
					processarCiclo(equipe, faturamento, ciclo, indicadores);
				}

				faturamento.getCiclosTrabalho().add(ciclo);
			}
		}

		apurarIndicadores(faturamento, indicadores);

		context.addEmptyRow();
	}

	/** Dados, vigências e solicitações de uma sprint, e os indicadores dela. */
	private void processarCiclo(EquipeDTO equipe, FaturamentoDTO faturamento, CicloTrabalhoDTO ciclo,
			List<IndicadorContratoDTO> indicadores) {

		LOG.info(String.format("%s - %s - %s - %s - Fatura: %s - %s Ciclo: %s - Dt. Alvo: %s", //
				equipe.getNuContrato(), equipe.getCoContrato(), //
				equipe.getNuEquipe() + " - " + equipe.getCoEquipe(), //
				equipe.getNoTipoGrupo(), faturamento.getNuFatura(), //
				faturamento.getDeFatura(), ciclo.getNuCicloTrabalho(), //
				ciclo.getDtAlvoCicloTrabalho()));

		context.setCiclo(ciclo);

		XSSFRow row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, quantidadeColunas() - 1, //
				ciclo.getNoCicloTrabalho(), CellStylesEnum.WHITE_SMOKE_ALIGN_CENTER_BOLD);

		int rowInicioDados = context.getRownum();

		context.addEmptyRow();

		/**
		 * DADOS DA SPRINT
		 */
		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 0, 1, //
				"Dados da Sprint", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		row = context.nextRow();
		XSSFSheetUtils.addCell(row, 0, "Data Início");
		XSSFSheetUtils.addCell(row, 1, ciclo.getDtInicioCicloTrabalho());

		row = context.nextRow();
		XSSFSheetUtils.addCell(row, 0, "Data Alvo");
		XSSFSheetUtils.addCell(row, 1, ciclo.getDtAlvoCicloTrabalho());

		row = context.nextRow();
		XSSFSheetUtils.addCell(row, 0, "Data Final");
		XSSFSheetUtils.addCell(row, 1, ciclo.getDtFinalCicloTrabalho());

		row = context.nextRow();
		XSSFSheetUtils.addCell(row, 0, "Tamanho");
		XSSFCell cellTamanho = XSSFSheetUtils.addCell(row, 1, BigDecimal.ZERO);

		row = context.nextRow();
		XSSFSheetUtils.addCell(row, 0, "Falha Caixa");
		XSSFSheetUtils.addCell(row, 1, ciclo.getCoFalhaCicloTrabalho(), CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);

		row = context.nextRow();
		XSSFSheetUtils.addCell(row, 0, "Qt. Membros");
		XSSFCell cellQtMembrosCiclo = XSSFSheetUtils.addCell(row, 1, BigDecimal.ZERO);

		row = context.nextRow();
		XSSFSheetUtils.addCell(row, 0, "Qt. Dias Sprint.");
		XSSFSheetUtils.addCell(row, 1, ciclo.getQtDiasSprint());

		context.addEmptyRow();

		int rowFimDadosSprint = context.getRownum();

		context.setRownum(rowInicioDados + 1);

		/**
		 * VIGENCIA DE MEMBROS DA SPRINT
		 */
		row = context.nextRow();

		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, 3, 7, //
				"Vigência dos membros da Sprint", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		int pos = 3;
		row = context.nextRow();
		XSSFSheetUtils.addCell(row, pos++, "Início", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addCell(row, pos++, "Fim", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addCell(row, pos++, "Qt. Membros", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addCell(row, pos++, "Qt. Trabalhados", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addCell(row, pos++, "Qt. Efetiva", CellStylesEnum.NORMAL_ALIGN_CENTER_BOLD);

		List<VigenciaMembrosSprintDTO> vigenciaMembrosSprint = vigenciasMembrosSprintService
				.listar(faturamento.getNuFatura(), equipe.getNuEquipe(), ciclo.getNuCicloTrabalho());

		XSSFCell primeiraVigencia = null;
		XSSFCell ultimaVigencia = null;

		for (VigenciaMembrosSprintDTO d : vigenciaMembrosSprint) {

			pos = 3;

			row = context.nextRow();

			XSSFSheetUtils.addCell(row, pos++, d.getDtInicioVigenciaMembros());
			XSSFSheetUtils.addCell(row, pos++, d.getDtFinalVigenciaMembros());
			XSSFSheetUtils.addCell(row, pos++, d.getQtMembrosEquipe());
			XSSFSheetUtils.addCell(row, pos++, d.getQtDiasTrab());

			ultimaVigencia = XSSFSheetUtils.addCell(row, pos++, d.getQtEfetiva(), CellStylesEnum.DECIMAL5);
			if (primeiraVigencia == null) {
				primeiraVigencia = ultimaVigencia;
			}
		}

		row = context.nextRow();

		if (primeiraVigencia != null) {
			XSSFSheetUtils.setCellFormula(cellQtMembrosCiclo, //
					String.format("sum(%s:%s)", primeiraVigencia.getReference(), ultimaVigencia.getReference()), //
					CellStylesEnum.DECIMAL);
		}

		/**
		 * SOLICITACOES (abaixo dos dados da sprint e das vigências, o que terminar depois)
		 */
		if (context.getRownum() < rowFimDadosSprint) {
			context.setRownum(rowFimDadosSprint);
		} else {
			context.addEmptyRow();
		}

		row = context.nextRow();

		pos = 0;

		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 4, //
				"Solicitações", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		List<SolicitacaoDTO> solicitacoes = solicitacaoService.listar(equipe.getNuEquipe(),
				ciclo.getNuCicloTrabalho());

		row = context.nextRow();

		XSSFSheetUtils.addCell(row, pos++, "Código", CellStylesEnum.WHITE_SMOKE_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos++, pos + 1, "Tipo de Serviço",
				CellStylesEnum.WHITE_SMOKE_ALIGN_CENTER_BOLD);
		XSSFSheetUtils.addCell(row, pos + 2, "Tamanho", CellStylesEnum.WHITE_SMOKE_ALIGN_CENTER_BOLD);

		XSSFCell primeiraSolicitacao = null;
		XSSFCell ultimaSolicitacao = null;

		for (SolicitacaoDTO s : solicitacoes) {
			pos = 0;
			row = context.nextRow();
			XSSFSheetUtils.addCell(row, pos++, s.getCoSolicitacao(), CellStylesEnum.NORMAL_ALIGN_CENTER);
			XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos++, pos + 1, s.getNoTipoServico(),
					CellStylesEnum.NORMAL_ALIGN_LEFT);

			ultimaSolicitacao = XSSFSheetUtils.addCell(row, pos + 2, s.getNuTamanhoServico(), CellStylesEnum.DECIMAL);
			if (primeiraSolicitacao == null) {
				primeiraSolicitacao = ultimaSolicitacao;
			}
		}

		if (primeiraSolicitacao != null) {
			XSSFSheetUtils.setCellFormula(cellTamanho, //
					String.format("sum(%s:%s)", primeiraSolicitacao.getReference(), ultimaSolicitacao.getReference()), //
					CellStylesEnum.DECIMAL);
		}

		int rowFinalDados = context.getRownum();

		/**
		 * INDICADORES DA SPRINT
		 */
		context.setRownum(rowInicioDados + 1);

		row = context.nextRow();

		pos = 10;

		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 2, //
				"INDICADORES DA SPRINT", CellStylesEnum.LIGHT_GREY_ALIGN_CENTER_BOLD);

		for (IndicadorContratoDTO indicador : indicadores) {
			Indicador indicadorImpl = indicadorSprintFactory.get(indicador, context);
			XSSFCell vrIndicador = indicadorImpl.calcular();
			ciclo.addIndicador(indicador.getSgTipoIndicador(), vrIndicador);
			row = context.nextRow();
		}

		if (rowFinalDados > context.getRownum()) {
			context.setRownum(rowFinalDados + 1);
		}

		context.addEmptyRow();
	}

	/** Valor do indicador na fatura = média das sprints apuradas da fatura. */
	private void apurarIndicadores(FaturamentoDTO faturamento, List<IndicadorContratoDTO> indicadores) {

		for (IndicadorContratoDTO indicador : indicadores) {

			StringBuilder formula = new StringBuilder();

			XSSFCell vrIndicador = faturamento.getVrIndicador(indicador.getSgTipoIndicador());

			int qtCiclos = 0;

			for (CicloTrabalhoDTO ciclo : faturamento.getCiclosTrabalho()) {

				XSSFCell vrIndicadorCiclo = ciclo.getVrIndicador(indicador.getSgTipoIndicador());

				if (XSSFUtils.isApurado(vrIndicadorCiclo)) {
					formula.append("+" + vrIndicadorCiclo.getReference());
					qtCiclos++;
				}
			}

			if (Utils.isNotEmpty(formula.toString())) {

				XSSFSheetUtils.setCellStyle(vrIndicador, CellStylesEnum.DECIMAL5);

				if (qtCiclos == 1) {
					vrIndicador.setCellFormula(formula.toString().substring(1));
				} else {
					vrIndicador.setCellFormula("(" + formula.toString().substring(1) + ")/" + qtCiclos);
				}
			}
		}

		// GUARDAR EM ORDEM PARA PROCESSAR AS MEDIAS DOS INDICADORES
		this.faturamentos.add(faturamento);
	}
}
