package mg.smartcity.core.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import mg.smartcity.core.config.AppConfig;
import mg.smartcity.core.db.DataSourceProvider;
import mg.smartcity.core.db.MigrationRunner;

import javax.sql.DataSource;

/** Initializes shared application infrastructure once per web application. */
@WebListener
public final class AppStartupListener implements ServletContextListener {
    private volatile DataSourceProvider dataSourceProvider;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        AppConfig config = AppConfig.load();
        context.setAttribute(AppConfig.CONTEXT_ATTRIBUTE, config);

        if (!config.database().enabled()) {
            context.log("Smart City started with database disabled.");
            return;
        }

        DataSourceProvider provider = null;
        try {
            provider = new DataSourceProvider(config.database());
            MigrationRunner migrationRunner = new MigrationRunner(config.flyway());
            migrationRunner.migrate(provider.dataSource());
            dataSourceProvider = provider;

            context.setAttribute(DataSourceProvider.CONTEXT_ATTRIBUTE, provider);
            context.setAttribute(MigrationRunner.CONTEXT_ATTRIBUTE, migrationRunner);
            context.setAttribute(DataSource.class.getName(), provider.dataSource());
        } catch (RuntimeException exception) {
            if (provider != null) {
                provider.close();
            }
            dataSourceProvider = null;
            context.removeAttribute(DataSourceProvider.CONTEXT_ATTRIBUTE);
            context.removeAttribute(MigrationRunner.CONTEXT_ATTRIBUTE);
            context.removeAttribute(DataSource.class.getName());
            // Do not include configuration values or driver messages in application logs.
            throw new IllegalStateException("Smart City database startup failed.", exception);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        DataSourceProvider provider = dataSourceProvider;
        dataSourceProvider = null;
        if (provider != null) {
            provider.close();
        }

        ServletContext context = event.getServletContext();
        context.removeAttribute(DataSourceProvider.CONTEXT_ATTRIBUTE);
        context.removeAttribute(MigrationRunner.CONTEXT_ATTRIBUTE);
        context.removeAttribute(DataSource.class.getName());
        context.removeAttribute(AppConfig.CONTEXT_ATTRIBUTE);
    }

    public static AppConfig config(ServletContext context) {
        return requiredAttribute(context, AppConfig.CONTEXT_ATTRIBUTE, AppConfig.class);
    }

    public static DataSource dataSource(ServletContext context) {
        return requiredAttribute(context, DataSource.class.getName(), DataSource.class);
    }

    public static DataSourceProvider dataSourceProvider(ServletContext context) {
        return requiredAttribute(context, DataSourceProvider.CONTEXT_ATTRIBUTE, DataSourceProvider.class);
    }

    public static MigrationRunner migrationRunner(ServletContext context) {
        return requiredAttribute(context, MigrationRunner.CONTEXT_ATTRIBUTE, MigrationRunner.class);
    }

    private static <T> T requiredAttribute(ServletContext context, String name, Class<T> type) {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null");
        }
        Object value = context.getAttribute(name);
        if (!type.isInstance(value)) {
            throw new IllegalStateException("Application context attribute is unavailable: " + name);
        }
        return type.cast(value);
    }
}
