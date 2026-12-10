package mg.smartcity.core.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppConfigTest {
    @TempDir
    Path tempDir;

    @Test
    void usesAntananarivoDefaultsAndKeepsDatabaseDisabled() {
        AppConfig config = AppConfig.load(classLoader(Map.of(
                "application.properties", "app.name=Smart City Antananarivo\n")), Map.of());

        assertEquals("Smart City Antananarivo", config.appName());
        assertEquals("fr-MG", config.locale().toLanguageTag());
        assertEquals(ZoneId.of("Indian/Antananarivo"), config.timezone());
        assertFalse(config.database().enabled());
        assertFalse(config.flyway().outOfOrder());
        assertTrue(config.flyway().cleanDisabled());
        assertEquals("classpath:db/migration", config.flyway().locations().getFirst());
    }

    @Test
    void loadsExternalAndEnvironmentValuesInIncreasingPrecedence() throws IOException {
        Path external = tempDir.resolve("smartcity.properties");
        Files.writeString(external, "db.url=jdbc:postgresql://external/smartcity\n"
                + "db.username=external-user\n"
                + "db.password=external-secret\n", StandardCharsets.UTF_8);
        Map<String, String> resources = Map.of(
                "application.properties", "app.name=Base\ndb.enabled=false\n"
        );
        Map<String, String> environment = Map.of(
                "SMARTCITY_CONFIG", external.toString(),
                "SMARTCITY_DB_ENABLED", "true",
                "SMARTCITY_DB_URL", "jdbc:postgresql://environment/smartcity",
                "SMARTCITY_DB_PASSWORD", "environment-secret"
        );

        AppConfig config = AppConfig.load(classLoader(resources), environment);

        assertEquals("Base", config.appName());
        assertTrue(config.database().enabled());
        assertEquals("jdbc:postgresql://environment/smartcity", config.database().url());
        assertEquals("external-user", config.database().username());
        assertEquals("environment-secret", config.database().password());
        assertFalse(config.toString().contains("environment-secret"));
        assertFalse(config.database().toString().contains("environment-secret"));
    }

    @Test
    void rejectsEnabledDatabaseWithoutPostgresUrlOrUsername() {
        assertThrows(AppConfig.ConfigurationException.class,
                () -> AppConfig.fromProperties(properties("db.enabled=true\n")));
        assertThrows(AppConfig.ConfigurationException.class,
                () -> AppConfig.fromProperties(properties("db.enabled=true\n"
                        + "db.url=jdbc:postgresql://localhost/smartcity\n")));
    }

    @Test
    void rejectsMalformedBooleanAndPoolConfiguration() {
        assertThrows(AppConfig.ConfigurationException.class,
                () -> AppConfig.fromProperties(properties("db.enabled=perhaps\n")));
        assertThrows(AppConfig.ConfigurationException.class,
                () -> AppConfig.fromProperties(properties("db.pool.maximum-size=0\n")));
        assertThrows(AppConfig.ConfigurationException.class,
                () -> AppConfig.fromProperties(properties("db.pool.maximum-size=2\n"
                        + "db.pool.minimum-idle=3\n")));
    }

    @Test
    void externalConfigPathMustBeReadable() {
        Map<String, String> environment = Map.of(
                "SMARTCITY_CONFIG", tempDir.resolve("missing.properties").toString());

        AppConfig.ConfigurationException exception = assertThrows(AppConfig.ConfigurationException.class,
                () -> AppConfig.load(classLoader(Map.of(
                        "application.properties", "app.name=Base\n")), environment));
        assertTrue(exception.getMessage().contains("external configuration"));
    }

    private static java.util.Properties properties(String text) {
        java.util.Properties properties = new java.util.Properties();
        try {
            properties.load(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
        } catch (IOException exception) {
            throw new AssertionError(exception);
        }
        return properties;
    }

    private static ClassLoader classLoader(Map<String, String> resources) {
        return new ClassLoader(null) {
            @Override
            public java.io.InputStream getResourceAsStream(String name) {
                String value = resources.get(name);
                return value == null ? null : new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
            }
        };
    }
}
