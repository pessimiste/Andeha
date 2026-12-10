package mg.smartcity.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/**
 * Immutable application configuration.
 *
 * <p>Configuration is read in this order: {@code application.properties},
 * optional external file named by {@code SMARTCITY_CONFIG}, then the four
 * supported environment overrides.
 * Later values replace earlier values. Passwords are never included in the
 * diagnostic representation of this class.</p>
 */
public final class AppConfig {
    public static final String CONTEXT_ATTRIBUTE = AppConfig.class.getName();
    public static final String DEFAULT_TIMEZONE = "Indian/Antananarivo";
    public static final String DEFAULT_LOCALE = "fr-MG";

    private static final String DEFAULT_API_VERSION = "v1";
    private static final String DEFAULT_FLYWAY_LOCATIONS = "classpath:db/migration";

    private final String appName;
    private final Locale locale;
    private final ZoneId timezone;
    private final String apiVersion;
    private final DatabaseConfig database;
    private final FlywayConfig flyway;

    private AppConfig(String appName, Locale locale, ZoneId timezone, String apiVersion,
                      DatabaseConfig database, FlywayConfig flyway) {
        this.appName = appName;
        this.locale = locale;
        this.timezone = timezone;
        this.apiVersion = apiVersion;
        this.database = database;
        this.flyway = flyway;
    }

    /** Loads configuration using the web application's class loader and process environment. */
    public static AppConfig load() {
        return load(AppConfig.class.getClassLoader(), System.getenv());
    }

    /**
     * Package-visible overload used by tests and bootstrap code that needs a
     * controlled class loader/environment. The environment map is not retained.
     */
    static AppConfig load(ClassLoader classLoader, Map<String, String> environment) {
        Objects.requireNonNull(classLoader, "classLoader");
        Map<String, String> env = environment == null ? Collections.emptyMap() : environment;

        Properties properties = new Properties();
        loadClasspath(properties, classLoader, "application.properties", true);
        String externalConfig = value(env, "SMARTCITY_CONFIG");
        if (!externalConfig.isBlank()) {
            loadFile(properties, Path.of(externalConfig), true);
        }

        applyEnvironmentOverrides(properties, env);
        return fromProperties(properties);
    }

    /** Builds an immutable configuration from already merged properties. */
    static AppConfig fromProperties(Properties source) {
        Objects.requireNonNull(source, "source");
        Properties properties = new Properties();
        properties.putAll(source);

        String appName = requiredOrDefault(properties, "app.name", "Smart City Antananarivo");
        String localeTag = requiredOrDefault(properties, "app.locale", DEFAULT_LOCALE);
        Locale locale = parseLocale(localeTag);
        String timezoneId = requiredOrDefault(properties, "app.timezone", DEFAULT_TIMEZONE);
        ZoneId timezone = parseTimezone(timezoneId);
        String apiVersion = requiredOrDefault(properties, "api.version", DEFAULT_API_VERSION);

        boolean dbEnabled = booleanProperty(properties, "db.enabled", false);
        String url = property(properties, "db.url", "");
        String username = property(properties, "db.username", "");
        String password = properties.getProperty("db.password", "");
        int maximumPoolSize = integerProperty(properties, "db.pool.maximum-size", 10, 1);
        int minimumIdle = integerProperty(properties, "db.pool.minimum-idle", 2, 0);
        DatabaseConfig database = new DatabaseConfig(dbEnabled, url, username, password,
                maximumPoolSize, minimumIdle);
        database.validate();

        boolean flywayEnabled = booleanProperty(properties, "flyway.enabled", true);
        List<String> locations = locationsProperty(properties, "flyway.locations", DEFAULT_FLYWAY_LOCATIONS);
        boolean outOfOrder = booleanProperty(properties, "flyway.out-of-order", false);
        boolean cleanDisabled = booleanProperty(properties, "flyway.clean-disabled", true);
        FlywayConfig flyway = new FlywayConfig(flywayEnabled, locations, outOfOrder, cleanDisabled);

        return new AppConfig(appName, locale, timezone, apiVersion, database, flyway);
    }

    private static void loadClasspath(Properties target, ClassLoader classLoader, String resource,
                                     boolean required) {
        try (InputStream stream = classLoader.getResourceAsStream(resource)) {
            if (stream == null) {
                if (required) {
                    throw new ConfigurationException("Required configuration resource is missing: " + resource);
                }
                return;
            }
            target.load(stream);
        } catch (IOException exception) {
            throw new ConfigurationException("Unable to read configuration resource: " + resource, exception);
        }
    }

    private static void loadFile(Properties target, Path file, boolean required) {
        try (InputStream stream = Files.newInputStream(file)) {
            target.load(stream);
        } catch (IOException exception) {
            if (required) {
                throw new ConfigurationException("Unable to read external configuration file.", exception);
            }
        }
    }

    private static void applyEnvironmentOverrides(Properties properties, Map<String, String> environment) {
        override(properties, environment, "SMARTCITY_DB_ENABLED", "db.enabled");
        override(properties, environment, "SMARTCITY_DB_URL", "db.url");
        override(properties, environment, "SMARTCITY_DB_USERNAME", "db.username");
        override(properties, environment, "SMARTCITY_DB_PASSWORD", "db.password");
    }

    private static void override(Properties properties, Map<String, String> environment,
                                 String environmentKey, String propertyKey) {
        if (environment.containsKey(environmentKey) && environment.get(environmentKey) != null) {
            properties.setProperty(propertyKey, environment.get(environmentKey));
        }
    }

    private static String value(Map<String, String> environment, String key) {
        String result = environment.get(key);
        return result == null ? "" : result.trim();
    }

