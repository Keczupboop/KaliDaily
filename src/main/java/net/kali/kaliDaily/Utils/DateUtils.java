package net.kali.kaliDaily.Utils;

import net.kali.kaliDaily.Configs.Data.Placeholders.TimeUntilNextReward;
import net.kali.kaliDaily.KaliDaily;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtils {
    public static final ZoneId polishTimeZone = ZoneId.of("Europe/Warsaw");

    public static long howManyDays(String date) {
        LocalDateTime lastCollection = LocalDateTime.parse(date);

        long daysPassed = ChronoUnit.DAYS.between(
                lastCollection.toLocalDate(),
                LocalDate.now(polishTimeZone)
        );
        return daysPassed;
    }

    public static Duration timeUntilMidnight() {
        LocalDateTime now = LocalDateTime.now(polishTimeZone);
        LocalDateTime midnight = now.toLocalDate().atTime(LocalTime.MIDNIGHT).plusDays(1L);
        return Duration.between(now, midnight);
    }

    public static String formatLastCollectionAt(String lastCollectionAt) {
        LocalDateTime toFormat = LocalDateTime.parse(lastCollectionAt);
        return toFormat.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    public static String formatDuration(Duration duration) {
        TimeUntilNextReward placeholder = KaliDaily.placeholders.timeUntilNextReward;
        String hours = placeholder.hours;
        String minutes = placeholder.minutes;
        String seconds = placeholder.seconds;

        String template = hours + minutes + seconds;
        template = template.replace("[hour]", String.valueOf(duration.toHours()));
        template = template.replace("[minute]", String.valueOf(duration.toMinutesPart()));
        template = template.replace("[second]", String.valueOf(duration.toSecondsPart()));
        return template;
    }
}
