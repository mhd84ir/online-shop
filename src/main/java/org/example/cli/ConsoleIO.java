package org.example.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.OptionalInt;
import java.util.OptionalLong;
import org.example.model.exception.DomainException;

/** Reading from and writing to the terminal. Every other CLI class talks to the user only through this one. */
public class ConsoleIO {

    private final BufferedReader reader;
    private final PrintStream out;

    public ConsoleIO(InputStream in, PrintStream out) {
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
    }

    public void println(String text) {
        out.println(text);
    }

    public void blankLine() {
        out.println();
    }

    public void title(String text) {
        out.println();
        out.println("=== " + text + " ===");
    }

    public void success(String text) {
        out.println("✔ " + text);
    }

    public void error(String text) {
        out.println("✘ " + text);
    }

    /** Runs a user action and reports a rule violation as a message instead of stopping the program. */
    public void attempt(Runnable action) {
        try {
            action.run();
        } catch (DomainException e) {
            error(e.getMessage());
        }
    }

    public String readLine(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        try {
            String line = reader.readLine();
            if (line == null) {
                throw new InputEndedException();
            }
            return line.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public int readInt(String prompt) {
        while (true) {
            String text = normalizeDigits(readLine(prompt));
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                error("لطفاً یک عدد صحیح وارد کنید.");
            }
        }
    }

    public long readLong(String prompt) {
        while (true) {
            String text = normalizeDigits(readLine(prompt)).replace(",", "");
            try {
                return Long.parseLong(text);
            } catch (NumberFormatException e) {
                error("لطفاً یک عدد صحیح وارد کنید.");
            }
        }
    }

    /** An empty answer means "no value". */
    public OptionalLong readOptionalLong(String prompt) {
        while (true) {
            String text = normalizeDigits(readLine(prompt + " (خالی = بدون محدودیت)")).replace(",", "");
            if (text.isEmpty()) {
                return OptionalLong.empty();
            }
            try {
                return OptionalLong.of(Long.parseLong(text));
            } catch (NumberFormatException e) {
                error("لطفاً یک عدد صحیح وارد کنید.");
            }
        }
    }

    /** An empty answer means "no value". */
    public OptionalInt readOptionalInt(String prompt) {
        OptionalLong value = readOptionalLong(prompt);
        return value.isPresent() ? OptionalInt.of((int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value.getAsLong())))
                : OptionalInt.empty();
    }

    public boolean confirm(String question) {
        String answer = readLine(question + " (بله/خیر)");
        return answer.startsWith("ب") || answer.toLowerCase().startsWith("y");
    }

    /** Prints a numbered menu with "0" as the way back and returns the chosen number (0 for back). */
    public int chooseOption(String menuTitle, List<String> options, String backLabel) {
        title(menuTitle);
        for (int i = 0; i < options.size(); i++) {
            out.println((i + 1) + ". " + options.get(i));
        }
        out.println("0. " + backLabel);
        while (true) {
            int choice = readInt("گزینه");
            if (choice >= 0 && choice <= options.size()) {
                return choice;
            }
            error("گزینه‌ی نامعتبر است.");
        }
    }

    /** Asks for the number of a listed item; "0" cancels. The result is a zero-based index. */
    public OptionalInt chooseIndex(String prompt, int size) {
        while (true) {
            int choice = readInt(prompt + " (0 = انصراف)");
            if (choice == 0) {
                return OptionalInt.empty();
            }
            if (choice >= 1 && choice <= size) {
                return OptionalInt.of(choice - 1);
            }
            error("شماره‌ی نامعتبر است.");
        }
    }

    private static String normalizeDigits(String raw) {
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
}
