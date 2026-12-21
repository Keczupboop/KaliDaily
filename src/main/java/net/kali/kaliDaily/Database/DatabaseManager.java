package net.kali.kaliDaily.Database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.kali.kaliDaily.KaliDaily;

import java.io.File;
import java.sql.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class DatabaseManager {
    private final KaliDaily plugin;

    private HikariDataSource dataSource;
    private ExecutorService databaseExecutor;

    public DatabaseManager(KaliDaily plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        if (dataSource == null || dataSource.isClosed()) {
            try {
                connect();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void connect() throws SQLException {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        File databaseFile = new File(
                plugin.getDataFolder(),
                "database.db"
        );

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:sqlite:" + databaseFile.getAbsolutePath());
        config.setDriverClassName("org.sqlite.JDBC");

        //ZOBACZYC CZY NIE LEPIEJ BEDZIE 3
        config.setMaximumPoolSize(1);
        config.setPoolName("KaliDailyPool");

        dataSource = new HikariDataSource(config);

        databaseExecutor = Executors.newSingleThreadExecutor();

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("PRAGMA journal_mode=WAL");
            statement.execute("PRAGMA foreign_keys=ON");
            statement.execute("PRAGMA busy_timeout=5000");
        }

        createTables();
    }

    public void close() {
        databaseExecutor.shutdown();
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    private void createTables() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS players (
                uuid TEXT NOT NULL,
                last_collection_at DATETIME(0),
                streak INTEGER DEFAULT 0,
                max_streak INTEGER DEFAULT 0,
                current_day INTEGER DEFAULT 1,
                PRIMARY KEY (uuid)
            )
            """;

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);
        }
    }

    public void executeAsync(String sql, Object... params) {
        CompletableFuture.runAsync(() -> {
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                setParams(ps, params);
                ps.executeUpdate();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public CompletableFuture<Void> queryAsync(String sql, Consumer<ResultSet> consumer, Object... params) {
        return CompletableFuture.runAsync(() -> {
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                setParams(ps, params);

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    consumer.accept(rs);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, databaseExecutor);
    }

    private void setParams(PreparedStatement ps, Object... params) throws Exception {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
