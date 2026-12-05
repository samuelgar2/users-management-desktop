
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class JsonReportExporter implements ReportExporter {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    @Override
    public void export(
            final List<Map<String, Object>> data,
            final Path destination) throws IOException {

        Files.createDirectories(destination.getParent());
        objectMapper.writeValue(destination.toFile(), data);
    }
}
