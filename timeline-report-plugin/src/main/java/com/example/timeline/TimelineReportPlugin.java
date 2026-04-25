package com.example.timeline;

import model.Mission;
import model.OperationEvent;
import model.Sorcerer;
import model.Technique;
import parser.plugin.PluginMetadata;
import parser.plugin.PluginType;
import parser.plugin.ReportFormatterPlugin;

/**
 * Демо-плагин: отчёт «Хронология операции».
 * Показывает события по времени, состав группы, применённые техники.
 * Демонстрирует OCP: новый тип отчёта подключается JAR-ом без перекомпиляции.
 *
 * Сборка: mvn package → timeline-report-plugin-1.0.jar
 * Активация: скопировать JAR в parser-plugins/ основной программы.
 */
public class TimelineReportPlugin implements ReportFormatterPlugin {

    public TimelineReportPlugin() {}

    @Override
    public PluginMetadata getMetadata() {
        return new PluginMetadata(
                PluginType.REPORT_FORMATTER,
                "timeline-report",
                "Хронология операции",
                "1.0", "Plugin Demo",
                "Отчёт по хронологии событий — события, маги, техники",
                "timeline"
        );
    }

    @Override
    public String getDisplayName() { return "Хронология операции"; }

    @Override
    public String format(Mission mission) {
        if (mission == null) return "Данные миссии недоступны.";
        StringBuilder sb = new StringBuilder();

        sb.append("=== ХРОНОЛОГИЯ ОПЕРАЦИИ ===\n");
        sb.append("  Миссия:   ").append(nvl(mission.getMissionId())).append("\n");
        sb.append("  Дата:     ").append(nvl(mission.getDate())).append("\n");
        sb.append("  Локация:  ").append(nvl(mission.getLocation())).append("\n");
        sb.append("  Итог:     ").append(nvl(mission.getOutcome())).append("\n");

        // Цель
        if (mission.getCurse() != null) {
            sb.append("\n=== ЦЕЛЬ ===\n");
            sb.append("  Проклятие: ").append(nvl(mission.getCurse().getName())).append("\n");
            sb.append("  Угроза:    ").append(nvl(mission.getCurse().getThreatLevel())).append("\n");
        }

        // Состав группы
        if (!mission.getSorcerers().isEmpty()) {
            sb.append("\n=== СОСТАВ ГРУППЫ ===\n");
            for (Sorcerer s : mission.getSorcerers()) {
                String rank = (s.getRank() != null && !s.getRank().isBlank())
                        ? " [" + s.getRank() + "]" : "";
                sb.append("  • ").append(nvl(s.getName())).append(rank).append("\n");
            }
        }

        // Применённые техники
        if (!mission.getTechniques().isEmpty()) {
            sb.append("\n=== ТЕХНИКИ ===\n");
            for (Technique t : mission.getTechniques()) {
                sb.append("  ▸ ").append(nvl(t.getName()));
                if (t.getOwner() != null && !t.getOwner().isBlank())
                    sb.append(" (").append(t.getOwner()).append(")");
                sb.append("\n");
            }
        }

        // Хронология событий
        if (!mission.getOperationTimeline().isEmpty()) {
            sb.append("\n=== СОБЫТИЯ ===\n");
            for (OperationEvent e : mission.getOperationTimeline()) {
                sb.append("  [").append(nvl(e.getTimestamp())).append("] ");
                if (e.getType() != null && !e.getType().isBlank())
                    sb.append("<").append(e.getType()).append("> ");
                sb.append(nvl(e.getDescription())).append("\n");
            }
        }

        // Рекомендации
        if (!mission.getRecommendations().isEmpty()) {
            sb.append("\n=== РЕКОМЕНДАЦИИ ===\n");
            mission.getRecommendations().forEach(r -> sb.append("  → ").append(r).append("\n"));
        }

        // Теги
        if (!mission.getOperationTags().isEmpty()) {
            sb.append("\n  Теги: ").append(String.join(", ", mission.getOperationTags())).append("\n");
        }

        return sb.toString();
    }

    private static String nvl(String v) {
        return (v == null || v.isBlank()) ? "[не указано]" : v;
    }
}
