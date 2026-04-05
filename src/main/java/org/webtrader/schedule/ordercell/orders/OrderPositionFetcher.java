package org.webtrader.schedule.ordercell.orders;

import org.webtrader.schedule.ordercell.log.Log;
import org.webtrader.schedule.ordercell.log.LogConsole;
import org.webtrader.schedule.ordercell.models.Quote;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderPositionFetcher
{
    private final Connection connection;

    private static final String EVENT_NAME = "eventOrder";
    private static final String EVENT_TYPE = "update";
    private static final String PROGRAM_NAME = "OrderCell.jar";

    public OrderPositionFetcher( Connection connection )
    {
        this.connection = connection;
    }

    public List<OrderPosition> fetchPositions( Quote quote )
    {
        try ( PreparedStatement stmt = prepareStatement( quote );
             ResultSet rs = stmt.executeQuery() )
        {
            return mapResultSet( rs );
        }
        catch ( SQLException e )
        {
            LogConsole.print( "SQL error while fetching positions for symbol '" + quote.symbol() + "': " + e.getMessage() );
            return List.of();  // Безопаснее вернуть пустой список, чем `null`
        }
    }

    private PreparedStatement prepareStatement( Quote quote ) throws SQLException
    {
        PreparedStatement stmt = connection.prepareStatement( getQuery() );

        stmt.setDouble( 1, quote.bid() );
        stmt.setDouble( 2, quote.ask() );
        stmt.setString( 3, quote.symbol() );

        return stmt;
    }

    private String getQuery()
    {
        return """
            SELECT
                `accounts`.`id` AS `accountID`,
                `accounts`.`uuid` AS channelName,
                `orders`.`id` AS orderID,
                 CAST( CASE
                     WHEN `orders`.`type` = 0 THEN
                         (? * `orders`.`open_rate` - `orders`.`open_price` * `orders`.`open_rate`)
                         * `orders`.`lots` * `orders`.`units` - `orders`.`commission`
                     ELSE
                         (`orders`.`open_price` * `orders`.`open_rate` - ? * `orders`.`open_rate`)
                         * `orders`.`lots` * `orders`.`units` - `orders`.`commission`
                 END AS FLOAT) AS dynamicProfitLoss
            FROM `orders`
            INNER JOIN `quote` ON `quote`.id = `orders`.`quote_id`
            INNER JOIN `accounts` ON `accounts`.id = `orders`.`account_id`
            WHERE `orders`.`state` = 1
              AND `orders`.`deleted_at` is null
              AND `accounts`.`deleted_at` is null
              AND `quote`.`symbol` = ?;
            """;
    }

    private List<OrderPosition> mapResultSet( ResultSet rs ) throws SQLException
    {
        List<OrderPosition> positions = new ArrayList<>();

        while ( rs.next() )
        {
            positions.add(
                    new OrderPosition
                            (
                                rs.getLong( "accountID" ),
                                rs.getString("channelName"),
                                EVENT_NAME,
                                EVENT_TYPE,
                                rs.getLong("orderID"),
                                rs.getDouble("dynamicProfitLoss"),
                                PROGRAM_NAME
                            )
            );
        }

        return positions;
    }
}
