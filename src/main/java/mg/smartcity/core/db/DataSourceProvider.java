package mg.smartcity.core.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import mg.smartcity.core.config.AppConfig;

import javax.sql.DataSource;
import java.util.Objects;

/** Creates and owns the application's single shared connection pool. */
public final class DataSourceProvider implements AutoCloseable {
    public static final String CONTEXT_ATTRIBUTE = DataSourceProvider.class.getName();

    private final HikariDataSource dataSource;

    public DataSourceProvider(AppConfig.DatabaseConfig config) {
        Objects.requireNonNull(config, "config");
        if (!config.enabled()) {
            throw new IllegalArgumentException("Cannot create a data source while the database is disabled.");
        }

        HikariConfig hikari = new HikariConfig();
        hikari.setPoolName("smartcity-db");
        hikari.setJdbcUrl(config.url());
        hikari.setUsername(config.username());
        hikari.setPassword(config.password());
        hikari.setMaximumPoolSize(config.maximumPoolSize());
        hikari.setMinimumIdle(config.minimumIdle());
        // A positive initialization timeout makes a bad URL/credential fail during startup.
        hikari.setInitializationFailTimeout(10_000L);
        this.dataSource = new HikariDataSource(hikari);
    }

    /** Returns the shared DataSource; callers must not close it. */
    public DataSource dataSource() {
        return dataSource;
    }

    public boolean isClosed() {
        return dataSource.isClosed();
    }

    @Override
    public void close() {
        dataSource.close();
    }
}
