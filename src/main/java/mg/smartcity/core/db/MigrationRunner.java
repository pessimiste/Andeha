package mg.smartcity.core.db;

import org.flywaydb.core.Flyway;
import mg.smartcity.core.config.AppConfig;

import javax.sql.DataSource;
import java.util.Objects;

/** Runs Flyway migrations against the shared application DataSource. */
public final class MigrationRunner {
    public static final String CONTEXT_ATTRIBUTE = MigrationRunner.class.getName();

    private final AppConfig.FlywayConfig config;

    public MigrationRunner(AppConfig.FlywayConfig config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    /**
     * Applies pending migrations and returns the number of migrations executed.
     * If Flyway is disabled, no database call is made and zero is returned.
     */
    public int migrate(DataSource dataSource) {
        Objects.requireNonNull(dataSource, "dataSource");
        if (!config.enabled()) {
            return 0;
        }
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations(config.locations().toArray(String[]::new))
                .outOfOrder(config.outOfOrder())
                .cleanDisabled(config.cleanDisabled())
                .load();
        return flyway.migrate().migrationsExecuted;
    }

    public AppConfig.FlywayConfig config() {
        return config;
    }
}
