package models;
/* SOO HUI XIN
 */
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class ReportExporter {

    public void exportToFile(String filePath, ReportBundle bundle) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new ReportException("filePath must not be blank.");
        }
        Objects.requireNonNull(bundle, "bundle");

        Path path = Path.of(filePath.trim());
        Path parent = path.getParent();
        try {
            if (parent != null) Files.createDirectories(parent);
        } catch (IOException e) {
            throw new ReportException("Failed to create output directory: " + parent, e);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(bundle.toExportString());
        } catch (IOException e) {
            throw new ReportException("Failed to export report to file: " + path, e);
        }
    }
}
