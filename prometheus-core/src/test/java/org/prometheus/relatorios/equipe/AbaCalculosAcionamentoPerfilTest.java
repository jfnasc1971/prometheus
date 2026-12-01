package org.prometheus.relatorios.equipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.prometheus.relatorios.PlanilhaDeTeste.numero;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.prometheus.dto.AusenciaExtraFaturamentoDTO;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaixaIndicadorDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.dto.VigenciaMembrosDTO;
import org.prometheus.indicador.Indicador;
import org.prometheus.indicador.IndicadorFactory;
import org.prometheus.relatorios.PlanilhaDeTeste;
import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.relatorios.RelatorioEquipe;
import org.prometheus.service.AusenciaExtraFaturamentoService;
import org.prometheus.service.EquipeService;
import org.prometheus.service.FaixaIndicadorService;
import org.prometheus.service.IndicadorService;
import org.prometheus.service.PrecosEquipeService;
import org.prometheus.service.VigenciaMembrosService;
import org.springframework.test.util.ReflectionTestUtils;

/** Aba "Memória de Cálculo" do acionamento por PERFIL. */
@ExtendWith(MockitoExtension.class)
class AbaCalculosAcionamentoPerfilTest {

	private static final double DELTA = 1e-6;

	@Mock
	private VigenciaMembrosService vigenciasService;
	@Mock
	private EquipeService equipeService;
	@Mock
	private FaixaIndicadorService faixaService;
	@Mock
	private PrecosEquipeService precoService;
	@Mock
	private IndicadorService indicadorService;
	@Mock
	private IndicadorFactory indicadorFactory;
	@Mock
	private AusenciaExtraFaturamentoService ausenciaExtraService;

	private AbaCalculosAcionamentoPerfil aba;

	@BeforeEach
	void setUp() {
		aba = new AbaCalculosAcionamentoPerfil();
		ReflectionTestUtils.setField(aba, "vigenciasMembrosService", vigenciasService);
		ReflectionTestUtils.setField(aba, "equipeService", equipeService);
		ReflectionTestUtils.setField(aba, "faixaIndicadorService", faixaService);
		ReflectionTestUtils.setField(aba, "precoEquipeService", precoService);
		ReflectionTestUtils.setField(aba, "indicadorService", indicadorService);
		ReflectionTestUtils.setField(aba, "indicadorFactory", indicadorFactory);
		ReflectionTestUtils.setField(aba, "ausenciExtraService", ausenciaExtraService);

		EquipeDTO equipe = new EquipeDTO();
		equipe.setNuEquipe(10L);
		equipe.setCoEquipe("EQ");
		equipe.setNoTipoGrupo("Equipes de Grupo 01");
		lenient().when(equipeService.findBy(anyString())).thenReturn(equipe);
		lenient().when(precoService.getVrPrecoGrupo(anyLong(), anyLong(), anyLong()))
				.thenReturn(new BigDecimal("1000"));
	}

	private static FaturamentoDTO fatura(long nu, String considerarFns) {
		FaturamentoDTO f = new FaturamentoDTO();
		f.setNuFatura(nu);
		f.setDeFatura("Fatura " + nu);
		f.setDtInicioFatura(new Date(0));
		f.setDtFinalFatura(new Date(0));
		f.setDtConsiderarFns(new Date(0));
		f.setQtDiasFaturamento(new BigDecimal("20"));
		f.setIcConsiderarFns(considerarFns);
		return f;
	}

	private static AusenciaExtraFaturamentoDTO lancamento(String ausencias, String extras) {
		AusenciaExtraFaturamentoDTO a = new AusenciaExtraFaturamentoDTO();
		a.setDhInclusaoInformacao(new Date(0));
		a.setNuPerfil(1L);
		a.setDePerfil("Perfil 1");
		a.setQtDiaAusencia(new BigDecimal(ausencias));
		a.setQtDiaServicoExtra(new BigDecimal(extras));
		return a;
	}

	/** Valor à direita do rótulo (ex.: "DPEC") na aba de cálculos. */
	private static XSSFCell valorDoRotulo(XSSFSheet sheet, String rotulo) {
		for (int r = 0; r <= sheet.getLastRowNum(); r++) {
			XSSFRow row = sheet.getRow(r);
			if (row == null) {
				continue;
			}
			for (int c = 0; c < row.getLastCellNum(); c++) {
				XSSFCell cell = row.getCell(c);
				if (cell != null && cell.getCellType() == CellType.STRING
						&& rotulo.equals(cell.getStringCellValue())) {
					return row.getCell(c + 1);
				}
			}
		}
		throw new AssertionError("Rótulo não encontrado: " + rotulo);
	}

