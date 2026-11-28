package com.bytebharat.banking.application;

import com.bytebharat.banking.model.BankingModels.DashboardResponse;
import com.bytebharat.banking.port.out.CoreBankingPort;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final CoreBankingPort core;

    public DashboardService(CoreBankingPort core) { this.core = core; }

    public DashboardResponse dashboard(String userId) { return core.dashboard(userId); }
}
