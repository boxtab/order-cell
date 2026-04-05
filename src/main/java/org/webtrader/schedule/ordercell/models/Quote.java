package org.webtrader.schedule.ordercell.models;

import org.json.JSONObject;

public record Quote( String symbol, double bid, double ask )
{
    public static Quote fromJson( JSONObject json )
    {
        return new Quote(
                json.getString("symbol"),
                json.getDouble("bid_price"),
                json.getDouble("ask_price")
        );
    }
}
