package org.prometheus.relatorios.equipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.prometheus.relatorios.PlanilhaDeTeste.numero;
import static org.prometheus.relatorios.PlanilhaDeTeste.texto;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.TermoDTO;
import org.prometheus.relatorios.PlanilhaDeTeste;
import org.prometheus.relatorios.RelatorioEquipe;
import org.prometheus.service.EquipeService;
import org.prometheus.service.TermoService;
import org.springframework.test.util.ReflectionTestUtils;

/** Aba "Pagamentos" nas variantes GLOBAL e PERFIL. */
@ExtendWith(MockitoExtension.class)
class AbaPagamentosTest {

	private static final double DELTA = 1e-6;

	@Mock
	private TermoService termoService;
	@Mock
	private EquipeService equipeService;

	private XSSFWorkbook wb;

	@BeforeEach
	void setUp() {
		wb = PlanilhaDeTeste.novoWorkbook();
		EquipeDTO equipe = new EquipeDTO();
		equipe.setNuEquipe(10L);
		equipe.setCoEquipe("EQ");
		when(equipeService.findBy("EQ")).thenReturn(equipe);
	}

	private static TermoDTO termo(long fatura, long tipo, String previsto, String acrescimo, String decrescimo,
			String fns, String vrTermo) {
		TermoDTO t = new TermoDTO();
		t.setNuFaturaGerada(fatura);
		t.setDeFatura("Fatura " + fatura);
		t.setNuFaturaPaga(fatura);
		t.setDeFaturaPaga("Fatura " + fatura);
		t.setCoTermo("T" + fatura);
		t.setDhEmissaoTermo(new Date(0));
		t.setNuTipoTermo(tipo);
		t.setVrPrecoGrupo(new BigDecimal("1000"));
		t.setQtMembroEquipeVigente(new BigDecimal("2"));
		t.setVrPrevistoEquipe(new BigDecimal(previsto));
		t.setVrAcrescimo(new BigDecimal(acrescimo));
		t.setVrDecrescimo(new BigDecimal(decrescimo));
		t.setVrFinanceiroTermoOriginal(new BigDecimal(vrTermo));
		t.setVrFns(fns == null ? null : new BigDecimal(fns));
		t.setVrFinanceiroTermo(new BigDecimal(vrTermo));
		return t;
	}

	private <T> T comServicos(T aba) {
		ReflectionTestUtils.setField(aba, "termoService", termoService);
		ReflectionTestUtils.setField(aba, "equipeService", equipeService);
		return aba;
	}

	@Test
	void global_totalSomaValorDosTermos() throws Exception {
		when(termoService.listar(any())).thenReturn(Arrays.asList( //
				termo(1, 11, "2000", "200", "100", "0.9", "1890"), //
				termo(2, 12, "0", "0", "0", null, "-50")));

		XSSFCell total = comServicos(new AbaPagamentos()).write(wb, "EQ");

		assertEquals(1840.0, numero(total), DELTA);
		XSSFSheet aba = wb.getSheet(RelatorioEquipe.ABA_PAGAMENTOS);
		assertEquals("Vr. Termo", aba.getRow(0).getCell(13).getStringCellValue());
		assertEquals("TOTAL", aba.getRow(3).getCell(12).getStringCellValue());
	}

	@Test
	void global_semTermosNaoApurado() throws Exception {
		when(termoService.listar(any())).thenReturn(Collections.<TermoDTO>emptyList());
		assertEquals("N/A", texto(comServicos(new AbaPagamentos()).write(wb, "EQ")));
	}

	@Test
	void perfil_valorPrevistoEInsumosPorFatura() throws Exception {
		when(termoService.listar(any())).thenReturn(Arrays.asList( //
				termo(1, 11, "2000", "200", "100", "0.9", "1890"), //
				termo(2, 11, "1000", "0", "0", null, "1000")));
		Map<Long, InsumosFaturamentoDTO> insumos = new LinkedHashMap<Long, InsumosFaturamentoDTO>();

		XSSFCell total = comServicos(new AbaPagamentosPerfil()).gerar(wb, "EQ", insumos);

		assertEquals(2890.0, numero(total), DELTA);
		XSSFSheet aba = wb.getSheet(RelatorioEquipe.ABA_PAGAMENTOS);
		// Valor Previsto = (previsto + acréscimo - decréscimo) * FNS; sem FNS usa 1
		assertEquals(1890.0, numero(aba.getRow(1).getCell(8)), DELTA);
		assertEquals(1000.0, numero(aba.getRow(2).getCell(8)), DELTA);
		// cada fatura gerada vira um insumo apontando para o valor pago
		assertEquals(2, insumos.size());
		assertSame(aba.getRow(2).getCell(10), insumos.get(2L).getVrPago());
		assertEquals(Long.valueOf(10L), insumos.get(1L).getNuEquipe());
	}
}
