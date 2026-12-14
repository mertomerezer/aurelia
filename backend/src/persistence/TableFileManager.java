package persistence;

import model.CafeTable;
import structures.CafeTableList;

import java.io.IOException;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.BufferedReader;

public class TableFileManager {

    public void saveTable(CafeTableList tables, String filePath) throws IOException {
        Path path = Path.of(filePath);
        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {

            int count = tables.getTableCount();

            for (int i = 0; i < count; i++) {
                CafeTable table = tables.getTableAt(i);

                writer.write(table.getTableNumber() + "," + table.isOccupied());
                writer.newLine();
            }
        }
    }

    public CafeTableList loadTables(String filePath) throws IOException {
        CafeTableList tables = new CafeTableList();
        Path path = Path.of(filePath);

        if (Files.notExists(path)) {
            return tables;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;



                while ((line = reader.readLine()) != null) {
                    lineNumber++;

                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] fields = line.split(",", -1);
                    if (fields.length != 2) {
                        throw new IOException("Masa dosyasındaki " + lineNumber + ". satır hatalı.");
                    }
                    int tableNumber;
                    try {
                        tableNumber = Integer.parseInt(fields[0].trim());
                    } catch (NumberFormatException exception) {
                        throw new IOException("Masa numarası hatalı, satır: " + lineNumber, exception);
                    }

                    String occupiedText = fields[1].trim();
                    if (!occupiedText.equalsIgnoreCase("true") && !occupiedText.equalsIgnoreCase("false")) {
                        throw new IOException("Doluluk bilgisi hatalı, satır: " + lineNumber);
                    }

                    CafeTable table = new CafeTable(tableNumber, Boolean.parseBoolean(occupiedText));

                    if (tableNumber <= 0 || !tables.addTable(table)) {
                        throw new IOException("Masa numarası geçersiz veya tekrar ediyor, satır: " + lineNumber);
                    }

                }


        }
        return tables;
    }
}
