package com.example.csv;

import model.Curse;
import model.Mission;
import model.Sorcerer;
import model.builder.MissionBuilder;
import parser.MissionParser;
import parser.plugin.PluginMetadata;
import parser.plugin.PluginType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Демо-плагин: парсер CSV-миссий.
 * Ожидаемый формат:
 *   missionId,date,location,outcome,damageCost,curseName,threatLevel,sorcerers
 *   M-2024-100,2024-11-03,Токио,SUCCESS,1000000,Призрак,HIGH,Годзё|Юта
 *
 * Регистрируется автоматически через META-INF/services/parser.MissionParser.
 * Собирается отдельно: mvn package → csv-plugin-1.0.jar
 * Активируется копированием JAR в parser-plugins/ основной программы.
 */
public class CsvMissionParser extends MissionParser {

    // Обязательный публичный конструктор без аргументов — ServiceLoader вызывает new через него
    public CsvMissionParser() {}

    @Override public String getFormatName() { return "csv"; }

    /** Переопределяем метаданные — указываем id, версию и автора плагина */
    @Override
    public PluginMetadata getMetadata() {
        return new PluginMetadata(
                PluginType.PARSER, "csv-parser", "CSV Parser",
                "1.0", "Plugin Demo",
                "Парсер CSV-файлов миссий (missionId,date,location,outcome,...)",
                "csv"
        );
    }

    @Override
    public boolean canParse(String content) {
        String first = firstNonEmptyLine(content);
        // признак CSV: первая строка — заголовок с запятой и словом "missionId"
        return first.contains(",") && first.toLowerCase().contains("missionid");
    }

    @Override
    public Mission parse(File file) throws IOException {
        validate(file);
        String[] lines = Files.readString(file.toPath()).split("\\R");
        MissionBuilder builder = new MissionBuilder();

        if (lines.length < 2) {
            builder.addUnparsed("Пустой CSV-файл");
            return builder.build();
        }

        String[] headers = splitCsv(lines[0]);
        String[] values  = splitCsv(lines[1]);

        // Раскладываем по колонкам, пропуская лишние/отсутствующие
        for (int i = 0; i < Math.min(headers.length, values.length); i++) {
            applyField(headers[i].trim(), values[i].trim(), builder);
        }

        return builder.build();
    }

    private void applyField(String header, String value, MissionBuilder builder) {
        switch (header.toLowerCase()) {
            case "missionid"   -> builder.missionId(value);
            case "date"        -> builder.date(value);
            case "location"    -> builder.location(value);
            case "outcome"     -> builder.outcome(value);
            case "damagecost"  -> builder.damageCost(parseDouble(value));
            case "cursename", "threatlevel" -> applyCurseField(header, value, builder);
            case "sorcerers"   -> {
                // несколько участников разделены "|"
                for (String name : value.split("\\|")) {
                    if (!name.isBlank()) builder.addSorcerer(new Sorcerer(name.trim(), ""));
                }
            }
            default -> builder.addUnparsed(header + ": " + value);
        }
    }

    // Простая сборка проклятия из двух колонок
    private String pendingCurseName;
    private String pendingThreatLevel;
    private void applyCurseField(String header, String value, MissionBuilder builder) {
        if ("cursename".equalsIgnoreCase(header))   pendingCurseName   = value;
        if ("threatlevel".equalsIgnoreCase(header)) pendingThreatLevel = value;
        if (pendingCurseName != null || pendingThreatLevel != null) {
            builder.curse(new Curse(pendingCurseName, pendingThreatLevel));
        }
    }

    /** Разбиение строки CSV (без поддержки кавычек — простой плагин-демо) */
    private String[] splitCsv(String line) {
        return line.split(",", -1);
    }

    private double parseDouble(String v) {
        try { return Double.parseDouble(v); } catch (NumberFormatException e) { return 0; }
    }
}
