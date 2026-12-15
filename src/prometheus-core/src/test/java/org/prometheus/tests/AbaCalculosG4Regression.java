package org.prometheus.tests;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.prometheus.dto.EntregaDTO;
import org.prometheus.dto.EquipeDTO;
import org.prometheus.dto.FaixaIndicadorDTO;
import org.prometheus.dto.FaturamentoDTO;
import org.prometheus.dto.IndicadorVinculadoDTO;
import org.prometheus.dto.InsumosFaturamentoDTO;
import org.prometheus.dto.VigenciaMembrosDTO;
import org.prometheus.relatorios.equipe.AbaCalculosG4;
import org.prometheus.service.EntregaService;
import org.prometheus.service.EquipeService;
import org.prometheus.service.FaixaIndicadorService;
import org.prometheus.service.IndicadorVinculadoService;
import org.prometheus.service.PrecosEquipeService;
import org.prometheus.service.VigenciaMembrosService;

public class AbaCalculosG4Regression {

    public static void main(String[] args) throws Exception {
        verificarMedia(Arrays.asList(BigDecimal.ZERO, BigDecimal.ONE), 0.5);
        verificarMedia(Arrays.asList(BigDecimal.ONE, BigDecimal.ZERO), 0.5);
        verificarMedia(Collections.singletonList(BigDecimal.ZERO), 0);
        System.out.println("Regressão de indicadores vinculados G4: OK");
    }

    private static void verificarMedia(List<BigDecimal> valores, double mediaEsperada) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet equipeSheet = wb.createSheet("Equipe");
            equipeSheet.createRow(5).createCell(9).setCellValue(3);
            AbaCalculosG4 gerador = new AbaCalculosG4();
            EquipeDTO equipe = new EquipeDTO();
            equipe.setNuEquipe(1L);
            equipe.setNuContrato(2L);
            equipe.setNuTipoGrupo(65L);
            equipe.setCoEquipe("TESTE");
            injetar(gerador, "equipeService", new EquipeService() {
                @Override
                public EquipeDTO findBy(String codigo) {
                    return equipe;
                }
            });
            injetar(gerador, "faixaIndicadorService", new FaixaIndicadorService() {
                @Override
                public List<FaixaIndicadorDTO> listar(Long codigo) {
                    return Collections.emptyList();
                }
            });
            Date data = new Date();
            VigenciaMembrosDTO vigencia = new VigenciaMembrosDTO();
            vigencia.setDtInicioVigenciaMembros(data);
            vigencia.setDtFinalVigenciaMembros(data);
            vigencia.setQtMembrosEquipe(BigDecimal.ONE);
            vigencia.setQtDiasTrabalhados(BigDecimal.ONE);
            vigencia.setQtEfetiva(BigDecimal.ONE);
            injetar(gerador, "vigenciasMembrosService", new VigenciaMembrosService() {
                @Override
                public List<VigenciaMembrosDTO> listar(Long fatura, Long codigo) {
                    return Collections.singletonList(vigencia);
                }
            });
            injetar(gerador, "precoEquipeService", new PrecosEquipeService() {
                @Override
                public BigDecimal getVrPrecoGrupoVigente(Long codigo, Long fatura) {
                    return BigDecimal.ONE;
                }
            });
            injetar(gerador, "entregaService", new EntregaService() {
                @Override
                public List<EntregaDTO> listarServicosContratadosIEQQET(Long codigo, Long fatura, Long indicador) {
                    return Collections.emptyList();
                }
                @Override
                public List<EntregaDTO> listarServicosEntregues(Long codigo, Long fatura) {
                    return Collections.emptyList();
                }
                @Override
                public List<EntregaDTO> listarServicosEstoque(Long codigo, Long fatura) {
                    return Collections.emptyList();
                }
                @Override
                public List<EntregaDTO> listarServicosEntreguesComAtraso(Long codigo, Long fatura) {
                    return Collections.emptyList();
                }
                @Override
                public List<EntregaDTO> listarServicosDevolvidos(Long codigo, Long fatura) {
                    return Collections.emptyList();
                }
            });
            List<IndicadorVinculadoDTO> vinculados = new ArrayList<>();
            for (int i = 0; i < valores.size(); i++) {
                IndicadorVinculadoDTO indicador = new IndicadorVinculadoDTO();
                indicador.setCoEquipe("VINCULADA" + i);
                indicador.setNoTipoGrupo("Grupo");
                indicador.setSgTipoIndicador("IEQDEP");
                indicador.setNoTipoIndicador("Desempenho");
                indicador.setDhGeracaoIndicadorEquipe(data);
                indicador.setVrCalculoIndicador(valores.get(i));
                vinculados.add(indicador);
            }
            injetar(gerador, "indicadorVinculadoService", new IndicadorVinculadoService() {
                @Override
                public List<IndicadorVinculadoDTO> listar(Long contrato, Long grupo, Date fim, Long indicador) {
                    return vinculados;
                }
            });
            FaturamentoDTO fatura = new FaturamentoDTO();
            fatura.setNuFatura(1L);
            fatura.setDeFatura("Teste");
            fatura.setDtInicioFatura(data);
            fatura.setDtFinalFatura(data);
            fatura.setIcConsiderarFns("S");
            fatura.setQtDiasFaturamento(BigDecimal.ONE);
            fatura.setQtDiasServicoExtra(BigDecimal.ZERO);
            fatura.setQtDiasAusencia(BigDecimal.ZERO);
            gerador.write(wb, "TESTE", Collections.singletonList(fatura), new HashMap<Long, InsumosFaturamentoDTO>());

            XSSFSheet calculos = wb.getSheet("Memória de Cálculo");
            int encontrados = 0;
            boolean encontrouMedia = false;
            for (Row row : calculos) {
                Cell nome = row.getCell(4);
                if (nome == null || nome.getCellType() != CellType.STRING) {
                    continue;
                }
                if (nome.getStringCellValue().startsWith("VINCULADA")) {
                    Cell valor = row.getCell(10);
                    if (valor.getCellType() != CellType.NUMERIC
                            || valor.getNumericCellValue() != valores.get(encontrados).doubleValue()) {
                        throw new AssertionError("Indicador vinculado não foi gravado como número");
                    }
                    encontrados++;
                } else if (nome.getStringCellValue().startsWith("IEQDES -")) {
                    Cell media = row.getCell(6);
                    if (media.getCachedFormulaResultType() != CellType.NUMERIC
                            || Math.abs(media.getNumericCellValue() - mediaEsperada) > 0.000001) {
                        throw new AssertionError("Média IEQDES não incluiu o indicador zero");
                    }
                    encontrouMedia = true;
                }
            }
            if (encontrados != valores.size() || !encontrouMedia) {
                throw new AssertionError("Indicadores vinculados ou média não encontrados");
            }
        }
    }

    private static void injetar(AbaCalculosG4 gerador, String nome, Object valor) throws Exception {
        Field campo = AbaCalculosG4.class.getDeclaredField(nome);
        campo.setAccessible(true);
        campo.set(gerador, valor);
    }
}
