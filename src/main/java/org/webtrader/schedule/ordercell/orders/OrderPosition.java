package org.webtrader.schedule.ordercell.orders;

public record OrderPosition
        (
            long accountID,
            String channelName,
            String eventName,
            String eventType,
            long orderId,
            double dynamicProfitLoss,
            String programName
        ) {}
