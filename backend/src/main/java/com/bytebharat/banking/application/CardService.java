package com.bytebharat.banking.application;

import com.bytebharat.banking.model.BankingModels.BankCard;
import com.bytebharat.banking.port.out.CoreBankingPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CardService {
    private final CoreBankingPort core;

    public CardService(CoreBankingPort core) { this.core = core; }

    public List<BankCard> cards(String userId) { return core.dashboard(userId).cards(); }
    public BankCard setFrozen(String userId,String cardId, boolean frozen) { return core.setCardFrozen(userId,cardId, frozen); }
}
