package org.webtrader.schedule.ordercell.messaging;

import org.webtrader.schedule.ordercell.config.Config;
import org.webtrader.schedule.ordercell.log.LogConsole;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public abstract class AbstractDispatcher
{
    protected final Config config = Config.getConfig();
    private String cachedURL;

    public final void dispatch()
    {
        try
        {
            String url = createURL();
            String body = buildRequestBody();
            sendPostRequest(url, body);
        }
        catch (Exception e)
        {
            LogConsole.print("Dispatcher error: " + e.getMessage());
        }
    }

    protected abstract String buildRequestBody();

    protected abstract String getEndpointPath(); // example: "/api/v1/demon/refresh-orders-list/"

    private String createURL()
    {
        if ( cachedURL != null ) return cachedURL;

        cachedURL = "http://" + config.getProperty("ACCOUNT_RECALCULATOR_HOST") + ":" +
                config.getProperty("ACCOUNT_RECALCULATOR_PORT") +
                getEndpointPath() +
                config.getProperty("ACCOUNT_RECALCULATOR_TOKEN");

        return cachedURL;
    }

    private void sendPostRequest( String url, String jsonBody ) throws Exception
    {
        URL endpoint = new URL( url );
        HttpURLConnection connection = (HttpURLConnection) endpoint.openConnection();
        connection.setRequestMethod( "POST" );
        connection.setRequestProperty( "Content-Type", "application/json" );
        connection.setDoOutput( true );

        try ( OutputStream os = connection.getOutputStream() ) {
            byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int code = connection.getResponseCode();
        if ( code != 200 && code != 201 ) {
            throw new Exception( "HTTP error code: " + code );
        }

        connection.disconnect();
    }
}
