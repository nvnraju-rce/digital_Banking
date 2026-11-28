package com.bytebharat.banking.core;

import com.bytebharat.banking.auth.DigitalUserRepository;
import com.bytebharat.banking.auth.DigitalUser;
import com.bytebharat.banking.auth.AuthModels;
import com.bytebharat.banking.model.BankingModels.*;
import com.bytebharat.banking.model.ProductModels.CasaRequest;
import com.bytebharat.banking.persistence.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CoreBankingService {
    private final BankAccountRepository accounts;
    private final BankTransactionRepository transactions;
    private final BankCardRepository cards;
    private final DigitalUserRepository users;

    public CoreBankingService(BankAccountRepository accounts, BankTransactionRepository transactions,
                              BankCardRepository cards, DigitalUserRepository users) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.cards = cards;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(String owner) {
        DigitalUser user = user(owner);
        List<Transaction> recent = transactions.findTop30ByOwnerUserIdOrderByOccurredAtDesc(owner)
                .stream().map(CoreBankingService::transaction).toList();
        AuthModels.UserDetails details = user.toUserDetails();
        Profile profile = new Profile(user.getName(), details.initials(), details.customerId(), details.memberSince());
        return new DashboardResponse(profile,
                accounts.findAllByOwnerUserIdOrderById(owner).stream().map(CoreBankingService::account).toList(),
                recent,
                cards.findAllByOwnerUserIdOrderById(owner).stream().map(CoreBankingService::card).toList(),
                insights(owner), now());
    }

    @Transactional
    public Account openAccount(String owner, CasaRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()
                || request.openingBalance() == null || request.openingBalance().signum() < 0
                || !("Savings".equalsIgnoreCase(request.type()) || "Current".equalsIgnoreCase(request.type()))) {
            throw bad("Enter a valid account name, account type and non-negative opening balance.");
        }
        user(owner);
        String id = "ACC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
        String type = request.type().substring(0, 1).toUpperCase(Locale.ROOT)
                + request.type().substring(1).toLowerCase(Locale.ROOT);
        BankAccountRecord saved = accounts.save(new BankAccountRecord(id, owner, request.name().trim(), type,
                "•••• " + id.substring(id.length() - 4), request.openingBalance().setScale(2, RoundingMode.HALF_UP),
                "INR", "ACTIVE"));
        if (saved.getBalance().signum() > 0) saveTransaction(owner, id, "Account opened", "Account", saved.getBalance(), "Opening balance");
        return account(saved);
    }

    @Transactional
    public Account updateAccount(String owner, String accountId, String name) {
        if (name == null || name.isBlank() || name.trim().length() > 120) throw bad("Enter an account name up to 120 characters.");
        BankAccountRecord record = ownedAccount(owner, accountId, true);
        record.setName(name.trim());
        return account(record);
    }

    @Transactional(readOnly = true)
    public Account accountDetails(String owner, String id) {
        return account(ownedAccount(owner, id, false));
    }

    @Transactional(readOnly = true)
    public AccountStatement accountStatement(String owner, String id) {
        BankAccountRecord record = ownedAccount(owner, id, false);
        List<Transaction> entries = transactions.findAllByOwnerUserIdAndAccountIdOrderByOccurredAtDesc(owner, id)
                .stream().map(CoreBankingService::transaction).toList();
        return new AccountStatement(account(record), entries);
    }

    @Transactional
    public TransferResponse transfer(String owner, TransferRequest request) {
        if (request == null || request.sourceAccountId() == null || request.destinationAccountId() == null || request.amount() == null) {
            throw bad("Choose two accounts and enter an amount.");
        }
        BigDecimal amount;
        try { amount = request.amount().setScale(2, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException error) { throw bad("Amount can have at most two decimal places."); }
        if (amount.signum() <= 0) throw bad("Amount must be greater than zero.");
        if (request.sourceAccountId().equals(request.destinationAccountId())) throw bad("Choose two different accounts.");
        String memo = request.memo() == null || request.memo().isBlank() ? "Account transfer" : request.memo().trim();
        if (memo.length() > 80) throw bad("Memo must be 80 characters or fewer.");
        // Lock in a stable order so simultaneous A→B and B→A transfers cannot deadlock.
        String firstId = request.sourceAccountId().compareTo(request.destinationAccountId()) < 0
                ? request.sourceAccountId() : request.destinationAccountId();
        String secondId = firstId.equals(request.sourceAccountId())
                ? request.destinationAccountId() : request.sourceAccountId();
        BankAccountRecord first = ownedAccount(owner, firstId, true);
        BankAccountRecord second = ownedAccount(owner, secondId, true);
        BankAccountRecord from = first.getId().equals(request.sourceAccountId()) ? first : second;
        BankAccountRecord to = first.getId().equals(request.destinationAccountId()) ? first : second;
        if (from.getBalance().compareTo(amount) < 0) throw bad("The account has insufficient funds.");
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accounts.saveAll(List.of(from, to));
        OffsetDateTime at = now();
        saveTransaction(owner, from.getId(), "Transfer to " + to.getName(), "Transfer", amount.negate(), memo, at);
        saveTransaction(owner, to.getId(), "Transfer from " + from.getName(), "Transfer", amount, memo, at);
        return new TransferResponse("Transfer recorded in your account database. No real funds moved.", true, dashboard(owner));
    }

    @Transactional
    public BankCard setCardFrozen(String owner, String id, boolean frozen) {
        BankCardRecord record = cards.findByIdAndOwnerUserId(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found."));
        record.setFrozen(frozen);
        return card(record);
    }

    @Transactional
    public void debitForPayment(String owner, String accountId, BigDecimal amount, BigDecimal fee, String category, String memo) {
        BankAccountRecord record = ownedAccount(owner, accountId, true);
        BigDecimal safeFee = fee == null ? BigDecimal.ZERO : fee;
        if (amount == null || amount.signum() <= 0 || safeFee.signum() < 0) throw bad("Payment amount or fee is invalid.");
        BigDecimal total = amount.add(safeFee);
        if (record.getBalance().compareTo(total) < 0) throw bad("Insufficient funds including applicable payment fees.");
        record.setBalance(record.getBalance().subtract(total));
        OffsetDateTime at = now();
        saveTransaction(owner, accountId, category, category, amount.negate(), memo, at);
        if (safeFee.signum() > 0) saveTransaction(owner, accountId, "Payment fee", "Fee", safeFee.negate(), category, at);
    }

    @Transactional
    public void reserveForDeposit(String owner, String accountId, BigDecimal amount) {
        BankAccountRecord record = ownedAccount(owner, accountId, true);
        if (amount == null || amount.signum() <= 0 || record.getBalance().compareTo(amount) < 0) {
            throw bad("Deposit principal must be positive and within the available account balance.");
        }
        record.setBalance(record.getBalance().subtract(amount));
        saveTransaction(owner, accountId, "Fixed deposit opened", "Deposit", amount.negate(), "Deposit funding");
    }

    private Insights insights(String owner) {
        OffsetDateTime from = YearMonth.now(ZoneId.of("Asia/Kolkata")).atDay(1)
                .atStartOfDay(ZoneId.of("Asia/Kolkata")).toOffsetDateTime();
        List<BankTransactionRecord> month = transactions.findAllByOwnerUserIdAndOccurredAtGreaterThanEqualOrderByOccurredAtDesc(owner, from);
        Set<String> nonSpend = Set.of("Transfer", "Deposit", "Savings", "Account");
        Map<String, BigDecimal> totals = month.stream().filter(t -> t.getAmount().signum() < 0 && !nonSpend.contains(t.getCategory()))
                .collect(Collectors.groupingBy(BankTransactionRecord::getCategory,
                        Collectors.mapping(t -> t.getAmount().abs(), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        List<CategorySpend> categories = totals.entrySet().stream().sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(e -> new CategorySpend(e.getKey(), e.getValue(), color(e.getKey()))).toList();
        BigDecimal total = categories.stream().map(CategorySpend::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<BigDecimal> weeks = new ArrayList<>(List.of(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        for (BankTransactionRecord transaction : month) {
            if (transaction.getAmount().signum() < 0 && !nonSpend.contains(transaction.getCategory())) {
                int week = Math.min(4, (transaction.getOccurredAt().getDayOfMonth() - 1) / 7);
                weeks.set(week, weeks.get(week).add(transaction.getAmount().abs()));
            }
        }
        return new Insights(total, BigDecimal.ZERO, BigDecimal.ZERO, categories, weeks);
    }

    private String color(String category) {
        String[] palette = {"#087f88", "#db8b3b", "#5272b8", "#609a71", "#9672aa", "#64829a"};
        return palette[Math.floorMod(category.hashCode(), palette.length)];
    }
    private DigitalUser user(String id) { return users.findByUserIdIgnoreCase(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User was not found.")); }
    private BankAccountRecord ownedAccount(String owner, String id, boolean lock) {
        return (lock ? accounts.lockOwned(id, owner) : accounts.findByIdAndOwnerUserId(id, owner))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account was not found."));
    }
    private void saveTransaction(String owner, String accountId, String counterparty, String category, BigDecimal amount, String note) {
        saveTransaction(owner, accountId, counterparty, category, amount, note, now());
    }
    private void saveTransaction(String owner, String accountId, String counterparty, String category, BigDecimal amount, String note, OffsetDateTime at) {
        String id = "TX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT);
        transactions.save(new BankTransactionRecord(id, owner, accountId, counterparty, category,
                amount.setScale(2, RoundingMode.HALF_UP), at, "RECORDED", note));
    }
    private static Account account(BankAccountRecord record) { return new Account(record.getId(), record.getName(), record.getType(), record.getMaskedNumber(), record.getBalance(), record.getCurrency(), record.getStatus()); }
    private static Transaction transaction(BankTransactionRecord record) { return new Transaction(record.getId(), record.getAccountId(), record.getCounterparty(), record.getCategory(), record.getAmount(), record.getOccurredAt(), record.getStatus(), record.getNote()); }
    private static BankCard card(BankCardRecord record) { return new BankCard(record.getId(), record.getName(), record.getMaskedNumber(), record.getNetwork(), record.getExpiry(), record.isFrozen(), record.getMonthlyLimit()); }
    private OffsetDateTime now() { return OffsetDateTime.now(ZoneId.of("Asia/Kolkata")); }
    private ResponseStatusException bad(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
}
