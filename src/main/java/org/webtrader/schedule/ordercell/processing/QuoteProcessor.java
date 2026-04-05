package org.webtrader.schedule.ordercell.processing;

import org.webtrader.schedule.ordercell.accounts.Account;
import org.webtrader.schedule.ordercell.accounts.AccountCollector;
import org.webtrader.schedule.ordercell.log.Log;
import org.webtrader.schedule.ordercell.models.Quote;
import org.webtrader.schedule.ordercell.messaging.BalancePanelDispatcher;
import org.webtrader.schedule.ordercell.messaging.OrderPositionDispatcher;
import org.webtrader.schedule.ordercell.orders.OrderPosition;
import org.webtrader.schedule.ordercell.orders.OrderPositionFetcher;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class QuoteProcessor implements Runnable
{
    private final BlockingQueue<Quote> quoteQueue = new LinkedBlockingQueue<>(10_000);
    private final OrderPositionFetcher fetcher;
    private final AccountCollector accountCollector;

    public QuoteProcessor(Connection connection)
    {
        this.fetcher = new OrderPositionFetcher(connection);
        this.accountCollector = new AccountCollector();

        Thread thread = new Thread(this, "QuoteProcessor-Thread");
        thread.setDaemon(true);
        thread.start();
    }

    public void enqueueQuote(Quote quote)
    {
//        if ( !Objects.equals(quote.symbol(), "ENSUSDT") ) return;

        boolean added = quoteQueue.offer(quote);
        if (!added)
        {
            System.out.println("Queue is full, dropping quote: " + quote);
        }
    }

    @Override
    public void run()
    {
        while (true)
        {
            try
            {
                Quote quote = quoteQueue.take();
                processQuote(quote);
            }
            catch (Exception e)
            {
                Log.write("QuoteProcessor error: " + e.getMessage());
            }
        }
    }

    private void processQuote(Quote quote)
    {
        try
        {
            List<OrderPosition> positions = fetcher.fetchPositions(quote);

            if (positions.isEmpty())
            {
                return;
            }

            Account account = accountCollector.mapToAccount(positions);

            new OrderPositionDispatcher(positions).dispatch();

            new BalancePanelDispatcher(new ArrayList<>(account.accountIDs())).dispatch();
        }
        catch (Exception e)
        {
            Log.write("Error processing quote in background: " + e.getMessage());
        }
    }
}
