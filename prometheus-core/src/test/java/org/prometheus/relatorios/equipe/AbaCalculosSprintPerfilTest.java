package org.prometheus.relatorios.equipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.prometheus.relatorios.PlanilhaDeTeste.numero;
import static org.prometheus.relatorios.PlanilhaDeTeste.temFormula;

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
import org.prometheus.dto.CicloTrabalhoDTO;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.dto.SolicitacaoDTO;
import org.prometheus.dto.VigenciaMembrosDTO;
import org.prometheus.dto.VigenciaMembrosSprintDTO;
import org.prometheus.indicador.IndicadorSprintFactory;
import org.prometheus.relatorios.PlanilhaDeTeste;
import org.prometheus.relatorios.RelatorioEquipe;
import org.prometheus.service.AusenciaExtraFaturamentoService;
import org.prometheus.service.CicloTrabalhoService;
import org.prometheus.service.EquipeService;
import org.prometheus.service.FaixaIndicadorService;
import org.prometheus.service.IndicadorService;
import org.prometheus.service.PrecosEquipeService;
import org.prometheus.service.SolicitacaoService;
import org.prometheus.service.VigenciaMembrosService;
import org.prometheus.service.VigenciaMembrosSprintService;
import org.springframework.test.util.ReflectionTestUtils;

/** Aba "Memória de Cálculo" do atendimento por SPRINT com distribuição por PERFIL. */
@ExtendWith(MockitoExtension.class)
class AbaCalculosSprintPerfilTest {

	private static final double DELTA = 1e-6;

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
	@Mock
	private AusenciaExtraFaturamentoService ausenciaExtraService;

	private AbaCalculosSprintPerfil aba;

	@BeforeEach
	void setUp() {
		aba = new AbaCalculosSprintPerfil();
		ReflectionTestUtils.setField(aba, "solicitacaoService", solicitacaoService);
		ReflectionTestUtils.setField(aba, "vigenciasMembrosService", vigenciasService);
		ReflectionTestUtils.setField(aba, "vigenciasMembrosSprintService", vigenciasSprintService);
		ReflectionTestUtils.setField(aba, "cicloTrabalhoService", cicloService);
		ReflectionTestUtils.setField(aba, "equipeService", equipeService);
		ReflectionTestUtils.setField(aba, "faixaIndicadorService", faixaService);
		ReflectionTestUtils.setField(aba, "precoEquipeService", precoService);
		ReflectionTestUtils.setField(aba, "indicadorService", indicadorService);
		ReflectionTestUtils.setField(aba, "indicadorSprintFactory", indicadorSprintFactory);
		ReflectionTestUtils.setField(aba, "ausenciExtraService", ausenciaExtraService);

		EquipeDTO equipe = new EquipeDTO();
		equipe.setNuEquipe(10L);
		equipe.setCoEquipe("EQ");
		equipe.setNoTipoGrupo("Equipes de Grupo 01");
		lenient().when(equipeService.findBy(anyString())).thenReturn(equipe);
		lenient().when(precoService.getVrPrecoGrupo(anyLong(), anyLong(), anyLong()))
				.thenReturn(new BigDecimal("1000"));
		lenient().when(vigenciasService.listar(anyLong(), anyLong())).thenReturn(new ArrayList<VigenciaMembrosDTO>());
		lenient().when(ausenciaExtraService.listarAusenciasExtrasPerfil(anyString(), anyLong()))
				.thenReturn(new ArrayList<AusenciaExtraFaturamentoDTO>());
	}