    private static String requiredOrDefault(Properties properties, String key, String defaultValue) {
        return property(properties, key, defaultValue);
    }

    private static String property(Properties properties, String key, String defaultValue) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value.trim();
    }

    private static boolean booleanProperty(Properties properties, String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        if ("true".equalsIgnoreCase(value.trim())) {
            return true;
        }
        if ("false".equalsIgnoreCase(value.trim())) {
            return false;
        }
        throw new ConfigurationException("Property " + key + " must be true or false.");
    }

    private static int integerProperty(Properties properties, String key, int defaultValue, int minimum) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < minimum) {
                throw new ConfigurationException("Property " + key + " must be at least " + minimum + ".");
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new ConfigurationException("Property " + key + " must be an integer.", exception);
        }
    }

    private static List<String> locationsProperty(Properties properties, String key, String defaultValue) {
        String raw = property(properties, key, defaultValue);
        List<String> locations = new ArrayList<>();
        for (String item : raw.split(",")) {
            String location = item.trim();
            if (!location.isEmpty()) {
                locations.add(location);
            }
        }
        if (locations.isEmpty()) {
            throw new ConfigurationException("Property " + key + " must contain at least one location.");
        }
        return List.copyOf(locations);
    }

    private static Locale parseLocale(String value) {
        Locale locale = Locale.forLanguageTag(value.replace('_', '-'));
        if (locale.getLanguage().isEmpty()) {
            throw new ConfigurationException("Invalid locale configuration.");
        }
        return locale;
    }

    private static ZoneId parseTimezone(String value) {
        try {
            return ZoneId.of(value);
        } catch (DateTimeException exception) {
            throw new ConfigurationException("Invalid timezone configuration.", exception);
        }
    }

    public String appName() {
        return appName;
    }

    public Locale locale() {
        return locale;
    }

    public ZoneId timezone() {
        return timezone;
    }

    public String apiVersion() {
        return apiVersion;
    }

    public DatabaseConfig database() {
        return database;
    }

    public FlywayConfig flyway() {
        return flyway;
    }

    @Override
    public String toString() {
        return "AppConfig{" +
                "appName='" + appName + '\'' +
                ", locale=" + locale +
                ", timezone=" + timezone +
                ", apiVersion='" + apiVersion + '\'' +
                ", database=" + database +
                ", flyway=" + flyway +
                '}';
    }

    /** Database settings. Password is intentionally redacted from toString(). */
    public static final class DatabaseConfig {
        private final boolean enabled;
        private final String url;
        private final String username;
        private final String password;
        private final int maximumPoolSize;
        private final int minimumIdle;

        public DatabaseConfig(boolean enabled, String url, String username, String password,
                              int maximumPoolSize, int minimumIdle) {
            this.enabled = enabled;
            this.url = url == null ? "" : url.trim();
            this.username = username == null ? "" : username.trim();
            this.password = password == null ? "" : password;
            this.maximumPoolSize = maximumPoolSize;
            this.minimumIdle = minimumIdle;
        }

        public boolean enabled() {
            return enabled;
        }

        public String url() {
            return url;
        }

        public String username() {
            return username;
        }

        public String password() {
            return password;
        }

        public int maximumPoolSize() {
            return maximumPoolSize;
        }

        public int minimumIdle() {
            return minimumIdle;
        }

        private void validate() {
            if (maximumPoolSize < 1) {
                throw new ConfigurationException("Database maximum pool size must be at least 1.");
            }
            if (minimumIdle < 0 || minimumIdle > maximumPoolSize) {
                throw new ConfigurationException("Database minimum idle must be between 0 and maximum pool size.");
            }
            if (!enabled) {
                return;
            }
            if (url.isBlank() || !url.startsWith("jdbc:postgresql:")) {
                throw new ConfigurationException("Enabled database requires a PostgreSQL JDBC URL.");
            }
            if (username.isBlank()) {
                throw new ConfigurationException("Enabled database requires a username.");
            }
        }

        @Override
        public String toString() {
            return "DatabaseConfig{" +
                    "enabled=" + enabled +
                    ", url='" + url + '\'' +
                    ", username='" + username + '\'' +
                    ", passwordPresent=" + !password.isEmpty() +
                    ", maximumPoolSize=" + maximumPoolSize +
                    ", minimumIdle=" + minimumIdle +
                    '}';
        }
    }

    public static final class FlywayConfig {
        private final boolean enabled;
        private final List<String> locations;
        private final boolean outOfOrder;
        private final boolean cleanDisabled;

        public FlywayConfig(boolean enabled, List<String> locations, boolean outOfOrder, boolean cleanDisabled) {
            this.enabled = enabled;
            this.locations = List.copyOf(Objects.requireNonNull(locations, "locations"));
            if (this.locations.isEmpty()) {
                throw new ConfigurationException("Flyway requires at least one migration location.");
            }
            this.outOfOrder = outOfOrder;
            this.cleanDisabled = cleanDisabled;
        }

        public boolean enabled() {
            return enabled;
        }

        public List<String> locations() {
            return locations;
        }

        public boolean outOfOrder() {
            return outOfOrder;
        }

        public boolean cleanDisabled() {
            return cleanDisabled;
        }

        @Override
        public String toString() {
            return "FlywayConfig{" +
                    "enabled=" + enabled +
                    ", locations=" + locations +
                    ", outOfOrder=" + outOfOrder +
                    ", cleanDisabled=" + cleanDisabled +
                    '}';
        }
    }

    public static final class ConfigurationException extends IllegalArgumentException {
        public ConfigurationException(String message) {
            super(message);
        }

        public ConfigurationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
