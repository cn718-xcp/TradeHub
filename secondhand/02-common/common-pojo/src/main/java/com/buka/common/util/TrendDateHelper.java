package com.buka.common.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * 生成近 N 日（含今日）日期区间，供统计趋势复用。
 */
public final class TrendDateHelper {

    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("MM-dd");

    private TrendDateHelper() {
    }

    public static void forEachDay(int days, BiConsumer<LocalDate, String> consumer) {
        if (days < 1) {
            days = 7;
        }
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            consumer.accept(day, day.format(LABEL));
        }
    }

    public static List<String> buildDateLabels(int days) {
        List<String> dates = new ArrayList<>();
        forEachDay(days, (day, label) -> dates.add(label));
        return dates;
    }

    public static LocalDateTime dayStart(LocalDate day) {
        return day.atStartOfDay();
    }

    public static LocalDateTime dayEnd(LocalDate day) {
        return day.atTime(LocalTime.MAX);
    }
}
