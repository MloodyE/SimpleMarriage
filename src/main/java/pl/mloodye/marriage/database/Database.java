package pl.mloodye.marriage.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.Getter;
import pl.mloodye.marriage.shared.logger.FastLogger;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;

public class Database {

    private HikariDataSource dataSource;
    @Getter private DatabaseType databaseType;

    public void connectMySQL(String host, int port, String base, String user, String password) {
        this.databaseType = DatabaseType.MYSQL;
        if (user.isEmpty() || password.isEmpty()) {
            FastLogger.error(user.isEmpty() ? "[Database] Nazwa użytkownika nie może być pusta!" : "[Database] Hasło nie może być puste!");
            return;
        }

        final HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + base + "?useSSL=false&characterEncoding=UTF-8&serverTimezone=Europe/Warsaw");
        config.setUsername(user);
        config.setPassword(password);

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(10_000);
        config.setIdleTimeout(600_000);
        config.setMaxLifetime(1_800_000);
        config.setConnectionTestQuery("SELECT 1");

        config.addDataSourceProperty("cachePrepStmts", true);
        config.addDataSourceProperty("prepStmtCacheSize", 250);
        config.addDataSourceProperty("prepStmtCacheSqlLimit", 2048);
        config.addDataSourceProperty("useServerPrepStmts", true);

        this.dataSource = new HikariDataSource(config);
    }

    public void connectH2(File dataFolder) {
        this.databaseType = DatabaseType.H2;
        if (!dataFolder.exists()) dataFolder.mkdirs();

        final HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:file:" + dataFolder.getAbsolutePath() + "/database;MODE=MySQL;AUTO_SERVER=FALSE;NON_KEYWORDS=VALUE");
        config.setDriverClassName("org.h2.Driver");
        config.setUsername("sa");
        config.setPassword("");

        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(10_000);
        config.setConnectionTestQuery("SELECT 1");

        this.dataSource = new HikariDataSource(config);
    }

    public Connection getConnection() {
        try {
            return this.dataSource.getConnection();
        } catch (SQLException exception) {
            FastLogger.error("[Database] Błąd połączenia: " + exception.getMessage());
            return null;
        }
    }

    public boolean isConnected() {
        try (Connection connection = this.dataSource.getConnection()) {
            return connection.isValid(2);
        } catch (Exception e) {
            return false;
        }
    }

    public void disconnect() {
        if (this.dataSource != null && !this.dataSource.isClosed()) {
            this.dataSource.close();
        }
    }

}
