package org.webtrader.schedule.ordercell.observers;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;
import org.webtrader.schedule.ordercell.config.Config;
import org.webtrader.schedule.ordercell.log.LogConsole;
import org.webtrader.schedule.ordercell.models.Quote;

import java.net.URI;
import java.net.URISyntaxException;

public class QuoteObserver extends WebSocketClient
{
    private static final String HOST = Config.getConfig().getProperty( "QUOTATION_INFORMER_HOST" );
    private static final String PORT = Config.getConfig().getProperty( "QUOTATION_INFORMER_PORT" );

    private final QuoteListener quoteListener;

    private volatile boolean alive = false;

    public QuoteObserver( QuoteListener quoteListener )
    {
        super( createURI() );
        this.quoteListener = quoteListener;
    }

    private static URI createURI()
    {
        try
        {
            return new URI("ws://" + HOST + ":" + PORT + "/");
        }
        catch ( URISyntaxException e )
        {
            throw new RuntimeException( "Unable to create URI instance", e );
        }
    }

    @Override
    public void onOpen( ServerHandshake handshakedata )
    {
        LogConsole.print( "Informer connected OK" );
        alive = true;
    }

    @Override
    public void onMessage( String message )
    {
        Quote quote = parseQuote( message );
        quoteListener.onQuoteReceived( quote );
    }

    private Quote parseQuote( String message )
    {
        JSONObject json = new JSONObject( message );
        return Quote.fromJson( json );
    }


    @Override
    public void onClose( int code, String reason, boolean remote )
    {
        LogConsole.print( "QuoteObserver connection CLOSED: " + reason );
        alive = false;
    }

    @Override
    public void onError( Exception ex )
    {
        LogConsole.print( "QuoteObserver ERROR: " + ex.getMessage() );
        alive = false;
    }

    public boolean isAlive()
    {
        return alive && this.isOpen();
    }
}
