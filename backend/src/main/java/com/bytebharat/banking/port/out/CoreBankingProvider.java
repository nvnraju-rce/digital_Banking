package com.bytebharat.banking.port.out;

import com.bytebharat.banking.payment.port.out.AccountLedgerPort;

/** A selectable core banking implementation, such as the local database or a host-system adapter. */
public interface CoreBankingProvider extends CoreBankingPort, AccountLedgerPort {
    String type();
}
