
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public final class PdfReportExporter implements ReportExporter {

    private static final int LINES_PER_PAGE = 45;

    @Override
    public void export(
            final List<Map<String, Object>> data,
            final Path destination) throws IOException {

        Files.createDirectories(destination.getParent());

        final List<String> lines = new ArrayList<>();
        lines.add("CEA - Query Report");
        lines.add("Total records: " + data.size());
        lines.add("----------------------------------------");

        for (final Map<String, Object> record : data) {
            lines.add(record.toString());
            lines.add("");
        }

        try (PDDocument document = new PDDocument()) {
            for (int start = 0; start < lines.size(); start += LINES_PER_PAGE) {
                final PDPage page = new PDPage();
                document.addPage(page);

                try (PDPageContentStream content =
                             new PDPageContentStream(document, page)) {

                    content.beginText();
                    content.setFont(
                            new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                    content.setLeading(14);
                    content.newLineAtOffset(40, 750);

                    final int end = Math.min(
                            start + LINES_PER_PAGE, lines.size());

                    for (int index = start; index < end; index++) {
                        String line = lines.get(index)
                                .replace("\n", " ")
                                .replace("\r", " ");

                        if (line.length() > 110) {
                            line = line.substring(0, 107) + "...";
                        }

                        content.showText(line);
                        content.newLine();
                    }

                    content.endText();
                }
            }

            document.save(destination.toFile());
        }
    }
}
