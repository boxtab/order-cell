package org.webtrader.schedule.ordercell;

import org.webtrader.schedule.ordercell.app.App;
import org.webtrader.schedule.ordercell.log.Log;
import org.webtrader.schedule.ordercell.log.LogConsole;
import org.webtrader.schedule.ordercell.utils.ExponentialBackoff;

public class Main
{
    private static final ExponentialBackoff backoff = new ExponentialBackoff(5_000, 240_000);

    public static void main(String[] args)
    {
        LogConsole.print( "Starting application..." );

        while (true)
        {
            try
            {
                App app = new App();
                app.start();

                LogConsole.print( "Application stopped unexpectedly. Restarting..." );
                backoff.increaseAttempt();
                backoff.sleep();
            }
            catch ( Exception e )
            {
                Log.write( "Startup failure: " + e.getMessage() );
                backoff.increaseAttempt();
                backoff.sleep();
            }
        }
    }
}
