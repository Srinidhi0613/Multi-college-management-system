package com.collegems.util;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class StatisticsUtils {

    private StatisticsUtils() {
    }

    public static double percentage(long part, long total) {
        if (total == 0) {
            return 0.0;
        }
        return round((part * 100.0) / total);
    }

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static Map<String, Long> toCountMap(List<Object[]> rows) {
        return rows.stream()
                .collect(Collectors.toMap(
                        row -> row[0] != null ? row[0].toString() : "UNKNOWN",
                        row -> ((Number) row[1]).longValue(),
                        (a, b) -> a + b,
                        java.util.LinkedHashMap::new
                ));
    }
}
