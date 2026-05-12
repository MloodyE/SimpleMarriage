package pl.mloodye.marriage.shared.util;

import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

public class TimeUtils {

    public static boolean hasPassed(Instant instant) {
        return instant.isBefore(Instant.now());
    }

    public static String getFormattedTime(Duration duration, boolean shortForm) {
        if (duration.isNegative() || duration.isZero()) {
            return "teraz";
        }

        long secondsTotal = duration.getSeconds();
        final StringBuilder sb = new StringBuilder();

        long days = secondsTotal / 86_400;
        if (days > 0) {
            sb.append(TimeDivision.DAY.getFormatted(days, shortForm)).append(" ");
        }

        long hours = (secondsTotal % 86_400) / 3_600;
        if (hours > 0) {
            sb.append(TimeDivision.HOUR.getFormatted(hours, shortForm)).append(" ");
        }

        long minutes = (secondsTotal % 3_600) / 60;
        if (minutes > 0) {
            sb.append(TimeDivision.MINUTE.getFormatted(minutes, shortForm)).append(" ");
        }

        long seconds = secondsTotal % 60;
        if (seconds > 0) {
            sb.append(TimeDivision.SECOND.getFormatted(seconds, shortForm));
        }

        return sb.toString().trim();
    }

    public static Duration durationFromNow(Instant instant) {
        return Duration.between(Instant.now(), instant);
    }

    @Getter
    public enum TimeDivision {

        SECOND(" sekunda", " sekundy", " sekund", "s"),
        MINUTE( " minuta", " minuty", " minut", "m"),
        HOUR(" godzina", " godziny", " godzin", "h"),
        DAY(" dzien", " dni", " dni", "d"),
        WEEK(" tydzien", " tygodnie", " tygodni", "w"),
        MONTH(" miesiac", " miesiace", " miesiecy", "msc"),
        YEAR(" rok", " lata", " lata", "y");

        private final String singularForm;
        private final String doubleForm;
        private final String pluralForm;
        private final String shortForm;

        TimeDivision(String singularForm, String doubleForm, String pluralForm, String shortForm) {
            this.singularForm = singularForm;
            this.doubleForm = doubleForm;
            this.pluralForm = pluralForm;
            this.shortForm = shortForm;
        }

        private String getForm(long amount, boolean shortForm) {
            if (shortForm) return this.shortForm;

            if (amount == 1) {
                return this.singularForm;
            }

            long onesNumber = amount % 10;
            long tensNumber = amount % 100;

            if (onesNumber < 2 || onesNumber > 4) {
                return this.pluralForm;
            }

            if (tensNumber >= 12 && tensNumber <= 14) {
                return this.pluralForm;
            }

            return this.doubleForm;
        }

        public String getFormatted(long amount, boolean shortForm) {
            return amount + "" + this.getForm(amount, shortForm);
        }
    }

}
