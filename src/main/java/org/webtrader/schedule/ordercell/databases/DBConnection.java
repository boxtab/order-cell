package org.webtrader.schedule.ordercell.databases;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.webtrader.schedule.ordercell.config.Config;
import org.webtrader.schedule.ordercell.log.Log;
import org.webtrader.schedule.ordercell.utils.ExponentialBackoff;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class DBConnection
{
    private static final ExponentialBackoff connectionBackoff = new ExponentialBackoff(1_000, 60_000);

    private static HikariDataSource dataSource;

    static {
        initializeDataSource();
    }

    private static void initializeDataSource()
    {
        while (true)
        {
            try
            {
                Config config = getConfig();
                HikariConfig hikariConfig = new HikariConfig();

                hikariConfig.setJdbcUrl( createJdbcUrl(config) );
                hikariConfig.setUsername( config.getProperty( "DATABASE_USERNAME" ) );
                hikariConfig.setPassword( config.getProperty( "DATABASE_PASSWORD" ) );

                hikariConfig.addDataSourceProperty( "cachePrepStmts", "true" );
                hikariConfig.addDataSourceProperty( "prepStmtCacheSize", "250" );
                hikariConfig.addDataSourceProperty( "prepStmtCacheSqlLimit", "2048" );

                // Важные настройки для работы с временно недоступной БД
                hikariConfig.setConnectionTimeout( 10_000 ); // 10 секунд на попытку подключения
                hikariConfig.setInitializationFailTimeout( -1 ); // Бесконечные попытки инициализации
                hikariConfig.setPoolName( "WebTraderDBPool" );

                dataSource = new HikariDataSource(hikariConfig);

                // Проверяем соединение
                try (Connection conn = dataSource.getConnection()) {
                    conn.isValid(5); // 5 секунд timeout для проверки
                }

                Log.write( "HikariCP connection pool successfully initialized" );
                connectionBackoff.reset();
                break;
            }
            catch (Exception e)
            {
                Log.write("Error initializing HikariCP: " + e.getMessage() +
                        ". Retrying in " + connectionBackoff.getNextDelay()/1000 + " seconds...");
                connectionBackoff.sleep();
                connectionBackoff.increaseAttempt();
            }
        }
    }

    public static Connection getConnection() throws SQLException
    {
        while ( true )
        {
            try
            {
                return dataSource.getConnection();
            }
            catch ( SQLException e )
            {
                Log.write( "Failed to get database connection: " + e.getMessage() +
                        ". Retrying in " + connectionBackoff.getNextDelay()/1000 + " seconds...");
                connectionBackoff.sleep();
                connectionBackoff.increaseAttempt();
            }
        }
    }

    private static String createJdbcUrl( Config config )
    {
        return "jdbc:mariadb://" +
                config.getProperty( "DATABASE_HOST" ) + ":" +
                config.getProperty( "DATABASE_PORT" ) + "/" +
                config.getProperty( "DATABASE_NAME" ) +
                "?allowPublicKeyRetrieval=true&useSSL=false";
    }

    private static Config getConfig() throws Exception
    {
        try
        {
            return Config.getConfig();
        }
        catch ( Exception e )
        {
            throw new Exception( "Unable to get Config: ", e );
        }
    }
}
