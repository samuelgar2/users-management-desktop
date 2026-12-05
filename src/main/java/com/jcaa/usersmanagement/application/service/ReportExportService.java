
package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public final class ReportExportService {

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final Map<String, ReportExporter> exporters;

    public ReportExportService(
            final Map<String, ReportExporter> exporters) {
        this.exporters = Map.copyOf(exporters);
    }

    public Path export(
            final List<Map<String, Object>> data,
            final String format) throws IOException {

        final String normalizedFormat = format.trim().toLowerCase();
        final ReportExporter strategy = exporters.get(normalizedFormat);

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Unsupported format: " + format);
        }

        final String extension = normalizedFormat.equals("excel")
                ? "xlsx" : normalizedFormat;

        final String filename = "cea-report-"
                + LocalDateTime.now().format(TIMESTAMP)
                + "." + extension;

        final Path destination = Path.of("reports", filename);

        strategy.export(data, destination);

        return destination;
    }
}
