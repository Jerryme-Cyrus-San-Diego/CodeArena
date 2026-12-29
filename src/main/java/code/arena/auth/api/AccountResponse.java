package code.arena.auth.api;

import java.util.UUID;

public record AccountResponse(UUID id, String username) {
}
