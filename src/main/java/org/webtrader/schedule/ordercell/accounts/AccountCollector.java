package org.webtrader.schedule.ordercell.accounts;

import org.webtrader.schedule.ordercell.orders.OrderPosition;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AccountCollector
{
    public Account mapToAccount( List<OrderPosition> positions )
    {
        Set<Long> accountIDs = positions.stream()
                .map( OrderPosition::accountID )
                .collect(Collectors.toSet());

        String programName = positions.isEmpty()
                ? "Unknown"
                : positions.get(0).programName(); // Предполагается, что programName одинаковый

        return new Account( accountIDs, programName );
    }
}
