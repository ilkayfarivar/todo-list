import ir.aut.todo.app.Main;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Feeds each scenarios/*.in file to the application and compares the transcript with *.out.
 * A line "@date YYYY-MM-DD" changes the application's current date.
 * Run with --record to (re)create the expected outputs.
 */
public class ScenarioRunner {
    static final class MutableClock extends Clock {
        private LocalDate today = LocalDate.of(2027, 1, 1);

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return today.atStartOfDay().toInstant(ZoneOffset.UTC); }
    }

    public static void main(String[] args) throws IOException {
        boolean record = args.length > 1 && args[1].equals("--record");
        List<Path> inputs;
        try (var files = Files.list(Path.of(args[0]))) {
            inputs = files.filter(p -> p.toString().endsWith(".in")).sorted().toList();
        }
        int failures = 0;
        for (Path input : inputs) {
            String actual = play(Files.readString(input));
            Path expected = Path.of(input.toString().replaceAll("\\.in$", ".out"));
            if (record) {
                Files.writeString(expected, actual);
                System.out.println("RECORDED " + input.getFileName());
            } else if (Files.readString(expected).replace("\r\n", "\n").equals(actual)) {
                System.out.println("PASS " + input.getFileName());
            } else {
                System.out.println("FAIL " + input.getFileName());
                failures++;
            }
        }
        System.out.println((inputs.size() - failures) + "/" + inputs.size() + " scenarios OK");
        if (failures > 0) System.exit(1);
    }

    private static String play(String script) {
        MutableClock clock = new MutableClock();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new StringReader(script)) {
            @Override public String readLine() throws IOException {
                String line = super.readLine();
                while (line != null && line.startsWith("@date ")) {
                    clock.today = LocalDate.parse(line.substring(6).trim());
                    out.println("[today is " + clock.today + "]");
                    line = super.readLine();
                }
                if (line != null) out.println("> " + line);
                return line;
            }
        };
        Main.run(in, out, clock);
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
