
package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ReportNotificationService {

    private static final String DESTINATION_EMAIL =
            "sgarciar4@unicartagena.edu.co";

    private static final String DESTINATION_NAME = "Usuario CEA";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final EmailSenderPort emailSenderPort;

    public void notifyReportGenerated(
            final String queryName,
            final String format,
            final int rowCount,
            final String filePath) {

        final String date = LocalDateTime.now().format(DATE_FORMAT);

        final String subject = "Reporte CEA generado correctamente";

        final String body = """
                <h2>Reporte CEA generado correctamente</h2>
                <p>Se ha generado un reporte desde la aplicación Java.</p>
                <ul>
                    <li><strong>Consulta:</strong> %s</li>
                    <li><strong>Fecha:</strong> %s</li>
                    <li><strong>Formato:</strong> %s</li>
                    <li><strong>Registros:</strong> %d</li>
                    <li><strong>Archivo:</strong> %s</li>
                </ul>
                """.formatted(queryName, date, format, rowCount, filePath);

        final EmailDestinationModel destination =
                new EmailDestinationModel(
                        DESTINATION_EMAIL,
                        DESTINATION_NAME,
                        subject,
                        body
                );

        emailSenderPort.send(destination);
    }
}
