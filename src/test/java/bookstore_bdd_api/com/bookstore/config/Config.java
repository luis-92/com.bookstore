package bookstore_bdd_api.com.bookstore.config;


import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties props = new Properties();

    static {
        try (InputStream is = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Could not load config.properties", e);
        }
    }

    public static String baseUrl() {
        return System.getProperty("BASE_URL", props.getProperty("baseUrl", "https://demoqa.com"));
    }

    public static String username() {
        return System.getenv().getOrDefault("BOOKSTORE_USER",
            System.getProperty("BOOKSTORE_USER", props.getProperty("username")));
    }

    public static String password() {
        return System.getenv().getOrDefault("BOOKSTORE_PASS",
            System.getProperty("BOOKSTORE_PASS", props.getProperty("password")));
    }
}