package com.example.markdown;

import parser.plugin.ExportPlugin;
import parser.plugin.PluginMetadata;
import parser.plugin.PluginType;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Демо-плагин: экспорт отчётов и AI-анализа в формат Markdown (.md).
 * Регистрируется через META-INF/services/parser.plugin.ExportPlugin.
 * Собирается отдельно: mvn package → markdown-export-1.0.jar
 * Активируется копированием JAR в parser-plugins/ основной программы.
 */
public class MarkdownExportPlugin implements ExportPlugin {

    // Публичный конструктор без аргументов — ServiceLoader вызывает new через него
    public MarkdownExportPlugin() {}

    @Override
    public PluginMetadata getMetadata() {
        return new PluginMetadata(
                PluginType.EXPORT, "markdown-export", "Markdown Export",
                "1.0", "Plugin Demo",
                "Экспорт отчётов и AI-анализа в формат Markdown (.md)",
                "Markdown"
        );
    }

    @Override
    public void export(String content, File outputFile) throws IOException {
        // Конвертируем простой текст в базовый Markdown
        StringBuilder md = new StringBuilder();
        md.append("# Mission Analyzer Report\n\n");

        for (String line : content.split("\\R")) {
            if (line.startsWith("===")) {
                // Заголовки секций → H2
                md.append("\n## ").append(line.replace("=", "").trim()).append("\n\n");
            } else if (line.startsWith("---")) {
                // Горизонтальные разделители → Markdown ---
                md.append("\n---\n\n");
            } else if (line.contains(":") && !line.startsWith(" ") && !line.isBlank()) {
                // Поля вида "Ключ: Значение" → **Ключ**: Значение
                int colon = line.indexOf(':');
                md.append("**").append(line, 0, colon).append("**")
                  .append(line.substring(colon)).append("  \n");
            } else {
                // Обычный текст — оставляем как есть с переносом
                md.append(line).append("  \n");
            }
        }

        Files.writeString(outputFile.toPath(), md.toString(), StandardCharsets.UTF_8);
    }

    @Override
    public String getFileExtension() { return ".md"; }
}
