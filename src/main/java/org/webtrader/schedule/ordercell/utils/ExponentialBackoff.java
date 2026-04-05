package org.webtrader.schedule.ordercell.utils;

public class ExponentialBackoff
{
    private final int baseDelay;
    private final int maxDelay;
    private int attempt = 0;

    public ExponentialBackoff( int baseDelay, int maxDelay )
    {
        this.baseDelay = baseDelay;
        this.maxDelay = maxDelay;
    }

    public int getNextDelay()
    {
        return Math.min(baseDelay * (int)Math.pow(2, attempt), maxDelay);
    }

    public void increaseAttempt()
    {
        attempt++;
    }

    public void reset()
    {
        attempt = 0;
    }

    public void sleep()
    {
        try
        {
            Thread.sleep( getNextDelay() );
        }
        catch (InterruptedException ignored)
        {
            Thread.currentThread().interrupt();
        }
    }
}
