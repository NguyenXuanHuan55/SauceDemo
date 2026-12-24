package pojo;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;

import utils.JsonUtils;

/** An account of the shop. They are public: the login page lists them with their password. */
public record Account(String username, String password) {

    public static final Account STANDARD = named("standard_user");
    public static final Account LOCKED_OUT = named("locked_out_user");
    public static final Account PROBLEM = named("problem_user");
    public static final Account PERFORMANCE_GLITCH = named("performance_glitch_user");
    public static final Account ERROR = named("error_user");
    public static final Account VISUAL = named("visual_user");

    private static Account named(String username) {
        return JsonUtils.read("accounts.json", new TypeReference<List<Account>>() { }).stream()
                .filter(account -> account.username().equals(username))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No account " + username + " in accounts.json"));
    }

    /** Keeps the password out of the logs and of the report. */
    @Override
    public String toString() {
        return username;
    }
}
