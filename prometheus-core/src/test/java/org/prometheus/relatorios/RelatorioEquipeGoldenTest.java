package org.prometheus.relatorios;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CellValue;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.prometheus.AppConfig;

/**
 * Regressão de ponta a ponta: gera a planilha das equipes listadas em
 * golden/equipes.csv (banco do perfil ativo) e compara, célula a célula, as
 * abas de valor devido e ajuste com uma planilha de referência já validada.
 *
 * <pre>
 * export PROMETHEUS_DB_PASSWORD=...
 * mvn -f prometheus-core/pom.xml test -Dgolden=true -Dtest=RelatorioEquipeGoldenTest
 * </pre>
 */
@EnabledIfSystemProperty(named = "golden", matches = "true")
class RelatorioEquipeGoldenTest {

	private static final double TOLERANCIA = 0.01;

	private static final String[] ABAS = { RelatorioEquipe.ABA_CALCULO_VALOR_DEVIDO, "Ajuste" };

	@Test
	void planilhasIguaisAsDeReferencia() throws Exception {
		List<String[]> casos = lerCasos();
		assumeFalse(casos.isEmpty(), "golden/equipes.csv não lista nenhuma equipe");

		RelatorioEquipe relatorio = AppConfig.getApplicationContext().getBean(RelatorioEquipe.class);
		List<String> diferencas = new ArrayList<String>();

		for (String[] caso : casos) {
			String coEquipe = caso[0];
			File referencia = new File(caso[1]);
			assertTrue(referencia.exists(), "Referência não encontrada: " + referencia.getAbsolutePath());

			String gerada = relatorio.gerar(coEquipe);
			assertNotNull(gerada, "Planilha não gerada para " + coEquipe);

			comparar(coEquipe, referencia, new File(gerada), diferencas);
		}

		assertTrue(diferencas.isEmpty(), diferencas.size() + " diferença(s):\n" + String.join("\n", diferencas));
	}

	/** Linhas "equipe;caminho_da_referencia" (caminho relativo a prometheus-core). */
	private List<String[]> lerCasos() throws IOException {
		List<String[]> casos = new ArrayList<String[]>();
		InputStream in = getClass().getResourceAsStream("/golden/equipes.csv");
		if (in == null) {
			return casos;
		}
		try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String linha;
			while ((linha = r.readLine()) != null) {
				linha = linha.trim();
				if (!linha.isEmpty() && !linha.startsWith("#")) {
					String[] partes = linha.split(";", 2);
					casos.add(new String[] { partes[0].trim(), partes[1].trim() });
				}
			}
		}
		return casos;
	}

	private void comparar(String equipe, File referencia, File gerada, List<String> diferencas) throws IOException {
		try (InputStream ir = new FileInputStream(referencia);
				InputStream ig = new FileInputStream(gerada);
				XSSFWorkbook wr = new XSSFWorkbook(ir);
				XSSFWorkbook wg = new XSSFWorkbook(ig)) {

			FormulaEvaluator er = wr.getCreationHelper().createFormulaEvaluator();
			FormulaEvaluator eg = wg.getCreationHelper().createFormulaEvaluator();

			for (String nomeAba : ABAS) {
				Sheet sr = wr.getSheet(nomeAba);
				Sheet sg = wg.getSheet(nomeAba);
				if (sr == null || sg == null) {
					if (sr != sg) {
						diferencas.add(equipe + ": aba '" + nomeAba + "' existe só em uma das planilhas");
					}
					continue;
				}
				int linhas = Math.max(sr.getLastRowNum(), sg.getLastRowNum());
				for (int i = 0; i <= linhas; i++) {
					Row rr = sr.getRow(i);
					Row rg = sg.getRow(i);
					int colunas = Math.max(rr == null ? 0 : rr.getLastCellNum(), rg == null ? 0 : rg.getLastCellNum());
					for (int j = 0; j < colunas; j++) {
						Object vr = valor(rr == null ? null : rr.getCell(j), er);
						Object vg = valor(rg == null ? null : rg.getCell(j), eg);
						if (!iguais(vr, vg)) {
							diferencas.add(String.format("%s: %s!%s%d referência=%s gerada=%s", equipe, nomeAba,
									colunaLetra(j), i + 1, vr, vg));
						}
					}
				}
			}
		}
	}

	private static Object valor(Cell c, FormulaEvaluator ev) {
		if (c == null) {
			return "";
		}
		CellValue v;
		try {
			v = ev.evaluate(c);
		} catch (RuntimeException e) {
			// função não suportada pelo POI: usa o valor em cache
			return c.getCellType() == CellType.FORMULA && c.getCachedFormulaResultType() == CellType.NUMERIC
					? (Object) c.getNumericCellValue()
					: c.toString();
		}
		if (v == null) {
			return "";
		}
		switch (v.getCellType()) {
		case NUMERIC:
			return v.getNumberValue();
		case STRING:
			return v.getStringValue().trim();
		case BOOLEAN:
			return v.getBooleanValue();
		default:
			return v.formatAsString();
		}
	}

	private static boolean iguais(Object a, Object b) {
		if (a instanceof Double && b instanceof Double) {
			return Math.abs((Double) a - (Double) b) <= TOLERANCIA;
		}
		return a.equals(b);
	}

	private static String colunaLetra(int j) {
		StringBuilder sb = new StringBuilder();
		for (int n = j + 1; n > 0; n = (n - 1) / 26) {
			sb.insert(0, (char) ('A' + (n - 1) % 26));
		}
		return sb.toString();
	}
}
