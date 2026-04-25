package com.example.csvexport;

import parser.plugin.ExportPlugin;
import parser.plugin.PluginMetadata;
import parser.plugin.PluginType;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Демо-плагин: экспорт отчёта в CSV (.csv).
 * Каждая строка отчёта становится одной строкой CSV,
 * секции (===) выделяются в отдельный столбец «section».
 *
 * Формат: section,content
 * Демонстрирует, что одновременно может быть подключён только один экспорт-плагин.
 *
 * Сборка: mvn package → csv-export-plugin-1.0.jar
 * Активация: скопировать JAR в parser-plugins/ (вместо или рядом с другими экспорт-плагинами).
 */
public class CsvExportPlugin implements ExportPlugin {

    public CsvExportPlugin() {}

    @Override
    public PluginMetadata getMetadata() {
        return new PluginMetadata(
                PluginType.EXPORT,
                "csv-export",
                "CSV Export",
                "1.0", "Plugin Demo",
                "Экспорт отчёта в формат CSV (section,content)",
                "CSV"
        );
    }

    @Override
    public void export(String content, File outputFile) throws IOException {
        try (PrintWriter pw = new PrintWriter(outputFile, StandardCharsets.UTF_8)) {
            // Заголовок CSV
            pw.println("section,content");

            String currentSection = "Общее";
            for (String line : content.split("\\R")) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;

                if (trimmed.startsWith("===")) {
                    // Строка-заголовок секции — обновляем текущую секцию
                    currentSection = trimmed.replace("=", "").trim();
                } else {
                    // Обычная строка — пишем в CSV
                    pw.print(csvEscape(currentSection));
                    pw.print(",");
                    pw.println(csvEscape(trimmed));
                }
            }
        }
    }

    /** Оборачивает значение в кавычки, если содержит запятую, кавычку или перенос */
    private static String csvEscape(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    @Override
    public String getFileExtension() { return ".csv"; }
}
