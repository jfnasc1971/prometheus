package org.prometheus.relatorios.equipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.prometheus.relatorios.PlanilhaDeTeste.numero;
import static org.prometheus.relatorios.PlanilhaDeTeste.texto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.prometheus.dto.CalculoValorDevidoDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.relatorios.PlanilhaDeTeste;
import org.prometheus.relatorios.RelatorioEquipe;
import org.prometheus.service.CalculoValorDevidoService;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Aba "Cálculo Valor Devido" nas duas variantes (GLOBAL e PERFIL). O total
 * devolvido é o "Vr. Financeiro" somado, que alimenta a aba Ajuste.
 */
@ExtendWith(MockitoExtension.class)
class AbaCalculoValorDevidoTest {

	private static final double DELTA = 1e-6;

	@Mock
	private CalculoValorDevidoService calculoService;

	private XSSFWorkbook wb;
	/** Aba "Memória de Cálculo" de onde a variante GLOBAL puxa os insumos. */
	private XSSFSheet memoria;
	private int linhaMemoria;

	@BeforeEach
	void setUp() {
		wb = PlanilhaDeTeste.novoWorkbook();
		memoria = wb.createSheet(RelatorioEquipe.ABA_CALCULOS);
		linhaMemoria = 0;
	}

	private XSSFCell celulaMemoria(Object valor) {
		XSSFRow row = memoria.createRow(linhaMemoria++);
		XSSFCell c = row.createCell(0);
		if (valor instanceof String) {
			c.setCellValue((String) valor);
		} else {
			c.setCellValue(((Number) valor).doubleValue());
		}
		return c;
	}

	private static FaturamentoDTO faturamento(long nuFatura, String dias) {
		FaturamentoDTO f = new FaturamentoDTO();
		f.setNuFatura(nuFatura);
		f.setDeFatura("Fatura " + nuFatura);
		f.setQtDiasFaturamento(new BigDecimal(dias));
		return f;
	}

	// ------------------------------------------------------------ GLOBAL

	private InsumosFaturamentoDTO insumoGlobal(long nuFatura, String preco, double qtEfetiva, double extras,
			double ausencias, Object fns) {
		InsumosFaturamentoDTO i = new InsumosFaturamentoDTO();
		i.setNuFatura(nuFatura);
		i.setVrPreco(new BigDecimal(preco));
		i.setQtEfetiva(celulaMemoria(qtEfetiva));
		i.setQtDiasExtra(celulaMemoria(extras));
		i.setQtDiasAusencia(celulaMemoria(ausencias));
		i.setVrFns(celulaMemoria(fns));
		return i;
	}

	@Test
	void global_totalComFnsEExtrasEAusencias() throws Exception {
		List<FaturamentoDTO> fats = Arrays.asList(faturamento(1, "20"), faturamento(2, "20"));
		Map<Long, InsumosFaturamentoDTO> insumos = new LinkedHashMap<Long, InsumosFaturamentoDTO>();
		// previsto 1000*2=2000; extras (1000/20)*4=200; ausências (1000/20)*2=100 -> 2100 * FNS 0.9 = 1890
		insumos.put(1L, insumoGlobal(1, "1000", 2, 4, 2, 0.9));
		// previsto 1000*1=1000; FNS N/A -> 1000
		insumos.put(2L, insumoGlobal(2, "1000", 1, 0, 0, "N/A"));

		XSSFCell total = new AbaCalculoValorDevido().write(wb, "EQ", fats, insumos);

		assertEquals(2890.0, numero(total), DELTA);
		XSSFSheet aba = wb.getSheet(RelatorioEquipe.ABA_CALCULO_VALOR_DEVIDO);
		assertEquals("Vr. Financeiro", aba.getRow(0).getCell(11).getStringCellValue());
		assertEquals(1890.0, numero(aba.getRow(1).getCell(11)), DELTA);
		assertEquals("TOTAL", aba.getRow(3).getCell(10).getStringCellValue());
	}

	@Test
	void global_semInsumosTotalNaoApurado() throws Exception {
		XSSFCell total = new AbaCalculoValorDevido().write(wb, "EQ", Arrays.asList(faturamento(1, "20")),
				new LinkedHashMap<Long, InsumosFaturamentoDTO>());
		assertEquals("N/A", texto(total));
	}

	// ------------------------------------------------------------ PERFIL

	private static CalculoValorDevidoDTO vigencia(long perfil, String preco, String membros, String extras,
			String ausencias) {
		CalculoValorDevidoDTO v = new CalculoValorDevidoDTO();
		v.setNuPerfil(perfil);
		v.setDePerfil("Perfil " + perfil);
		v.setVrPrecoGrupo(new BigDecimal(preco));
		v.setQtMembrosEfetiva(new BigDecimal(membros));
		v.setQtDiasExtra(new BigDecimal(extras));
		v.setQtDiasAusencia(new BigDecimal(ausencias));
		return v;
	}

	private AbaCalculoValorDevidoPerfil abaPerfil() {
		AbaCalculoValorDevidoPerfil aba = new AbaCalculoValorDevidoPerfil();
		ReflectionTestUtils.setField(aba, "service", calculoService);
		return aba;
	}

	@Test
	void perfil_totalPorPerfilComFns() throws Exception {
		InsumosFaturamentoDTO insumo = new InsumosFaturamentoDTO();
		insumo.setNuFatura(1L);
		insumo.setNuEquipe(10L);
		insumo.setVrFns(celulaMemoria(0.9));
		Map<Long, InsumosFaturamentoDTO> insumos = new LinkedHashMap<Long, InsumosFaturamentoDTO>();
		insumos.put(1L, insumo);

		List<CalculoValorDevidoDTO> vigencias = new ArrayList<CalculoValorDevidoDTO>();
		// 1000*2=2000 + (4/20)*1000=200 - (2/20)*1000=100 -> 2100 * 0.9 = 1890
		vigencias.add(vigencia(1, "1000", "2", "4", "2"));
		// 500*1=500 -> 500 * 0.9 = 450
		vigencias.add(vigencia(2, "500", "1", "0", "0"));
		when(calculoService.listar(any(), any())).thenReturn(vigencias);

		XSSFCell total = abaPerfil().write(wb, "EQ", Arrays.asList(faturamento(1, "20")), insumos);

		assertEquals(2340.0, numero(total), DELTA);
		XSSFSheet aba = wb.getSheet(RelatorioEquipe.ABA_CALCULO_VALOR_DEVIDO);
		assertEquals("Vr. Financeiro", aba.getRow(0).getCell(12).getStringCellValue());
		assertEquals(1890.0, numero(aba.getRow(1).getCell(12)), DELTA);
		assertEquals(450.0, numero(aba.getRow(2).getCell(12)), DELTA);
	}

	@Test
	void perfil_semFnsUsaValorPrevisto() throws Exception {
		InsumosFaturamentoDTO insumo = new InsumosFaturamentoDTO();
		insumo.setNuFatura(1L);
		insumo.setNuEquipe(10L);
		insumo.setVrFns(celulaMemoria("N/A"));
		Map<Long, InsumosFaturamentoDTO> insumos = new LinkedHashMap<Long, InsumosFaturamentoDTO>();
		insumos.put(1L, insumo);
		when(calculoService.listar(any(), any())).thenReturn(Arrays.asList(vigencia(1, "1000", "2", "4", "2")));

		XSSFCell total = abaPerfil().write(wb, "EQ", Arrays.asList(faturamento(1, "20")), insumos);

		assertEquals(2100.0, numero(total), DELTA);
	}
}
