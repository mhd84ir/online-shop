package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.example.cli.ConsoleIO;
import org.example.cli.menu.Menu;
import org.example.model.exception.ValidationException;
import org.junit.jupiter.api.Test;

class MenuTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ConsoleIO consoleWithInput(String input) {
        return new ConsoleIO(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @Test
    void theChosenActionRunsAndZeroLeavesTheMenu() {
        List<String> ran = new ArrayList<>();
        Menu menu = new Menu(consoleWithInput("2\n1\n0\n"), "منو")
                .item("اول", () -> ran.add("first"))
                .item("دوم", () -> ran.add("second"));

        menu.loop();

        assertEquals(List.of("second", "first"), ran);
    }

    @Test
    void showOnceReportsWhetherAnActionWasChosen() {
        Menu menu = new Menu(consoleWithInput("1\n0\n"), "منو").item("اول", () -> { });

        assertTrue(menu.showOnce());
        assertFalse(menu.showOnce());
    }

    @Test
    void aRuleViolationInAnActionIsReportedAndTheMenuContinues() {
        List<String> ran = new ArrayList<>();
        Menu menu = new Menu(consoleWithInput("1\n2\n0\n"), "منو")
                .item("خراب", () -> {
                    throw new ValidationException("ورودی نامعتبر");
                })
                .item("سالم", () -> ran.add("ok"));

        menu.loop();

        assertEquals(List.of("ok"), ran);
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("ورودی نامعتبر"));
    }

    @Test
    void theBeforeEachShowActionRunsEveryTimeTheMenuIsShown() {
        List<String> events = new ArrayList<>();
        Menu menu = new Menu(consoleWithInput("1\n0\n"), "منو")
                .beforeEachShow(() -> events.add("shown"))
                .item("اول", () -> events.add("action"));

        menu.loop();

        assertEquals(List.of("shown", "action", "shown"), events);
    }

    @Test
    void theBackLabelIsConfigurable() {
        Menu menu = new Menu(consoleWithInput("0\n"), "منو").backLabel("خروج از برنامه").item("اول", () -> { });

        menu.showOnce();

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("0. خروج از برنامه"));
    }
}
