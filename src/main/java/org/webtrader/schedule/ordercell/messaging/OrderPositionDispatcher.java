package org.webtrader.schedule.ordercell.messaging;

import org.json.JSONObject;
import org.webtrader.schedule.ordercell.orders.OrderPosition;

import java.util.List;

public class OrderPositionDispatcher extends AbstractDispatcher
{
    private final List<OrderPosition> positions;

    public OrderPositionDispatcher(List<OrderPosition> positions)
    {
        this.positions = positions;
    }

    @Override
    protected String getEndpointPath()
    {
        return "/api/v1/demon/refresh-orders-list/";
    }

    @Override
    protected String buildRequestBody()
    {
        // Можно отправлять список заказов одним запросом, либо оставить цикл как раньше
        if (positions.size() == 1) {
            return buildSingle(positions.get(0));
        }

        // Или собрать массив JSON и вернуть
        // Но пока оставим один, как в старой реализации
        return buildSingle(positions.get(0));
    }

    private String buildSingle( OrderPosition position )
    {
        JSONObject body = new JSONObject();
        body.put("channelName", position.channelName());
        body.put("eventName", position.eventName());
        body.put("programName", position.programName());
        body.put("eventType", position.eventType());
        body.put("id", position.orderId());

        JSONObject data = new JSONObject();
        data.put("dynamic_profit_loss", position.dynamicProfitLoss());
        body.put("data", data);

        return body.toString();
    }
}
