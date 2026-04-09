package br.com.sipna.web;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JsonUtil {

    private static final Pattern SIMPLE_JSON_PAIR =
            Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"");

    private JsonUtil() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

    public static Map<String, String> parseSimpleObject(String jsonBody) {
        Map<String, String> parsed = new HashMap<>();
        if (jsonBody == null || jsonBody.isBlank()) {
            return parsed;
        }

        Matcher matcher = SIMPLE_JSON_PAIR.matcher(jsonBody);
        while (matcher.find()) {
            parsed.put(matcher.group(1), matcher.group(2));
        }

        return parsed;
    }
}
