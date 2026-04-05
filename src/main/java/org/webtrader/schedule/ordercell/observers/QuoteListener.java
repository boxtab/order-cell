package org.webtrader.schedule.ordercell.observers;

import org.webtrader.schedule.ordercell.models.Quote;
import org.webtrader.schedule.ordercell.processing.QuoteProcessor;

public class QuoteListener
{
    private final QuoteProcessor processor;

    public QuoteListener( QuoteProcessor processor )
    {
        this.processor = processor;
    }

    public void onQuoteReceived( Quote quote )
    {
        processor.enqueueQuote( quote );
    }
}
