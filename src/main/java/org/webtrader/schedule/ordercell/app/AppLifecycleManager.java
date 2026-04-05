package org.webtrader.schedule.ordercell.app;

import org.webtrader.schedule.ordercell.log.Log;
import org.webtrader.schedule.ordercell.log.LogConsole;
import org.webtrader.schedule.ordercell.observers.QuoteListener;
import org.webtrader.schedule.ordercell.observers.QuoteObserverWatchdog;

import java.sql.Connection;
import java.sql.SQLException;

public class AppLifecycleManager
{
    private final Connection dbConnection;

    public AppLifecycleManager( Connection dbConnection )
    {
        this.dbConnection = dbConnection;
    }

    public void start( QuoteListener listener )
    {
        startWatchdog( listener );
        addShutdownHook();
    }

    private void startWatchdog( QuoteListener listener )
    {
        QuoteObserverWatchdog watchdog = new QuoteObserverWatchdog( listener );
        Thread watchdogThread = new Thread( watchdog );
        watchdogThread.setDaemon( false );
        watchdogThread.start();
    }

    private void addShutdownHook()
    {
        Runtime.getRuntime().addShutdownHook( new Thread( this::cleanup ) );
    }

    private void cleanup()
    {
        try
        {
            if ( dbConnection != null && !dbConnection.isClosed() )
            {
                dbConnection.close();
                LogConsole.print( "Database connection closed" );
//                Log.write( "Database connection closed" );
            }
        } catch ( SQLException e ) {
            Log.write( "Error closing database connection: " + e.getMessage() );
        }
    }
}
