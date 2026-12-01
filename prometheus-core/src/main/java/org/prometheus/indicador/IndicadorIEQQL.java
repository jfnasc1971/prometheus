package org.prometheus.indicador;

import java.math.BigDecimal;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.indicador.service.IndicadorIEQQLService;
import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.utils.XSSFSheetUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

@Service("IndicadorIEQQL")
@Scope("prototype")
public class IndicadorIEQQL extends Indicador {

	@Autowired
	private IndicadorIEQQLService service;
	
	public IndicadorIEQQL(IndicadorContratoDTO indicador, RelatorioContext indicadorContext) {
		super(indicador, indicadorContext);
		pos = 1;
	}

	@Override
	public XSSFCell calcular() {
		escreverTitulo();

		XSSFCell cellEntreguesNoPeriodo = null;
		XSSFCell cellDevolucoesNoPeriodo = null;
		
		BigDecimal qtEntreguesNoPeriodo = service.contarEntreguesNoPeriodo(context);
		BigDecimal qtDevolucoesNoPeriodo = service.contarDevolucoesNoPeriodo(context);
		
		XSSFRow row = null;

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Entregues no Período");
		cellEntreguesNoPeriodo = XSSFSheetUtils.addCell(row, pos + 2, qtEntreguesNoPeriodo);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Devolvidos no Período");
		cellDevolucoesNoPeriodo = XSSFSheetUtils.addCell(row, pos + 2, qtDevolucoesNoPeriodo);		
		
		row = context.nextRow();
		
		XSSFCell result = XSSFSheetUtils.addCell(row, pos + 2, "N/A", CellStylesEnum.NORMAL_ALIGN_CENTER);
		
		if (qtEntreguesNoPeriodo.doubleValue() > 0) {
			XSSFSheetUtils.setCellFormula(result, String.format("%s/(%s+%s)", //
					cellEntreguesNoPeriodo.getReference(), //
					cellEntreguesNoPeriodo.getReference(), //
					cellDevolucoesNoPeriodo.getReference()), //
					CellStylesEnum.DECIMAL5);			
		}

		return result;
	}

}
