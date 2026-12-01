package org.prometheus.indicador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.prometheus.relatorios.PlanilhaDeTeste.numero;
import static org.prometheus.relatorios.PlanilhaDeTeste.temFormula;
import static org.prometheus.relatorios.PlanilhaDeTeste.texto;

import java.math.BigDecimal;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.indicador.service.IndicadorIEQQETService;
import org.prometheus.indicador.service.IndicadorIEQQLService;
import org.prometheus.indicador.service.IndicadorIEQQPZService;
import org.prometheus.relatorios.PlanilhaDeTeste;
import org.prometheus.relatorios.RelatorioContext;
import org.springframework.test.util.ReflectionTestUtils;

/** Indicadores de qualidade de acionamento: IEQQL, IEQQET e IEQQPZ. */
@ExtendWith(MockitoExtension.class)
class IndicadoresQualidadeTest {

	private static final double DELTA = 1e-9;

	@Mock
	private IndicadorIEQQLService servicoIEQQL;
	@Mock
	private IndicadorIEQQETService servicoIEQQET;
	@Mock
	private IndicadorIEQQPZService servicoIEQQPZ;

	private RelatorioContext ctx;
	private IndicadorContratoDTO dto;

	@BeforeEach
	void setUp() {
		ctx = PlanilhaDeTeste.novoContexto();
		dto = new IndicadorContratoDTO();
		dto.setSgTipoIndicador("SIGLA");
		dto.setNoTipoIndicador("Indicador de teste");
	}

	// ---------------------------------------------------------------- IEQQL

	private XSSFCell ieqql(String entregues, String devolvidos) {
		when(servicoIEQQL.contarEntreguesNoPeriodo(any())).thenReturn(new BigDecimal(entregues));
		when(servicoIEQQL.contarDevolucoesNoPeriodo(any())).thenReturn(new BigDecimal(devolvidos));
		IndicadorIEQQL ind = new IndicadorIEQQL(dto, ctx);
		ReflectionTestUtils.setField(ind, "service", servicoIEQQL);
		return ind.calcular();
	}

	@Test
	void ieqql_entreguesSobreEntreguesMaisDevolvidos() {
		assertEquals(0.8, numero(ieqql("8", "2")), DELTA);
	}

	@Test
	void ieqql_semDevolucoesVale1() {
		assertEquals(1.0, numero(ieqql("5", "0")), DELTA);
	}

	@Test
	void ieqql_semEntregasNaoApurado() {
		XSSFCell r = ieqql("0", "3");
		assertFalse(temFormula(r));
		assertEquals("N/A", texto(r));
	}

	// ---------------------------------------------------------------- IEQQET

	private XSSFCell ieqqet(String efetivadas, String contratados) {
		when(servicoIEQQET.contarEntregasEfetivadas(any())).thenReturn(new BigDecimal(efetivadas));
		when(servicoIEQQET.contarServicosContratados(any(), any())).thenReturn(new BigDecimal(contratados));
		IndicadorIEQQET ind = new IndicadorIEQQET(dto, ctx);
		ReflectionTestUtils.setField(ind, "service", servicoIEQQET);
		return ind.calcular();
	}

	@Test
	void ieqqet_efetivadasSobreContratados() {
		assertEquals(0.75, numero(ieqqet("3", "4")), DELTA);
	}

	@Test
	void ieqqet_semServicosContratadosNaoApurado() {
		assertEquals("N/A", texto(ieqqet("3", "0")));
	}

	// ---------------------------------------------------------------- IEQQPZ

	private XSSFCell ieqqpz(String entregues, String atrasados) {
		when(servicoIEQQPZ.contarEntreguesNoPeriodo(any())).thenReturn(new BigDecimal(entregues));
		when(servicoIEQQPZ.contarAtrasadosNoPeriodo(any())).thenReturn(new BigDecimal(atrasados));
		IndicadorIEQQPZ ind = new IndicadorIEQQPZ(dto, ctx);
		ReflectionTestUtils.setField(ind, "service", servicoIEQQPZ);
		return ind.calcular();
	}

	@Test
	void ieqqpz_umMenosAtrasadosSobreEntregues() {
		assertEquals(0.9, numero(ieqqpz("10", "1")), DELTA);
	}

	@Test
	void ieqqpz_todosAtrasadosVale0() {
		assertEquals(0.0, numero(ieqqpz("4", "4")), DELTA);
	}

	@Test
	void ieqqpz_semEntregasNaoApurado() {
		assertEquals("N/A", texto(ieqqpz("0", "0")));
	}
}
