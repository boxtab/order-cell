package org.webtrader.schedule.ordercell.observers;

import org.webtrader.schedule.ordercell.log.Log;
import org.webtrader.schedule.ordercell.log.LogConsole;

public class QuoteObserverWatchdog implements Runnable
{
    private QuoteObserver client;

    private final QuoteListener listener;

    public QuoteObserverWatchdog( QuoteListener listener )
    {
        this.listener = listener;
    }

    @SuppressWarnings({"InfiniteLoopStatement", "CallToThreadSleepInLoop"})
    @Override
    public void run()
    {
        while ( true )
        {
            try
            {
                if ( client == null || !client.isAlive() )
                {
                    LogConsole.print( "Trying to connect a web socket server..." );
//                    Log.write( "Trying to connect a web socket server..." );

                    client = new QuoteObserver( this.listener );
                    client.connect();
                }

                // noinspection BusyWait
                Thread.sleep(1000);
            }
            catch ( Exception e )
            {
                Log.write( "Watchdog error: " + e.getMessage() );
            }
        }
    }
}
