package org.webtrader.schedule.ordercell.messaging;

import org.json.JSONObject;

import java.util.List;

public class BalancePanelDispatcher extends AbstractDispatcher
{
    private final List<Long> accountIDs;

    public BalancePanelDispatcher(List<Long> accountIDs)
    {
        this.accountIDs = accountIDs;
    }

    @Override
    protected String getEndpointPath()
    {
        return "/api/v1/demon/refresh-balance-panel/";
    }

    @Override
    protected String buildRequestBody()
    {
        JSONObject json = new JSONObject();
        json.put("accountIDs", accountIDs);
        json.put("programName", "OrderCell.jar");
        return json.toString();
    }
}
