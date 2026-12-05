package org.example.cli;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.example.model.Money;

/** Money, date and id formats shared by all views. */
public final class TextFormat {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private TextFormat() {
    }

    public static String money(Money money) {
        return NumberFormat.getIntegerInstance(Locale.US).format(money.amount()) + " تومان";
    }

    public static String dateTime(LocalDateTime time) {
        return time == null ? "-" : DATE_TIME.format(time);
    }

    public static String shortId(String id) {
        return id.substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
