package org.webtrader.schedule.ordercell.accounts;

import java.util.Set;

public record Account
        (
            Set<Long> accountIDs,
            String programName
        ) {}
