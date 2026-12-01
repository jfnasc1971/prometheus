package org.prometheus.relatorios.equipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import java.util.Map;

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
import org.prometheus.dto.CicloTrabalhoDTO;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaixaIndicadorDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.SolicitacaoDTO;
import org.prometheus.dto.VigenciaMembrosDTO;
import org.prometheus.dto.VigenciaMembrosSprintDTO;
import org.prometheus.indicador.Indicador;
import org.prometheus.indicador.IndicadorSprintFactory;
import org.prometheus.relatorios.PlanilhaDeTeste;
import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.relatorios.RelatorioEquipe;
import org.prometheus.service.CicloTrabalhoService;
import org.prometheus.service.EquipeService;
import org.prometheus.service.FaixaIndicadorService;
import org.prometheus.service.IndicadorService;
import org.prometheus.service.PrecosEquipeService;
import org.prometheus.service.SolicitacaoService;
import org.prometheus.service.VigenciaMembrosService;
import org.prometheus.service.VigenciaMembrosSprintService;
import org.prometheus.utils.XSSFSheetUtils;
import org.springframework.test.util.ReflectionTestUtils;

/** Aba "Memória de Cálculo" do atendimento por SPRINT com distribuição GLOBAL. */
@ExtendWith(MockitoExtension.class)
class AbaCalculosSprintTest {

	private static final double DELTA = 1e-9;

	@Mock
	private SolicitacaoService solicitacaoService;
	@Mock
	private VigenciaMembrosService vigenciasService;
	@Mock
	private VigenciaMembrosSprintService vigenciasSprintService;
	@Mock
	private CicloTrabalhoService cicloService;
	@Mock
	private EquipeService equipeService;
	@Mock
	private FaixaIndicadorService faixaService;
	@Mock
	private PrecosEquipeService precoService;
	@Mock
	private IndicadorService indicadorService;
	@Mock
	private IndicadorSprintFactory indicadorSprintFactory;

	private AbaCalculosSprint aba;

	@BeforeEach
	void setUp() {
		aba = new AbaCalculosSprint();
		ReflectionTestUtils.setField(aba, "solicitacaoService", solicitacaoService);
		ReflectionTestUtils.setField(aba, "vigenciasMembrosService", vigenciasService);
		ReflectionTestUtils.setField(aba, "vigenciasMembrosSprintService", vigenciasSprintService);
		ReflectionTestUtils.setField(aba, "cicloTrabalhoService", cicloService);
		ReflectionTestUtils.setField(aba, "equipeService", equipeService);
		ReflectionTestUtils.setField(aba, "faixaIndicadorService", faixaService);
		ReflectionTestUtils.setField(aba, "precoEquipeService", precoService);
		ReflectionTestUtils.setField(aba, "indicadorService", indicadorService);
		ReflectionTestUtils.setField(aba, "indicadorSprintFactory", indicadorSprintFactory);

		EquipeDTO equipe = new EquipeDTO();
		equipe.setNuEquipe(10L);
		equipe.setCoEquipe("EQ");
		equipe.setNoTipoGrupo("Equipes de Grupo 01");
		lenient().when(equipeService.findBy(anyString())).thenReturn(equipe);
		lenient().when(precoService.getVrPrecoGrupoVigente(anyLong(), anyLong())).thenReturn(new BigDecimal("1000"));
		lenient().when(vigenciasService.listar(anyLong(), anyLong()))
				.thenReturn(Arrays.asList(vigencia("1.5"), vigencia("2")));
	}

	private static VigenciaMembrosDTO vigencia(String qtEfetiva) {
		VigenciaMembrosDTO v = new VigenciaMembrosDTO();
		v.setDtInicioVigenciaMembros(new Date(0));
		v.setDtFinalVigenciaMembros(new Date(0));
		v.setQtMembrosEquipe(new BigDecimal("2"));
		v.setQtDiasTrabalhados(new BigDecimal("10"));
		v.setQtEfetiva(new BigDecimal(qtEfetiva));
		return v;
	}

	private static FaturamentoDTO fatura(long nu, String considerarFns) {
		FaturamentoDTO f = new FaturamentoDTO();
		f.setNuFatura(nu);
		f.setDeFatura("Fatura " + nu);
		f.setDtInicioFatura(new Date(0));
		f.setDtFinalFatura(new Date(0));
		f.setDtConsiderarFns(new Date(0));
		f.setQtDiasFaturamento(new BigDecimal("20"));
		f.setQtDiasServicoExtra(new BigDecimal("3"));
		f.setQtDiasAusencia(new BigDecimal("1"));
		f.setIcConsiderarFns(considerarFns);
		return f;
	}

	private static XSSFWorkbook novoWorkbook() {
		XSSFWorkbook wb = PlanilhaDeTeste.novoWorkbook();
		wb.createSheet("Equipe");
		return wb;
	}

