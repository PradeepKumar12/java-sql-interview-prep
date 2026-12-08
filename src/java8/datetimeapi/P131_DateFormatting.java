package java8.datetimeapi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Optional;

/*
 * Problem: Parse and format employee-facing dates strictly.
 * Approach: Use an explicit locale and a STRICT uuuu-based input formatter.
 * Time: O(n) in the date text. Space: O(n) for formatted output.
 */
public final class P131_DateFormatting {
    private static final DateTimeFormatter INPUT_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu", Locale.ROOT)
                    .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter REPORT_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.ENGLISH);

    private P131_DateFormatting() {
    }

    public static void main(String[] args) {
        String input = "29-02-2024";
        Optional<LocalDate> parsed = parseDate(input);
        if (parsed.isPresent()) {
            System.out.println("Input: " + input);
            System.out.println("Report date: " + parsed.get().format(REPORT_FORMAT));
            System.out.println("ISO date: " + parsed.get().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }

        reportValidation("31-02-2024");
        reportValidation("29-02-2023");
        reportValidation("29-02-2024 trailing");
        reportValidation("   ");
        reportValidation(null);
    }

    private static Optional<LocalDate> parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(text, INPUT_FORMAT));
        } catch (DateTimeParseException exception) {
            return Optional.empty();
        }
    }

    private static void reportValidation(String text) {
        String display = text == null ? "<null>" : text;
        System.out.println("Validation \"" + display + "\": "
                + (parseDate(text).isPresent() ? "accepted" : "rejected"));
    }
}
