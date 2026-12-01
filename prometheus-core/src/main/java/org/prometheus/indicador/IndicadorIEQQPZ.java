package org.prometheus.indicador;

import java.math.BigDecimal;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.indicador.service.IndicadorIEQQPZService;
import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.utils.XSSFSheetUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

@Service("IndicadorIEQQPZ")
@Scope("prototype")
public class IndicadorIEQQPZ extends Indicador {

	@Autowired
	private IndicadorIEQQPZService service;
	
	public IndicadorIEQQPZ(IndicadorContratoDTO indicador, RelatorioContext indicadorContext) {
		super(indicador, indicadorContext);
		pos = 1;
	}

	@Override
	public XSSFCell calcular() {
		escreverTitulo();

		XSSFCell cellEntreguesNoPeriodo = null;
		XSSFCell cellAtrasadosNoPeriodo = null;
		
		BigDecimal qtEntreguesNoPeriodo = service.contarEntreguesNoPeriodo(context);
		BigDecimal qtAtrasadosNoPeriodo = service.contarAtrasadosNoPeriodo(context);
		
		XSSFRow row = null;

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Entregues no Período");
		cellEntreguesNoPeriodo = XSSFSheetUtils.addCell(row, pos + 2, qtEntreguesNoPeriodo);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Atrasados no Período");
		cellAtrasadosNoPeriodo = XSSFSheetUtils.addCell(row, pos + 2, qtAtrasadosNoPeriodo);		
		
		row = context.nextRow();
		
		XSSFCell result = XSSFSheetUtils.addCell(row, pos + 2, "N/A", CellStylesEnum.NORMAL_ALIGN_CENTER);
		
		if (qtEntreguesNoPeriodo.doubleValue() > 0) {
			XSSFSheetUtils.setCellFormula(result, String.format("1-(%s/%s)", //
					cellAtrasadosNoPeriodo.getReference(), //
					cellEntreguesNoPeriodo.getReference()), //
					CellStylesEnum.DECIMAL5);			
		}

		return result;
	}

}
