package org.webtrader.schedule.ordercell.utils;

import org.webtrader.schedule.ordercell.log.LogConsole;
import org.webtrader.schedule.ordercell.models.Quote;
import org.webtrader.schedule.ordercell.orders.OrderPosition;

import java.util.List;

public class QuoteProcessorDebugUtils
{
    @SuppressWarnings("unused")
    public static void printOrderPositions(Quote quote, List<OrderPosition> positions )
    {
        LogConsole.print( "Order Positions for " + quote.symbol() + ":" );

        for ( OrderPosition position : positions )
        {
            LogConsole.print( String.format(
                    "Channel: %s | Event: %s | Type: %s | Order ID: %d | Profit/Loss: %.2f | Program: %s%n",
                    position.channelName(),
                    position.eventName(),
                    position.eventType(),
                    position.orderId(),
                    position.dynamicProfitLoss(),
                    position.programName()
            ));
        }
    }

    @SuppressWarnings("unused")
    public static void printQuoteDetails( Quote quote )
    {
        LogConsole.print( String.format(
                "Received quote: Symbol = %s, Bid = %.6f, Ask = %.6f%n",
                quote.symbol(),
                quote.bid(),
                quote.ask()
        ));
    }
}
