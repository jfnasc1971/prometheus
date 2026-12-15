package org.prometheus.tests;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.relatorios.equipe.AbaCalculosSprint;
import org.prometheus.service.CicloTrabalhoService;
import org.prometheus.service.SolicitacaoService;
import org.prometheus.utils.DatabaseService;

public class AbaCalculosSprintFNSRegression {

    public static void main(String[] args) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            while (workbook.getNumCellStyles() <= CellStylesEnum.DECIMAL.index) {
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

            XSSFSheet calculos = workbook.createSheet("Memória de Cálculo");
            Method metodo = AbaCalculosSprint.class.getDeclaredMethod(
                    "setCellFormulaValorFNS", XSSFCell.class, XSSFCell.class, int.class);
            metodo.setAccessible(true);
            AbaCalculosSprint gerador = new AbaCalculosSprint();

            XSSFRow ausente = calculos.createRow(0);
            XSSFCell desempenhoAusente = ausente.createCell(7);
            desempenhoAusente.setCellValue("N/A");
            XSSFCell fnsAusente = ausente.createCell(8);
            fnsAusente.setCellValue("N/A");
            metodo.invoke(gerador, fnsAusente, desempenhoAusente, 2);
            if (fnsAusente.getCellType() != CellType.STRING || !"N/A".equals(fnsAusente.getStringCellValue())) {
                throw new AssertionError("Desempenho ausente deve manter FNS N/A");
            }

            verificarFormula(metodo, gerador, calculos, 1, "0", 0.4);
            verificarFormula(metodo, gerador, calculos, 2, "0.75", 0.9);

            XSSFRow erro = calculos.createRow(3);
            XSSFCell desempenhoErro = erro.createCell(7);
            desempenhoErro.setCellFormula("1/0");
            XSSFCell fnsErro = erro.createCell(8);
            fnsErro.setCellValue("N/A");
            metodo.invoke(gerador, fnsErro, desempenhoErro, 2);
            if (fnsErro.getCachedFormulaResultType() != CellType.ERROR) {
                throw new AssertionError("Erros de fórmula não devem ser convertidos em zero");
            }
        }
        verificarFalhaConsultaSolicitacoes();
        verificarConsultaCiclos();
        System.out.println("Regressão de FNS: OK");
    }

    private static void verificarConsultaCiclos() throws Exception {
        CicloTrabalhoService service = new CicloTrabalhoService();
        Method metodo = CicloTrabalhoService.class.getDeclaredMethod("getDML", boolean.class);
        metodo.setAccessible(true);
        String sprint = (String) metodo.invoke(service, true);
        String padrao = service.getDML();
        String solicitacao = "join gct.gcttb086_solicitacao_equipe";
        String servico = "join gct.gcttb055_servico_contrato";
        String filtro = "sc.ic_servico_compoe_calculo_fns = 'S'";
        if (!sprint.contains("left " + solicitacao) || !sprint.contains("left " + servico)
                || sprint.contains(filtro)) {
            throw new AssertionError("Consulta de sprint deve incluir ciclos sem solicitação ou serviço");
        }
        if (!padrao.contains("inner " + solicitacao) || !padrao.contains("inner " + servico)
                || !padrao.contains(filtro)) {
            throw new AssertionError("Consulta padrão deve preservar os filtros de serviço");
        }
    }

    private static void verificarFalhaConsultaSolicitacoes() throws Exception {
        DataSource dataSource = (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
                new Class<?>[] { DataSource.class }, (proxy, method, args) -> {
                    if ("getConnection".equals(method.getName())) {
                        throw new SQLException("falha de teste");
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        DatabaseService databaseService = new DatabaseService();
        databaseService.setDataSource(dataSource);
        SolicitacaoService service = new SolicitacaoService();
        Field field = SolicitacaoService.class.getDeclaredField("databaseService");
        field.setAccessible(true);
        field.set(service, databaseService);
        try {
            service.listar(1L, 2L);
            throw new AssertionError("Falha na consulta não deve produzir produtividade zero");
        } catch (IllegalStateException e) {
            if (!(e.getCause() instanceof SQLException)) {
                throw new AssertionError("Causa da falha de consulta não preservada", e);
            }
        }
    }

    private static void verificarFormula(Method metodo, AbaCalculosSprint gerador, XSSFSheet sheet,
            int numeroLinha, String formula, double esperado) throws Exception {
        XSSFRow row = sheet.createRow(numeroLinha);
        XSSFCell desempenho = row.createCell(7);
        desempenho.setCellFormula(formula);
        XSSFCell fns = row.createCell(8);
        fns.setCellValue("N/A");
        metodo.invoke(gerador, fns, desempenho, 2);
        if (fns.getCachedFormulaResultType() != CellType.NUMERIC
                || Math.abs(fns.getNumericCellValue() - esperado) > 0.000001) {
            throw new AssertionError("FNS incorreto para desempenho " + formula);
        }
    }
}
