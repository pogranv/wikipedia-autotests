package base;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties not found");
            }
            PROPERTIES.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read config.properties", exception);
        }
    }

    private Config() {
    }

    public static String get(String key) {
        String fromSystem = System.getProperty(key);
        if (isPresent(fromSystem)) {
            return fromSystem.trim();
        }
        return PROPERTIES.getProperty(key, "").trim();
    }

    public static boolean flag(String key, boolean defaultValue) {
        String value = get(key);
        if (!isPresent(value)) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    public static String chromeBinary() {
        return firstPresent(System.getenv("CHROME_BINARY"), get("web.chromeBinary"));
    }

    public static String chromeDriver() {
        return firstPresent(System.getenv("ANDROID_CHROMEDRIVER"), get("android.chromedriver"));
    }

    private static String firstPresent(String preferred, String fallback) {
        if (isPresent(preferred)) {
            return preferred.trim();
        }
        return fallback == null ? "" : fallback.trim();
    }

    private static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
