package org.prometheus.indicador.sprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.prometheus.relatorios.PlanilhaDeTeste.numero;
import static org.prometheus.relatorios.PlanilhaDeTeste.texto;

import java.math.BigDecimal;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.prometheus.dto.CicloTrabalhoDTO;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.indicador.ParametrosIndicador;
import org.prometheus.indicador.service.IndicadorSprintIEQPRService;
import org.prometheus.indicador.service.IndicadorSprintIEQVAService;
import org.prometheus.relatorios.PlanilhaDeTeste;
import org.prometheus.relatorios.RelatorioContext;
import org.springframework.test.util.ReflectionTestUtils;

/** Indicadores de sprint: IEQNP, IEQPR e IEQVA. */
@ExtendWith(MockitoExtension.class)
class IndicadoresSprintTest {

	private static final double DELTA = 1e-9;

	@Mock
	private IndicadorSprintIEQPRService servicoIEQPR;
	@Mock
	private IndicadorSprintIEQVAService servicoIEQVA;

	private RelatorioContext ctx;
	private IndicadorContratoDTO dto;

	@BeforeEach
	void setUp() {
		ctx = PlanilhaDeTeste.novoContexto();
		dto = new IndicadorContratoDTO();
		dto.setSgTipoIndicador("SIGLA");
		dto.setNoTipoIndicador("Indicador de teste");
		dto.setVrPesoTipoIndicador(new BigDecimal("0.3"));
	}

	// ---------------------------------------------------------------- IEQNP

	private XSSFCell ieqnp(BigDecimal nota, String fatorAjuste) {
		CicloTrabalhoDTO ciclo = new CicloTrabalhoDTO();
		ciclo.setVrNotaQualidadeProduto(nota);
		ctx.setCiclo(ciclo);
		dto.setVrFatorAjuste(new BigDecimal(fatorAjuste));
		return new IndicadorSprintIEQNP(dto, ctx).calcular();
	}

	@Test
	void ieqnp_notaVezesFatorDeAjuste() {
		assertEquals(0.85, numero(ieqnp(new BigDecimal("8.5"), "0.1")), DELTA);
	}

	@Test
	void ieqnp_semNotaNaoApurado() {
		assertEquals("N/A", texto(ieqnp(null, "0.1")));
	}

	// ---------------------------------------------------------------- IEQPR

	private XSSFCell ieqpr(String tamanho, String dias, String membros, String extras, String produtividade,
			String limite) {
		when(servicoIEQPR.calcularTamanhoSprint(any())).thenReturn(new BigDecimal(tamanho));
		when(servicoIEQPR.contarDiasSprint(any())).thenReturn(new BigDecimal(dias));
		when(servicoIEQPR.contarMembrosSprint(any())).thenReturn(new BigDecimal(membros));
		when(servicoIEQPR.contarExtrasSprint(any())).thenReturn(new BigDecimal(extras));
		when(servicoIEQPR.contarAusenciasSprint(any())).thenReturn(BigDecimal.ZERO);
		when(servicoIEQPR.recuperarProdutividadeEsperada(any(), any())).thenReturn(new BigDecimal(produtividade));
		dto.setVrLimiteMaximoIndicador(new BigDecimal(limite));
		IndicadorSprintIEQPR ind = new IndicadorSprintIEQPR(dto, ctx);
		ReflectionTestUtils.setField(ind, "service", servicoIEQPR);
		return ind.calcular();
	}

	@Test
	void ieqpr_tamanhoSobreMembrosDiasTrabalhadosEProdutividade() {
		// dias trabalhados = 10 + 5/5 = 11; 100 / 5 / 11 / 1.5 = 1.2121...
		assertEquals(100.0 / 5 / 11 / 1.5, numero(ieqpr("100", "10", "5", "5", "1.5", "2")), DELTA);
	}

	@Test
	void ieqpr_diasTrabalhadosReferenciaCelulas() {
		ieqpr("100", "10", "5", "5", "1.5", "2");
		// linhas: 0 título, 1 tamanho, 2 dias, 3 extras, 4 ausências, 5 membros, 6 dias trabalhados
		XSSFCell diasTrabalhados = ctx.getSheet().getRow(6).getCell(12);
		assertEquals("M3+(M4/M6)", diasTrabalhados.getCellFormula());
		assertEquals(11.0, numero(diasTrabalhados), DELTA);
	}

	@Test
	void ieqpr_limitadoAoMaximo() {
		assertEquals(1.2, numero(ieqpr("100", "10", "5", "5", "1.5", "1.2")), DELTA);
	}

	@Test
	void ieqpr_consultaDeMembrosNulaNaoApurado() {
		// sprint sem vigência de membros: a consulta devolve nulo (sum sem linhas)
		when(servicoIEQPR.calcularTamanhoSprint(any())).thenReturn(new BigDecimal("100"));
		when(servicoIEQPR.contarDiasSprint(any())).thenReturn(new BigDecimal("10"));
		when(servicoIEQPR.contarMembrosSprint(any())).thenReturn(null);
		when(servicoIEQPR.contarExtrasSprint(any())).thenReturn(BigDecimal.ZERO);
		when(servicoIEQPR.contarAusenciasSprint(any())).thenReturn(BigDecimal.ZERO);
		when(servicoIEQPR.recuperarProdutividadeEsperada(any(), any())).thenReturn(new BigDecimal("1.5"));
		dto.setVrLimiteMaximoIndicador(new BigDecimal("2"));
		IndicadorSprintIEQPR ind = new IndicadorSprintIEQPR(dto, ctx);
		ReflectionTestUtils.setField(ind, "service", servicoIEQPR);
		assertEquals("N/A", texto(ind.calcular()));
	}

	@Test
	void ieqpr_semMembrosNaoApurado() {
		assertEquals("N/A", texto(ieqpr("100", "10", "0", "0", "1.5", "2")));
	}

	// ---------------------------------------------------------------- IEQVA

	@Test
	void ieqva_somaNotasVezesFatorDeAjuste() {
		ParametrosIndicador p = new ParametrosIndicador();
		p.setVrAvaliacaoSprint(new BigDecimal("42"));
		p.setVrFatorAjuste(new BigDecimal("0.02"));
		when(servicoIEQVA.recuperar(any())).thenReturn(p);
		IndicadorSprintIEQVA ind = new IndicadorSprintIEQVA(dto, ctx);
		ReflectionTestUtils.setField(ind, "service", servicoIEQVA);
		assertEquals(0.84, numero(ind.calcular()), DELTA);
	}

	@Test
	void ieqva_semParametrosNaoApurado() {
		when(servicoIEQVA.recuperar(any())).thenReturn(null);
		IndicadorSprintIEQVA ind = new IndicadorSprintIEQVA(dto, ctx);
		ReflectionTestUtils.setField(ind, "service", servicoIEQVA);
		assertEquals("N/A", texto(ind.calcular()));
	}
}
