package code.arena.judging.application;

import java.util.Arrays;
import org.springframework.stereotype.Component;

@Component
public final class OutputComparator {
    public boolean matches(String expected, String actual) {
        return Arrays.equals(tokens(expected), tokens(actual));
    }

    private static String[] tokens(String output) {
        String trimmed = output.trim();
        return trimmed.isEmpty() ? new String[0] : trimmed.split("\\s+");
    }
}
