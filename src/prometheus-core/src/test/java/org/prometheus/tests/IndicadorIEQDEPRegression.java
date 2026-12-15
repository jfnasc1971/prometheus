package org.prometheus.tests;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaixaIndicadorDTO;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.indicador.IndicadorIEQDEP;
import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.service.FaixaIndicadorService;
import org.prometheus.service.IndicadorService;

public class IndicadorIEQDEPRegression {

    public static void main(String[] args) throws Exception {
        verificarAcionamento();
        verificarSprint();
        System.out.println("Regressão de desempenho por acionamento: OK");
    }

    private static void verificarAcionamento() throws Exception {
        try (XSSFWorkbook workbook = criarWorkbook()) {
            XSSFSheet sheet = workbook.getSheet("Memória de Cálculo");
            XSSFCell estoque = sheet.createRow(0).createCell(2);
            estoque.setCellValue(0);
            XSSFCell fns = calcular(workbook, "A", estoque, BigDecimal.valueOf(2));
            XSSFCell desempenho = fns.getRow().getCell(4);
            XSSFCell valorDevido = fns.getRow().createCell(8);
            valorDevido.setCellFormula("IF(" + fns.getReference() + "=\"N/A\",100,100*" + fns.getReference() + ")");
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            evaluator.evaluateAll();
            verificarTexto(desempenho, "N/A");
            verificarTexto(fns, "N/A");
            verificarNumero(valorDevido, 100);

            estoque.setCellValue(0.75);
            evaluator.clearAllCachedResultValues();
            evaluator.evaluateAll();
            verificarNumero(desempenho, 0.75);
            verificarNumero(fns, 0.9);
            verificarNumero(valorDevido, 90);

            estoque.setCellValue(0);
            evaluator.clearAllCachedResultValues();
            evaluator.evaluateAll();
            verificarTexto(desempenho, "N/A");
            verificarTexto(fns, "N/A");
            verificarNumero(valorDevido, 100);
        }

        try (XSSFWorkbook workbook = criarWorkbook()) {
            XSSFCell estoque = workbook.getSheet("Memória de Cálculo").createRow(0).createCell(2);
            estoque.setCellValue(1);
            XSSFCell fns = calcular(workbook, "A", estoque, BigDecimal.ZERO);
            verificarTexto(fns, "N/A");
        }

        try (XSSFWorkbook workbook = criarWorkbook()) {
            XSSFCell estoque = workbook.getSheet("Memória de Cálculo").createRow(0).createCell(2);
            estoque.setCellValue("N/A");
            XSSFCell fns = calcular(workbook, "A", estoque, BigDecimal.valueOf(2));
            verificarTexto(fns, "N/A");
        }
    }

    private static void verificarSprint() throws Exception {
        try (XSSFWorkbook workbook = criarWorkbook()) {
            XSSFCell estoque = workbook.getSheet("Memória de Cálculo").createRow(0).createCell(2);
            estoque.setCellValue(0);
            XSSFCell fns = calcular(workbook, "S", estoque, BigDecimal.valueOf(2));
            verificarNumero(fns, 0.4);
        }
    }

    private static XSSFWorkbook criarWorkbook() {
        XSSFWorkbook workbook = new XSSFWorkbook();
        int maiorEstilo = 0;
        for (CellStylesEnum estilo : CellStylesEnum.values()) {
            maiorEstilo = Math.max(maiorEstilo, estilo.index);
        }
        while (workbook.getNumCellStyles() <= maiorEstilo) {
            workbook.createCellStyle();
        }
        XSSFSheet equipe = workbook.createSheet("Equipe");
        XSSFRow faixa1 = equipe.createRow(15);
        faixa1.createCell(7).setCellValue(0);
        faixa1.createCell(8).setCellValue(0.74);
        faixa1.createCell(9).setCellValue(0.4);
        XSSFRow faixa2 = equipe.createRow(16);
        faixa2.createCell(7).setCellValue(0.75);
        faixa2.createCell(8).setCellValue(1);
        faixa2.createCell(9).setCellValue(0.9);
        workbook.createSheet("Memória de Cálculo");
        return workbook;
    }

    private static XSSFCell calcular(XSSFWorkbook workbook, String atendimento, XSSFCell estoque, BigDecimal peso)
            throws Exception {
        EquipeDTO equipe = new EquipeDTO();
        equipe.setCoEquipe("TESTE");
        equipe.setNuEquipe(1L);
        equipe.setIcTipoAtendimento(atendimento);
        RelatorioContext context = new RelatorioContext(equipe, workbook, estoque.getSheet(), 2);
        context.addIndicador(1L, "IEQQET", estoque);

        IndicadorContratoDTO desempenho = new IndicadorContratoDTO();
        desempenho.setQtFaturamento(3);
        IndicadorContratoDTO indicador = new IndicadorContratoDTO();
        indicador.setSgTipoIndicador("IEQQET");
        indicador.setNoTipoIndicador("Estoque");
        indicador.setVrPesoTipoIndicador(peso);
        IndicadorIEQDEP gerador = new IndicadorIEQDEP(desempenho, context);

        Field indicadores = IndicadorIEQDEP.class.getDeclaredField("indicadorService");
        indicadores.setAccessible(true);
        indicadores.set(gerador, new IndicadorService() {
            @Override
            public List<IndicadorContratoDTO> listarIndicadores(String codigo, boolean aplica) {
                return Collections.singletonList(indicador);
            }
        });
        Field faixas = IndicadorIEQDEP.class.getDeclaredField("faixaIndicadorService");
        faixas.setAccessible(true);
        faixas.set(gerador, new FaixaIndicadorService() {
            @Override
            public List<FaixaIndicadorDTO> listar(Long codigo) {
                return Arrays.asList(new FaixaIndicadorDTO(), new FaixaIndicadorDTO());
            }
        });
        return gerador.calcular();
    }

    private static void verificarTexto(XSSFCell cell, String esperado) {
        CellType tipo = cell.getCellType() == CellType.FORMULA
                ? cell.getCachedFormulaResultType() : cell.getCellType();
        if (tipo != CellType.STRING || !esperado.equals(cell.getStringCellValue())) {
            throw new AssertionError(cell.getReference() + " deveria ser " + esperado + ", mas foi " + cell);
        }
    }

    private static void verificarNumero(XSSFCell cell, double esperado) {
        CellType tipo = cell.getCellType() == CellType.FORMULA
                ? cell.getCachedFormulaResultType() : cell.getCellType();
        if (tipo != CellType.NUMERIC || Math.abs(cell.getNumericCellValue() - esperado) > 0.000001) {
            throw new AssertionError(cell.getReference() + " deveria ser " + esperado + ", mas foi " + cell);
        }
    }
}
