package code.arena.judging.application;

import java.util.UUID;

public record JudgingTestCase(UUID id, String input, String expectedOutput) {
}