	@Test
	void apecEDpecSomamTodosOsLancamentosComOsDiasCertos() throws Exception {
		// 2 lançamentos: ausências 2 e 1 dias; extras 4 e 3 dias; preço 1000; fatura de 20 dias
		when(ausenciaExtraService.listarAusenciasExtrasPerfil(anyString(), anyLong()))
				.thenReturn(Arrays.asList(lancamento("2", "4"), lancamento("1", "3")));

		VigenciaMembrosDTO vigencia = new VigenciaMembrosDTO();
		vigencia.setNuEquipe(10L);
		vigencia.setNuPerfil(1L);
		vigencia.setDePerfil("Perfil 1");
		vigencia.setDtInicioVigenciaMembros(new Date(0));
		vigencia.setDtFinalVigenciaMembros(new Date(0));
		vigencia.setQtMembrosEquipe(new BigDecimal("2"));
		vigencia.setQtDiasTrabalhados(new BigDecimal("20"));
		vigencia.setQtEfetiva(new BigDecimal("2"));
		when(vigenciasService.listar(anyLong(), anyLong())).thenReturn(Collections.singletonList(vigencia));

		XSSFWorkbook wb = PlanilhaDeTeste.novoWorkbook();
		aba.gerar(wb, "EQ", Collections.singletonList(fatura(1, "N")));
		XSSFSheet sheet = wb.getSheet(RelatorioEquipe.ABA_CALCULOS);

		// DPEC = (2+1)/20*1000 = 150; APEC = (4+3)/20*1000 = 350
		assertEquals(150.0, numero(valorDoRotulo(sheet, "DPEC")), DELTA);
		assertEquals(350.0, numero(valorDoRotulo(sheet, "APEC")), DELTA);
		// Valor Previsto = membros (2*1000) + APEC - DPEC = 2200
		assertEquals(2200.0, numero(valorDoRotulo(sheet, "Valor Previsto")), DELTA);
	}

	@Test
	void mediaDosIndicadoresNaoUsaFaturasDeOutraEquipe() throws Exception {
		IndicadorContratoDTO indicador = new IndicadorContratoDTO();
		indicador.setSgTipoIndicador("IEQX");
		indicador.setNoTipoIndicador("Indicador X");
		indicador.setVrPesoTipoIndicador(BigDecimal.ONE);
		IndicadorContratoDTO fns = new IndicadorContratoDTO();
		fns.setQtFaturamento(3);

		when(indicadorService.listarIndicadores(anyString(), anyBoolean()))
				.thenReturn(Collections.singletonList(indicador));
		when(indicadorService.getIndicadorFNS(anyString())).thenReturn(fns);
		when(faixaService.listar(anyLong())).thenReturn(Collections.singletonList(new FaixaIndicadorDTO()));
		when(vigenciasService.listar(anyLong(), anyLong())).thenReturn(new ArrayList<VigenciaMembrosDTO>());
		when(ausenciaExtraService.listarAusenciasExtrasPerfil(anyString(), anyLong()))
				.thenReturn(new ArrayList<AusenciaExtraFaturamentoDTO>());

		// cada indicador "calculado" grava 0,9 numa linha nova da aba corrente
		when(indicadorFactory.get(any(), any())).thenAnswer(inv -> {
			RelatorioContext ctx = inv.getArgument(1);
			Indicador impl = mock(Indicador.class);
			when(impl.calcular()).thenAnswer(i -> {
				XSSFCell c = ctx.nextRow().createCell(12);
				c.setCellValue(0.9);
				return c;
			});
			return impl;
		});

		// 1ª equipe: 2 faturas com FNS
		XSSFWorkbook wb1 = novoWorkbookComAbaEquipe();
		aba.gerar(wb1, "EQ", Arrays.asList(fatura(1, "S"), fatura(2, "S")));

		// 2ª equipe na mesma instância (singleton): 1 fatura com FNS
		XSSFWorkbook wb2 = novoWorkbookComAbaEquipe();
		aba.gerar(wb2, "EQ", Collections.singletonList(fatura(3, "S")));

		String formula = primeiraMedia(wb2.getSheet(RelatorioEquipe.ABA_CALCULOS));
		assertNotNull(formula, "fórmula de média não encontrada");
		// só a fatura da própria equipe entra na média
		assertEquals(1, formula.split(",").length, "média com faturas de outra equipe: " + formula);
	}

	private static XSSFWorkbook novoWorkbookComAbaEquipe() {
		XSSFWorkbook wb = PlanilhaDeTeste.novoWorkbook();
		wb.createSheet("Equipe");
		return wb;
	}

	private static String primeiraMedia(XSSFSheet sheet) {
		for (int r = 0; r <= sheet.getLastRowNum(); r++) {
			XSSFRow row = sheet.getRow(r);
			if (row == null) {
				continue;
			}
			for (int c = 0; c < row.getLastCellNum(); c++) {
				XSSFCell cell = row.getCell(c);
				if (cell != null && cell.getCellType() == CellType.FORMULA
						&& cell.getCellFormula().toLowerCase().startsWith("average(")) {
					return cell.getCellFormula();
				}
			}
		}
		return null;
	}
}
