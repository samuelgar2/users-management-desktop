
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public final class ExcelReportExporter implements ReportExporter {

    @Override
    public void export(
            final List<Map<String, Object>> data,
            final Path destination) throws IOException {

        Files.createDirectories(destination.getParent());

        try (Workbook workbook = new XSSFWorkbook()) {
            final Sheet sheet = workbook.createSheet("CEA Report");

            if (!data.isEmpty()) {
                final List<String> columns =
                        data.get(0).keySet().stream().toList();

                final Row header = sheet.createRow(0);

                for (int column = 0; column < columns.size(); column++) {
                    header.createCell(column).setCellValue(columns.get(column));
                }

                for (int index = 0; index < data.size(); index++) {
                    final Row row = sheet.createRow(index + 1);
                    final Map<String, Object> record = data.get(index);

                    for (int column = 0; column < columns.size(); column++) {
                        final Object value = record.get(columns.get(column));
                        row.createCell(column).setCellValue(
                                value == null ? "" : value.toString());
                    }
                }

                for (int column = 0; column < columns.size(); column++) {
                    sheet.autoSizeColumn(column);
                }
            }

            try (OutputStream output = Files.newOutputStream(destination)) {
                workbook.write(output);
            }
        }
    }
}