	/** Prepara uma sprint por fatura, sem vigências nem solicitações, e um indicador que vale 0,9. */
	private void comSprintsEIndicador(int qtFaturamentoMedia) {
		IndicadorContratoDTO indicador = new IndicadorContratoDTO();
		indicador.setSgTipoIndicador("IEQPR");
		indicador.setNoTipoIndicador("Produtividade");
		indicador.setVrPesoTipoIndicador(BigDecimal.ONE);
		IndicadorContratoDTO fns = new IndicadorContratoDTO();
		fns.setQtFaturamento(qtFaturamentoMedia);

		when(indicadorService.listarIndicadores(anyString(), anyBoolean()))
				.thenReturn(Collections.singletonList(indicador));
		when(indicadorService.getIndicadorFNS(anyString())).thenReturn(fns);
		lenient().when(faixaService.listar(anyLong()))
				.thenReturn(Collections.singletonList(new FaixaIndicadorDTO()));

		CicloTrabalhoDTO ciclo = new CicloTrabalhoDTO();
		ciclo.setNuCicloTrabalho(7L);
		ciclo.setQtDiasSprint(new BigDecimal("10"));
		when(cicloService.listar(anyLong(), anyLong())).thenAnswer(i -> {
			CicloTrabalhoDTO c = new CicloTrabalhoDTO();
			c.setNuCicloTrabalho(7L);
			c.setQtDiasSprint(new BigDecimal("10"));
			return Collections.singletonList(c);
		});
		when(vigenciasSprintService.listar(anyLong(), anyLong(), anyLong()))
				.thenReturn(new ArrayList<VigenciaMembrosSprintDTO>());
		when(solicitacaoService.listar(anyLong(), anyLong())).thenReturn(new ArrayList<SolicitacaoDTO>());

		when(indicadorSprintFactory.get(any(), any())).thenAnswer(inv -> {
			RelatorioContext ctx = inv.getArgument(1);
			Indicador impl = mock(Indicador.class);
			when(impl.calcular()).thenAnswer(i -> {
				XSSFCell c = ctx.nextRow().createCell(12);
				c.setCellValue(0.9);
				return c;
			});
			return impl;
		});
	}

	/** (a) As células usadas no Valor Devido continuam corretas. */
	@Test
	void insumosDoValorDevido() throws Exception {
		XSSFWorkbook wb = novoWorkbook();
		Map<Long, InsumosFaturamentoDTO> insumos = aba.gerar(wb, "EQ",
				Collections.singletonList(fatura(1, "N")));

		InsumosFaturamentoDTO insumo = insumos.get(1L);
		assertNotNull(insumo);
		assertEquals(3.5, numero(insumo.getQtEfetiva()), DELTA);
		assertEquals(3.0, numero(insumo.getQtDiasExtra()), DELTA);
		assertEquals(1.0, numero(insumo.getQtDiasAusencia()), DELTA);
		assertEquals(new BigDecimal("1000"), insumo.getVrPreco());
		assertEquals(RelatorioEquipe.ABA_CALCULOS, insumo.getQtEfetiva().getSheet().getSheetName());
	}

	/** Faturas sem vigência de membros não entram na aba (como antes). */
	@Test
	void faturaSemVigenciaNaoEntra() throws Exception {
		when(vigenciasService.listar(anyLong(), anyLong())).thenReturn(new ArrayList<VigenciaMembrosDTO>());
		Map<Long, InsumosFaturamentoDTO> insumos = aba.gerar(novoWorkbook(), "EQ",
				Collections.singletonList(fatura(1, "N")));
		assertTrue(insumos.isEmpty());
	}

	/** (b) Indicadores vêm da factory e a média usa o qtFaturamento do contrato. */
	@Test
	void mediaUsaQuantidadeDeFaturasDoContrato() throws Exception {
		comSprintsEIndicador(2);

		XSSFWorkbook wb = novoWorkbook();
		Map<Long, InsumosFaturamentoDTO> insumos = aba.gerar(wb, "EQ",
				Arrays.asList(fatura(1, "S"), fatura(2, "S"), fatura(3, "S")));

		List<String> medias = formulasMedia(wb.getSheet(RelatorioEquipe.ABA_CALCULOS));
		assertEquals(3, medias.size(), "uma média por fatura");
		// 3ª fatura: janela de 2 faturas
		assertEquals(2, medias.get(2).split(",").length, medias.get(2));
		// FNS da fatura foi entregue ao Valor Devido
		assertNotNull(insumos.get(3L).getVrFns());
	}

	/** (c) Sprint sem solicitações não gera fórmula inválida (antes: sum(O0:...)). */
	@Test
	void sprintSemSolicitacoesNaoGeraFormulaInvalida() throws Exception {
		comSprintsEIndicador(3);

		XSSFSheetUtils.zerarFalhasFormula();
		aba.gerar(novoWorkbook(), "EQ", Collections.singletonList(fatura(1, "S")));

		assertEquals(0, XSSFSheetUtils.zerarFalhasFormula());
	}

	private static List<String> formulasMedia(XSSFSheet sheet) {
		List<String> result = new ArrayList<String>();
		for (int r = 0; r <= sheet.getLastRowNum(); r++) {
			XSSFRow row = sheet.getRow(r);
			if (row == null) {
				continue;
			}
			for (int c = 0; c < row.getLastCellNum(); c++) {
				XSSFCell cell = row.getCell(c);
				if (cell != null && cell.getCellType() == CellType.FORMULA
						&& cell.getCellFormula().toLowerCase().startsWith("average(")) {
					result.add(cell.getCellFormula());
				}
			}
		}
		return result;
	}
}
