package org.fog.fogcloudtestone;

import java.io.FileOutputStream;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xddf.usermodel.chart.*;

public class ExcelExporter {

    public static void export(MetricsCollector m) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            XSSFSheet sheet = workbook.createSheet("Comparison");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Storage");
            header.createCell(1).setCellValue("Latency");
            header.createCell(2).setCellValue("Energy");

            Object[][] data = {
                    {"Cloud", m.latencyCloud, m.energyCloud},
                    {"Fog",   m.latencyFog,   m.energyFog},
                    {"Local", m.latencyLocal, m.energyLocal}
            };

            int rowNum = 1;
            for (Object[] rowData : data) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(rowData[0].toString());
                row.createCell(1).setCellValue((double) rowData[1]);
                row.createCell(2).setCellValue((double) rowData[2]);
            }

            // Create chart
            XSSFDrawing drawing = sheet.createDrawingPatriarch();
            XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 4, 1, 12, 15);
            XSSFChart chart = drawing.createChart(anchor);

            chart.setTitleText("Latency Comparison");

            XDDFCategoryAxis bottomAxis = chart.createCategoryAxis(AxisPosition.BOTTOM);
            XDDFValueAxis leftAxis = chart.createValueAxis(AxisPosition.LEFT);

            XDDFDataSource<String> categories =
                    XDDFDataSourcesFactory.fromStringCellRange(sheet, new CellRangeAddress(1, 3, 0, 0));

            XDDFNumericalDataSource<Double> values =
                    XDDFDataSourcesFactory.fromNumericCellRange(sheet, new CellRangeAddress(1, 3, 1, 1));

            XDDFChartData dataChart = chart.createData(ChartTypes.BAR, bottomAxis, leftAxis);
            dataChart.addSeries(categories, values);
            chart.plot(dataChart);

            String path = System.getProperty("user.home") + "/Desktop/FogCloudComparison.xlsx";
            try (FileOutputStream fileOut = new FileOutputStream(path)) {
                workbook.write(fileOut);
            }

            System.out.println("Excel saved to Desktop!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
