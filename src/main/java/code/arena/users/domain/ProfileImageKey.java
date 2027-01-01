package code.arena.users.domain;

import java.util.List;

public enum ProfileImageKey {
    DEFAULT("default"),
    ALGORITHM("algorithm"),
    BRACKETS("brackets"),
    BINARY("binary"),
    TERMINAL("terminal");

    private final String key;

    ProfileImageKey(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    public static List<String> keys() {
        return List.of(DEFAULT.key, ALGORITHM.key, BRACKETS.key, BINARY.key, TERMINAL.key);
    }
}
