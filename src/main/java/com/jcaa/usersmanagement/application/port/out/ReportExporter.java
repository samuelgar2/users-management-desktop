
package com.jcaa.usersmanagement.application.port.out;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public interface ReportExporter {

    void export(List<Map<String, Object>> data, Path destination)
            throws IOException;
}
