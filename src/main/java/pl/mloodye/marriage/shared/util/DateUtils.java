package pl.mloodye.marriage.shared.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DateUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy");

    public static String getFormattedCurrentDateAndTime() {
        final LocalDateTime now = LocalDateTime.now();
        return now.format(FORMATTER);
    }

    public static String getFormattedDateAndTime(long data) {
        final LocalDateTime dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(data),
                ZoneId.of("Europe/Warsaw")
        );
        return dateTime.format(FORMATTER);
    }

}
