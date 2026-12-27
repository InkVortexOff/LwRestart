package ru.decryptovsky.lwrestart.util;

public final class TimeFormat {

    private TimeFormat() {
    }

    public static String human(int totalSeconds) {
        if (totalSeconds >= 3600) {
            return "%d ч %02d мин".formatted(totalSeconds / 3600, (totalSeconds % 3600) / 60);
        }

        if (totalSeconds >= 60) {
            return "%d мин %02d сек".formatted(totalSeconds / 60, totalSeconds % 60);
        }

        return totalSeconds + " сек";
    }

    public static String clock(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return "%d:%02d:%02d".formatted(hours, minutes, seconds);
        }

        return "%02d:%02d".formatted(minutes, seconds);
    }
}