	private static FaturamentoDTO fatura(long nu, String dias, String considerarFns) {
		FaturamentoDTO f = new FaturamentoDTO();
		f.setNuFatura(nu);
		f.setDeFatura("Fatura " + nu);
		f.setDtInicioFatura(new Date(0));
		f.setDtFinalFatura(new Date(0));
		f.setDtConsiderarFns(new Date(0));
		f.setQtDiasFaturamento(new BigDecimal(dias));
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

	private static VigenciaMembrosDTO vigencia() {
		VigenciaMembrosDTO v = new VigenciaMembrosDTO();
		v.setNuEquipe(10L);
		v.setNuPerfil(1L);
		v.setDePerfil("Perfil 1");
		v.setDtInicioVigenciaMembros(new Date(0));
		v.setDtFinalVigenciaMembros(new Date(0));
		v.setQtMembrosEquipe(new BigDecimal("2"));
		v.setQtDiasTrabalhados(new BigDecimal("20"));
		v.setQtEfetiva(new BigDecimal("2"));
		return v;
	}

	/** Célula à direita do rótulo; coluna = -1 procura em qualquer coluna. */
	private static XSSFCell valorDoRotulo(XSSFSheet sheet, String rotulo, int coluna) {
		for (int r = 0; r <= sheet.getLastRowNum(); r++) {
			XSSFRow row = sheet.getRow(r);
			if (row == null) {
				continue;
			}
			for (int c = 0; c < row.getLastCellNum(); c++) {
				XSSFCell cell = row.getCell(c);
				if ((coluna < 0 || c == coluna) && cell != null && cell.getCellType() == CellType.STRING
						&& rotulo.equals(cell.getStringCellValue())) {
					return row.getCell(c + 1);
				}
			}
		}
		throw new AssertionError("Rótulo não encontrado: " + rotulo);
	}

	private XSSFSheet gerar(List<FaturamentoDTO> faturas) throws Exception {
		XSSFWorkbook wb = PlanilhaDeTeste.novoWorkbook();
		wb.createSheet("Equipe");
		aba.gerar(wb, "EQ", faturas);
		return wb.getSheet(RelatorioEquipe.ABA_CALCULOS);
	}

	/** C1: Valor Previsto = (Membros + APEC) - DPEC. */
	@Test
	void valorPrevistoSubtraiAsAusencias() throws Exception {
		// ausências 2 e 1 dias, extras 4 e 3 dias, preço 1000, fatura de 20 dias, membros 2*1000
		when(ausenciaExtraService.listarAusenciasExtrasPerfil(anyString(), anyLong()))
				.thenReturn(Arrays.asList(lancamento("2", "4"), lancamento("1", "3")));
		when(vigenciasService.listar(anyLong(), anyLong())).thenReturn(Collections.singletonList(vigencia()));

		XSSFSheet sheet = gerar(Collections.singletonList(fatura(1, "20", "N")));

		assertEquals(150.0, numero(valorDoRotulo(sheet, "DPEC", -1)), DELTA);
		assertEquals(350.0, numero(valorDoRotulo(sheet, "APEC", -1)), DELTA);
		assertEquals(2200.0, numero(valorDoRotulo(sheet, "Valor Previsto", -1)), DELTA);
	}

	/** C3: valores de ausência/extra são fórmulas exatas (sem arredondar a fração de dias). */
	@Test
	void ausenciasEExtrasSaoFormulasExatas() throws Exception {
		// 1 dia de ausência e 1 de extra numa fatura de 30 dias, preço 1000 -> 33,333...
		when(ausenciaExtraService.listarAusenciasExtrasPerfil(anyString(), anyLong()))
				.thenReturn(Collections.singletonList(lancamento("1", "1")));
		when(vigenciasService.listar(anyLong(), anyLong())).thenReturn(Collections.singletonList(vigencia()));

		XSSFSheet sheet = gerar(Collections.singletonList(fatura(1, "30", "N")));

		// a linha do lançamento fica logo abaixo do cabeçalho (coluna 6 = "Extras")
		int linhaLancamento = valorDoRotulo(sheet, "Extras", 6).getRowIndex() + 1;
		XSSFCell vrAusencia = sheet.getRow(linhaLancamento).getCell(7);
		XSSFCell vrExtra = sheet.getRow(linhaLancamento).getCell(8);
		assertTrue(temFormula(vrAusencia), "Vr. Ausências deveria ser fórmula");
		assertTrue(temFormula(vrExtra), "Vr. Extras deveria ser fórmula");
		assertEquals(1000.0 / 30, numero(vrAusencia), 1e-9);
		assertEquals(1000.0 / 30, numero(valorDoRotulo(sheet, "DPEC", -1)), 1e-9);
		assertEquals(1000.0 / 30, numero(valorDoRotulo(sheet, "APEC", -1)), 1e-9);
	}

	/** C2: sprint sem solicitações e sem vigências mostra Tamanho e Qt. Membros zerados. */
	@Test
	void sprintSemSolicitacoesNemVigenciasNaoMostraOsDias() throws Exception {
		IndicadorContratoDTO fns = new IndicadorContratoDTO();
		fns.setQtFaturamento(3);
		when(indicadorService.listarIndicadores(anyString(), anyBoolean()))
				.thenReturn(new ArrayList<IndicadorContratoDTO>());
		when(indicadorService.getIndicadorFNS(anyString())).thenReturn(fns);

		CicloTrabalhoDTO ciclo = new CicloTrabalhoDTO();
		ciclo.setNuCicloTrabalho(7L);
		ciclo.setDtInicioCicloTrabalho(new Date(0));
		ciclo.setDtAlvoCicloTrabalho(new Date(0));
		ciclo.setDtFinalCicloTrabalho(new Date(0));
		ciclo.setQtDiasSprint(new BigDecimal("10"));
		ciclo.setCoFalhaCicloTrabalho("N");
		when(cicloService.listar(anyLong(), anyLong())).thenReturn(Collections.singletonList(ciclo));
		when(vigenciasSprintService.listar(anyLong(), anyLong(), anyLong()))
				.thenReturn(new ArrayList<VigenciaMembrosSprintDTO>());
		when(solicitacaoService.listar(anyLong(), anyLong())).thenReturn(new ArrayList<SolicitacaoDTO>());

		XSSFSheet sheet = gerar(Collections.singletonList(fatura(1, "20", "S")));

		assertEquals(0.0, numero(valorDoRotulo(sheet, "Tamanho", 0)), DELTA);
		assertEquals(0.0, numero(valorDoRotulo(sheet, "Qt. Membros", 0)), DELTA);
		assertEquals(10.0, numero(valorDoRotulo(sheet, "Qt. Dias Sprint.", 0)), DELTA);
	}

	/** C4: a lista de indicadores é consultada uma vez por equipe, não a cada fatura. */
	@Test
	void indicadoresSaoConsultadosUmaVezPorEquipe() throws Exception {
		IndicadorContratoDTO fns = new IndicadorContratoDTO();
		fns.setQtFaturamento(3);
		when(indicadorService.listarIndicadores(anyString(), anyBoolean()))
				.thenReturn(new ArrayList<IndicadorContratoDTO>());
		when(indicadorService.getIndicadorFNS(anyString())).thenReturn(fns);
		when(cicloService.listar(anyLong(), anyLong())).thenReturn(new ArrayList<CicloTrabalhoDTO>());

		gerar(Arrays.asList(fatura(1, "20", "S"), fatura(2, "20", "S")));

		verify(indicadorService, times(1)).listarIndicadores(anyString(), anyBoolean());
	}
}
