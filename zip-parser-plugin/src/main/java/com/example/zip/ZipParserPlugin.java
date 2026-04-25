package com.example.zip;

import parser.plugin.ArchivePlugin;
import parser.plugin.PluginMetadata;
import parser.plugin.PluginType;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Плагин-распаковщик ZIP-архивов.
 *
 * Логика работы:
 *   1. MissionLoader обнаруживает .zip файл и передаёт его этому плагину
 *   2. Плагин распаковывает архив во временную директорию
 *   3. MissionLoader обрабатывает каждый извлечённый файл через обычный
 *      конвейер парсинга — с теми же проверками формата, дубликатов и ошибок
 *
 * Поддерживаемые архивы: .zip
 * Внутри архива: любые форматы миссий + другие плагины-парсеры (csv и др.)
 */
public class ZipParserPlugin implements ArchivePlugin {

    @Override
    public boolean canHandle(File file) {
        return file != null && file.getName().toLowerCase().endsWith(".zip");
    }

    @Override
    public List<File> extract(File archive, Path tempDir) throws IOException {
        List<File> extracted = new ArrayList<>();

        try (ZipInputStream zis = new ZipInputStream(
                new BufferedInputStream(new FileInputStream(archive)))) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                try {
                    // Пропускаем директории внутри архива
                    if (entry.isDirectory()) continue;

                    // Берём только имя файла — игнорируем пути внутри архива
                    // (чтобы foo/bar/mission.json стал просто mission.json)
                    String entryName = Path.of(entry.getName())
                            .getFileName().toString();

                    // Пропускаем системные файлы macOS/Windows
                    if (entryName.startsWith(".")
                            || entryName.startsWith("__MACOSX")
                            || entryName.equalsIgnoreCase("Thumbs.db")) {
                        continue;
                    }

                    // Защита от zip-slip: имя файла не должно содержать разделители путей
                    if (entryName.contains("/") || entryName.contains("\\")) {
                        continue;
                    }

                    // Если два файла с одинаковым именем — добавляем суффикс
                    Path target = tempDir.resolve(entryName);
                    if (Files.exists(target)) {
                        String base = entryName;
                        String ext  = "";
                        int dot = entryName.lastIndexOf('.');
                        if (dot >= 0) {
                            base = entryName.substring(0, dot);
                            ext  = entryName.substring(dot);
                        }
                        int counter = 1;
                        do {
                            target = tempDir.resolve(base + "_" + counter + ext);
                            counter++;
                        } while (Files.exists(target));
                    }

                    Files.copy(zis, target, StandardCopyOption.REPLACE_EXISTING);
                    extracted.add(target.toFile());

                } finally {
                    zis.closeEntry();
                }
            }
        }

        return extracted;
    }

    @Override
    public PluginMetadata getMetadata() {
        return new PluginMetadata(
                PluginType.PARSER,
                "zip-archive-parser",
                "ZIP Archive Parser",
                "1.0",
                "MissionDataAnalyzer",
                "Распаковывает ZIP-архивы и передаёт файлы в основной конвейер парсинга. "
                        + "Поддерживает все форматы миссий, включая плагинные парсеры.",
                "zip"
        );
    }
}
