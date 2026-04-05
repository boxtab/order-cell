package org.webtrader.schedule.ordercell.app;

import org.webtrader.schedule.ordercell.processing.QuoteProcessor;
import org.webtrader.schedule.ordercell.databases.DBConnection;
import org.webtrader.schedule.ordercell.observers.QuoteListener;

import java.sql.Connection;
import java.sql.SQLException;

public class App
{
    private final QuoteListener listener;

    private final AppLifecycleManager lifecycle;

    public App() throws SQLException
    {
        Connection dbConnection = DBConnection.getConnection();
        QuoteProcessor processor = new QuoteProcessor( dbConnection );

        this.listener = new QuoteListener( processor );
        this.lifecycle = new AppLifecycleManager( dbConnection );
    }

    public void start()
    {
        lifecycle.start( listener );
    }
}
