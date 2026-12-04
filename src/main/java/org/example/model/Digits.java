package org.example.model;

/** Converts Persian and Arabic-Indic digits to ASCII digits so user input can be validated uniformly. */
final class Digits {

    private Digits() {
    }

    static String toAscii(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder result = new StringBuilder(raw.length());
        for (char symbol : raw.toCharArray()) {
            if (symbol >= '۰' && symbol <= '۹') {
                result.append((char) ('0' + (symbol - '۰')));
            } else if (symbol >= '٠' && symbol <= '٩') {
                result.append((char) ('0' + (symbol - '٠')));
            } else {
                result.append(symbol);
            }
        }
        return result.toString();
    }

    static String withoutSeparators(String raw) {
        return toAscii(raw).replaceAll("[\\s\\-]", "");
    }
}
