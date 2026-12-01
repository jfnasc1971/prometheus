package org.prometheus.indicador;

import java.math.BigDecimal;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.prometheus.dto.IndicadorContratoDTO;
import org.prometheus.enums.CellStylesEnum;
import org.prometheus.indicador.service.IndicadorIEQQETService;
import org.prometheus.indicador.service.IndicadorIEQQLService;
import org.prometheus.relatorios.RelatorioContext;
import org.prometheus.utils.XSSFSheetUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

@Service("IndicadorIEQQET")
@Scope("prototype")
public class IndicadorIEQQET extends Indicador {

	@Autowired
	private IndicadorIEQQETService service;
	
	public IndicadorIEQQET(IndicadorContratoDTO indicador, RelatorioContext indicadorContext) {
		super(indicador, indicadorContext);
		pos = 1;
	}

	@Override
	public XSSFCell calcular() {
		escreverTitulo();

		XSSFCell cellEntregasEfetivadas = null;
		XSSFCell cellServicosContratados = null;
		
		BigDecimal qtEntregasEfetivadas = service.contarEntregasEfetivadas(context);
		BigDecimal qtServicosContratados = service.contarServicosContratados(context, indicador);
		
		XSSFRow row = null;

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Entregas Efetivadas");
		cellEntregasEfetivadas = XSSFSheetUtils.addCell(row, pos + 2, qtEntregasEfetivadas);

		row = context.nextRow();
		XSSFSheetUtils.addMergedRegion(context.getSheet(), row, pos, pos + 1, "Serviços Contratados");
		cellServicosContratados = XSSFSheetUtils.addCell(row, pos + 2, qtServicosContratados);		
		
		row = context.nextRow();
		
		XSSFCell result = XSSFSheetUtils.addCell(row, pos + 2, "N/A", CellStylesEnum.NORMAL_ALIGN_CENTER);
		
		if (qtServicosContratados.doubleValue() > 0) {
			XSSFSheetUtils.setCellFormula(result, String.format("%s/%s", //
					cellEntregasEfetivadas.getReference(), //
					cellServicosContratados.getReference()), //
					CellStylesEnum.DECIMAL5);			
		}

		return result;
	}

}
