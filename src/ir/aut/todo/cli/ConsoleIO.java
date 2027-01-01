package ir.aut.todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;

public class ConsoleIO {
    private final BufferedReader in;
    private final PrintStream out;
    private boolean closed;

    public ConsoleIO(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void print(String line) {
        out.println(line);
    }

    public String ask(String label) {
        out.println(label + ":");
        try {
            String line = in.readLine();
            if (line == null) {
                closed = true;
                return "";
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Non-numeric input becomes an ID that never exists. */
    public int askId(String label) {
        try {
            return Integer.parseInt(ask(label).trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public boolean isClosed() {
        return closed;
    }
}
