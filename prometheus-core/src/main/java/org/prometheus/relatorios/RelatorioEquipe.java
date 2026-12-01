package org.prometheus.relatorios;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.AppConfig;
import org.prometheus.EquipeIgnoradaException;
import org.prometheus.PrometheusException;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.enums.DistribuicaoProfissionalEnum;
import org.prometheus.enums.TipoAtendimentoEnum;
import org.prometheus.relatorios.equipe.AbaAjuste;
import org.prometheus.relatorios.equipe.AbaCalculoValorDevido;
import org.prometheus.relatorios.equipe.AbaCalculoValorDevidoMilheiros;
import org.prometheus.relatorios.equipe.AbaCalculoValorDevidoPerfil;
import org.prometheus.relatorios.equipe.AbaCalculosAcionamento;
import org.prometheus.relatorios.equipe.AbaCalculosAcionamentoPerfil;
import org.prometheus.relatorios.equipe.AbaCalculosAcionamentoUnisys;
import org.prometheus.relatorios.equipe.AbaCalculosG4;
import org.prometheus.relatorios.equipe.AbaCalculosSprint;
import org.prometheus.relatorios.equipe.AbaCalculosSprintPerfil;
import org.prometheus.relatorios.equipe.AbaEquipe;
import org.prometheus.relatorios.equipe.AbaPagamentos;
import org.prometheus.relatorios.equipe.AbaPagamentosPerfil;
import org.prometheus.relatorios.equipe.AbaServicosAcionamento;
import org.prometheus.relatorios.equipe.AbaServicosAcionamentoPerfil;
import org.prometheus.relatorios.equipe.AbaVigenciaMembros;
import org.prometheus.service.EquipeService;
import org.prometheus.service.FaturamentoService;
import org.prometheus.utils.Utils;
import org.prometheus.utils.XSSFSheetUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RelatorioEquipe extends Relatorio {

	private static final Logger LOG = LogManager.getLogger(RelatorioEquipe.class.getSimpleName());

	public static final String ABA_CALCULOS = "Memória de Cálculo";
	public static final String ABA_CALCULO_VALOR_DEVIDO = "Cálculo Valor Devido";
	public static final String ABA_PAGAMENTOS = "Pagamentos";
	public static final String ABA_SERVICOS = "Serviços";

	@Autowired
	private EquipeService equipeService;

	@Autowired
	private FaturamentoService service;

	/** Situação da geração de cada equipe, para o resumo final. */
	private static final String SITUACAO_OK = "OK";
	private static final String SITUACAO_SEM_FATURAMENTO = "SEM FATURAMENTO";
	private static final String SITUACAO_NAO_ENCONTRADA = "EQUIPE NAO ENCONTRADA";
	private static final String SITUACAO_IGNORADA = "IGNORADA (Milheiros não implementado)";

	private final Map<String, String> situacoes = new LinkedHashMap<String, String>();

	public static void main(String[] args) {

		java.util.logging.LogManager.getLogManager().reset();

		printVersion();

		(new File(PATH)).mkdirs();

		File file = (new File(PATH + File.separator + "consolidado.csv"));
		file.delete();

		try (FileWriter fw = new FileWriter(file, true)) {
			LOG.info(file.getAbsolutePath());
			fw.write("NU_CONTRATO;CO_CONTRATO;GRUPO;NU_EQUIPE;CO_EQUIPE;VALOR AJUSTE\n");
		} catch (IOException e) {
			LOG.error("Não foi possível criar " + file.getAbsolutePath(), e);
			System.exit(1);
		}

		String coEquipe = null;

		if (args != null && args.length > 0) {
			coEquipe = args[0];
		}

		boolean sucesso;
		try {
			RelatorioEquipe relatorio = AppConfig.getApplicationContext().getBean(RelatorioEquipe.class);
			sucesso = relatorio.gerarRelatorios(coEquipe);
		} catch (PrometheusException e) {
			System.out.println();
			System.out.println("ERRO: " + e.getMessage());
			System.out.println();
			sucesso = false;
		}

		System.exit(sucesso ? 0 : 1);
	}

	/**
	 * Gera as planilhas da equipe informada ou, se for null, das equipes listadas
	 * em contratos.txt e equipes.txt. Uma falha numa equipe não interrompe as
	 * demais.
	 *
	 * @return true se nenhuma equipe teve erro
	 */
	public boolean gerarRelatorios(String coEquipe) {

		situacoes.clear();

		if (coEquipe != null) {

			gerarRegistrando(coEquipe.trim());

		} else {

			File contratos = new File("contratos.txt");
			File equipes = new File("equipes.txt");

			if (!equipes.exists() && !contratos.exists()) {
				System.out.println();
				System.out.println("Erro! Nao foi encontrado o arquivo equipes.txt ou contratos.txt :(");
				System.out.println();
				return false;
			}

			if (contratos.exists()) {
				for (String coContrato : lerCodigos(contratos)) {
					try {
						for (EquipeDTO equipe : equipeService.findByContrato(coContrato)) {
							gerarRegistrando(equipe.getCoEquipe().trim());
						}
					} catch (RuntimeException e) {
						registrarErro("contrato " + coContrato, e);
					}
				}
			}

			if (equipes.exists()) {
				for (String codigo : lerCodigos(equipes)) {
					gerarRegistrando(codigo);
				}
			}
		}

		return imprimirResumo();
	}

	/** Lê os códigos de um arquivo, ignorando linhas vazias e comentadas com #. */
	private List<String> lerCodigos(File arquivo) {
		List<String> codigos = new ArrayList<String>();
		try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
			String linha;
			while ((linha = reader.readLine()) != null) {
				if (Utils.isNotEmpty(linha) && !linha.trim().startsWith("#")) {
					codigos.add(linha.trim());
				}
			}
		} catch (IOException e) {
			throw new PrometheusException("Erro ao ler " + arquivo.getAbsolutePath(), e);
		}
		return codigos;
	}

	private void gerarRegistrando(String coEquipe) {
		XSSFSheetUtils.zerarFalhasFormula();
		try {
			List<FaturamentoDTO> faturamentos = service.listar(coEquipe, null);

			if (Utils.isEmpty(faturamentos)) {
				situacoes.put(coEquipe, SITUACAO_SEM_FATURAMENTO);
				return;
			}

			String arquivo = gerar(coEquipe, faturamentos);

			if (arquivo == null) {
				situacoes.put(coEquipe, SITUACAO_NAO_ENCONTRADA);
				return;
			}

			int falhas = XSSFSheetUtils.zerarFalhasFormula();
			situacoes.put(coEquipe, falhas == 0 ? SITUACAO_OK
					: SITUACAO_OK + " (com " + falhas + " fórmula(s) inválida(s); ver WARN no log)");

		} catch (EquipeIgnoradaException e) {
			situacoes.put(coEquipe, SITUACAO_IGNORADA);
		} catch (Exception e) {
			registrarErro(coEquipe, e);
		}
	}

	private void registrarErro(String chave, Exception e) {
		LOG.error("Falha ao gerar " + chave, e);
		Throwable causa = e;
		while (causa.getCause() != null && causa.getCause() != causa) {
			causa = causa.getCause();
		}
		String detalhe = e.getMessage() + (causa != e ? " | causa: " + causa : "");
		situacoes.put(chave, "ERRO: " + detalhe);
	}

	/** @return true se não houve erro */
	private boolean imprimirResumo() {
		int ok = 0, semFaturamento = 0, ignoradas = 0, erros = 0, outros = 0;

		for (String situacao : situacoes.values()) {
			if (situacao.startsWith(SITUACAO_OK)) {
				ok++;
			} else if (situacao.equals(SITUACAO_SEM_FATURAMENTO)) {
				semFaturamento++;
			} else if (situacao.equals(SITUACAO_IGNORADA)) {
				ignoradas++;
			} else if (situacao.startsWith("ERRO")) {
				erros++;
			} else {
				outros++;
			}
		}

		System.out.println();
		System.out.println("----------------------------------------------------");
		System.out.println("RESUMO");
		System.out.println("----------------------------------------------------");
		for (Map.Entry<String, String> e : situacoes.entrySet()) {
			System.out.println(e.getKey() + ": " + e.getValue());
		}
		System.out.println("----------------------------------------------------");
		System.out.println(String.format("%d gerada(s), %d sem faturamento, %d ignorada(s), %d não encontrada(s), %d com erro", //
				ok, semFaturamento, ignoradas, outros, erros));
		System.out.println(erros == 0 ? "Encerrado! :)" : "Encerrado COM ERROS :(");

		return erros == 0;
	}

	public String gerar(String coEquipe) throws Exception {
		return gerar(coEquipe, (Date) null);
	}

	public String gerar(String coEquipe, Date dtFinalFatura) throws Exception {

		List<FaturamentoDTO> faturamentos = service.listar(coEquipe, dtFinalFatura);

		if (Utils.isNotEmpty(faturamentos)) {
			return gerar(coEquipe, faturamentos);
		}

		return null;
	}

	public String gerar(String coEquipe, List<FaturamentoDTO> faturamentos) throws Exception {

		EquipeDTO equipe = equipeService.findBy(coEquipe);

		if (Utils.isEmpty(equipe)) {
			LOG.info(String.format("A equipe informada %s não existe.", coEquipe));
			return null;
		}

		// Milheiros é um tipo de contratação ainda não implementado: a equipe é ignorada.
		if (equipe.isMilheiros()) {
			String msg = String.format("A equipe %s é do tipo Milheiros, ainda não implementado; equipe ignorada.",
					coEquipe);
			LOG.info(msg);
			throw new EquipeIgnoradaException(msg);
		}

		File file = createFile(equipe);

		LOG.info(file.getAbsolutePath());

		XSSFWorkbook wb = createWorkbook();

		wb.setForceFormulaRecalculation(true);

		LOG.info(equipe.getNuContrato() + " - " + equipe.getCoContrato() + //
				" - " + equipe.getNuEquipe() + " - " + equipe.getCoEquipe() + //
				" - " + equipe.getNoTipoGrupo() + //
				" - " + equipe.getIcTipoAtendimento());

		Map<Long, InsumosFaturamentoDTO> insumos = new LinkedHashMap<Long, InsumosFaturamentoDTO>();

		// Equipe
		AbaEquipe abaEquipe = AppConfig.getApplicationContext().getBean(AbaEquipe.class);
		abaEquipe.write(wb, coEquipe, faturamentos);

		// VIGENCIAS DOS MEMBROS
		// Nao vamos gerar para o MILHEIROS
		if (!equipe.isMilheiros()) {
			AbaVigenciaMembros abaVigencias = AppConfig.getApplicationContext().getBean(AbaVigenciaMembros.class);
			abaVigencias.write(wb, coEquipe, faturamentos);
		}

		// PAGAMENTOS
		XSSFCell cellValorPagamentos = null;

		if (DistribuicaoProfissionalEnum.PERFIL.SIGLA.equals(equipe.getIcDistribuiProfissional())) {

			AbaPagamentosPerfil abaPagamentos = AppConfig.getApplicationContext().getBean(AbaPagamentosPerfil.class);
			cellValorPagamentos = abaPagamentos.gerar(wb, coEquipe, insumos);

		}

		if (DistribuicaoProfissionalEnum.GLOBAL.SIGLA.equals(equipe.getIcDistribuiProfissional())) {

			AbaPagamentos abaPagamentos = AppConfig.getApplicationContext().getBean(AbaPagamentos.class);
			cellValorPagamentos = abaPagamentos.write(wb, coEquipe);

		}

		//
		// Cálculos
		//
		if (DistribuicaoProfissionalEnum.GLOBAL.SIGLA.equals(equipe.getIcDistribuiProfissional())) {

			if (TipoAtendimentoEnum.ACIONAMENTO.SIGLA.equals(equipe.getIcTipoAtendimento())) {

				boolean isTipoGrupoG4 = equipe.isGrupoG4();

				if (!isTipoGrupoG4) {
					AbaCalculosAcionamento calculos = AppConfig.getApplicationContext()
							.getBean(AbaCalculosAcionamento.class);
					insumos = calculos.write(wb, coEquipe, faturamentos);
				}

				if (isTipoGrupoG4) {
					AbaCalculosG4 calculos = AppConfig.getApplicationContext().getBean(AbaCalculosG4.class);
					calculos.write(wb, coEquipe, faturamentos, insumos);
				}

			}

			if (TipoAtendimentoEnum.SPRINT.SIGLA.equals(equipe.getIcTipoAtendimento())) {
				AbaCalculosSprint calculos = AppConfig.getApplicationContext().getBean(AbaCalculosSprint.class);
				insumos = calculos.gerar(wb, coEquipe, faturamentos);
			}

		}

		if (DistribuicaoProfissionalEnum.PERFIL.SIGLA.equals(equipe.getIcDistribuiProfissional())) {

			if (TipoAtendimentoEnum.ACIONAMENTO.SIGLA.equals(equipe.getIcTipoAtendimento())
					&& !equipe.isContratoUnisys()) {

				boolean isTipoGrupoG4 = equipe.isGrupoG4();

				if (!isTipoGrupoG4) {
					AbaCalculosAcionamentoPerfil calculos = AppConfig.getApplicationContext()
							.getBean(AbaCalculosAcionamentoPerfil.class);
					insumos = calculos.gerar(wb, coEquipe, faturamentos);
				}

				if (isTipoGrupoG4) {
					AbaCalculosG4 calculos = AppConfig.getApplicationContext().getBean(AbaCalculosG4.class);
					calculos.write(wb, coEquipe, faturamentos, insumos);
				}

			}

			if (TipoAtendimentoEnum.ACIONAMENTO.SIGLA.equals(equipe.getIcTipoAtendimento())
					&& equipe.isContratoUnisys()) {
				AbaCalculosAcionamentoUnisys calculos = AppConfig.getApplicationContext()
						.getBean(AbaCalculosAcionamentoUnisys.class);
				calculos.gerar(wb, coEquipe, faturamentos, insumos);
			}

			if (TipoAtendimentoEnum.SPRINT.SIGLA.equals(equipe.getIcTipoAtendimento())) {
				AbaCalculosSprintPerfil calculos = AppConfig.getApplicationContext()
						.getBean(AbaCalculosSprintPerfil.class);
				insumos = calculos.gerar(wb, coEquipe, faturamentos);
			}

		}

		//
		// Serviços (SOMENTE ACIONAMENTO)
		//
//		if (TipoAtendimentoEnum.ACIONAMENTO.SIGLA.equals(equipe.getIcTipoAtendimento())) {
//
//			if (DistribuicaoProfissionalEnum.GLOBAL.SIGLA.equals(equipe.getIcDistribuiProfissional())) {
//				AbaServicosAcionamento servicos = AppConfig.getApplicationContext()
//						.getBean(AbaServicosAcionamento.class);
//				servicos.write(wb, coEquipe, faturamentos);
//			}
//
//			if (DistribuicaoProfissionalEnum.PERFIL.SIGLA.equals(equipe.getIcDistribuiProfissional())) {
//				AbaServicosAcionamentoPerfil servicos = AppConfig.getApplicationContext()
//						.getBean(AbaServicosAcionamentoPerfil.class);
//				servicos.write(wb, coEquipe, faturamentos);
//			}
//
//		}

		XSSFCell cellValorDevido = null;

		//
		// Calculos Valor Devido
		//
		if (DistribuicaoProfissionalEnum.PERFIL.SIGLA.equals(equipe.getIcDistribuiProfissional())) {

			if (!equipe.isMilheiros()) {
				AbaCalculoValorDevidoPerfil abaCalculoValorDevido = AppConfig.getApplicationContext()
						.getBean(AbaCalculoValorDevidoPerfil.class);
				cellValorDevido = abaCalculoValorDevido.write(wb, coEquipe, faturamentos, insumos);
			}

			if (equipe.isMilheiros()) {
				AbaCalculoValorDevidoMilheiros abaCalculoValorDevido = AppConfig.getApplicationContext()
						.getBean(AbaCalculoValorDevidoMilheiros.class);
				cellValorDevido = abaCalculoValorDevido.write(wb, coEquipe, faturamentos, insumos);
			}

		}

		if (DistribuicaoProfissionalEnum.GLOBAL.SIGLA.equals(equipe.getIcDistribuiProfissional())) {
			AbaCalculoValorDevido abaCalculoValorDevido = AppConfig.getApplicationContext()
					.getBean(AbaCalculoValorDevido.class);
			cellValorDevido = abaCalculoValorDevido.write(wb, coEquipe, faturamentos, insumos);
		}

		// Ajuste
		AbaAjuste abaAjuste = AppConfig.getApplicationContext().getBean(AbaAjuste.class);
		abaAjuste.write(wb, equipe, cellValorDevido, cellValorPagamentos);

		try (FileOutputStream fos = new FileOutputStream(file)) {
			wb.write(fos);
		} finally {
			wb.close();
		}

		return file.getAbsolutePath();
	}

	private File createFile(EquipeDTO equipe) {
		(new File(PATH)).mkdirs();

		File file = new File(PATH + "/SIGCT_MemoriaCalculo_" + equipe.getCoEquipe() + ".xlsx");
		file.delete();
		return file;
	}

	private XSSFWorkbook createWorkbook() {

		XSSFWorkbook wb = new XSSFWorkbook();

		carregarFontes(wb);
		carregarEstilos(wb);

		return wb;
	}
}
