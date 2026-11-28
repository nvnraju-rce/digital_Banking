package com.bytebharat.banking.persistence;

import com.bytebharat.banking.auth.DigitalUser;
import com.bytebharat.banking.auth.DigitalUserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Seeds synthetic local demo profiles and their records once when demo mode is enabled. */
@Component
@Order(1)
public class DemoBankingDataInitializer implements ApplicationRunner {
    private static final String DEMO_PASSWORD = "Banking@12345";
    private final DigitalUserRepository users;
    private final BankAccountRepository accounts;
    private final BankTransactionRepository transactions;
    private final BankCardRepository cards;
    private final FixedDepositRepository deposits;
    private final LoanRepository loans;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;

    public DemoBankingDataInitializer(DigitalUserRepository users, BankAccountRepository accounts,
            BankTransactionRepository transactions, BankCardRepository cards, FixedDepositRepository deposits,
            LoanRepository loans, PasswordEncoder passwordEncoder,
            @Value("${app.demo-data.enabled:false}") boolean enabled) {
        this.users = users;
        this.accounts = accounts;
        this.transactions = transactions;
        this.cards = cards;
        this.deposits = deposits;
        this.loans = loans;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) return;
        seedUser("customer", "Account Holder", "0000000000", "customer@bytebharat.local", "CUSTOMER-10042");
        seedUser("CUSTOMER-10043", "Aarav Mehta", "9000001001", "aarav.mehta@bytebharat.local", "CUSTOMER-10043");
        seedUser("CUSTOMER-10044", "Ananya Rao", "9000001002", "ananya.rao@bytebharat.local", "CUSTOMER-10044");
        seedUser("CUSTOMER-10045", "Rohan Iyer", "9000001003", "rohan.iyer@bytebharat.local", "CUSTOMER-10045");
        seedLegacyCustomer();
        seedCustomer("CUSTOMER-10043", "ACC-10043-01", "ACC-10043-02", "CARD-10043",
                "Everyday account", "Savings", "•••• 1043", "64200.00", "Travel savings", "Savings", "•••• 2043", "18750.00",
                "Aarav Mehta", "45000.00", "1250.00");
        seedCustomer("CUSTOMER-10044", "ACC-10044-01", "ACC-10044-02", "CARD-10044",
                "Salary account", "Current", "•••• 1044", "51340.50", "Emergency fund", "Savings", "•••• 2044", "23500.00",
                "Ananya Rao", "52000.00", "2840.00");
        seedCustomer("CUSTOMER-10045", "ACC-10045-01", "ACC-10045-02", "CARD-10045",
                "Everyday account", "Savings", "•••• 1045", "79250.25", "Goals savings", "Savings", "•••• 2045", "12400.00",
                "Rohan Iyer", "58000.00", "3160.00");
    }

    private void seedUser(String userId, String name, String mobile, String email, String customerId) {
        if (users.findByUserIdIgnoreCase(userId).isEmpty()) {
            users.save(new DigitalUser(userId, name, mobile, email, passwordEncoder.encode(DEMO_PASSWORD), true, customerId));
        }
    }

    private void seedLegacyCustomer() {
        if (users.findByUserIdIgnoreCase("customer").isEmpty() || accounts.existsByOwnerUserId("customer")) return;
        accounts.save(new BankAccountRecord("ACC-2048", "customer", "Everyday account", "Savings", "•••• 2048", new BigDecimal("84205.55"), "INR", "ACTIVE"));
        accounts.save(new BankAccountRecord("ACC-8831", "customer", "Growth savings", "Savings", "•••• 8831", new BigDecimal("76802.20"), "INR", "ACTIVE"));
        accounts.save(new BankAccountRecord("ACC-4620", "customer", "Rainy day reserve", "Savings", "•••• 4620", new BigDecimal("6500.00"), "INR", "ACTIVE"));
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Asia/Kolkata"));
        tx("customer", "ACC-2048", "Blue Bottle Coffee", "Food & drink", "-680.00", now.minusHours(2), "Card ending 7104");
        tx("customer", "ACC-2048", "Transfer from Maya", "Transfer", "12500.00", now.minusDays(1), "Received");
        tx("customer", "ACC-2048", "Metro Transit", "Transport", "-125.00", now.minusDays(3), "Card ending 7104");
        tx("customer", "ACC-2048", "ByteBharat Utilities", "Home & bills", "-8420.00", now.minusDays(4), "Monthly bill");
        tx("customer", "ACC-8831", "Monthly savings", "Savings", "15000.00", now.minusDays(6), "Automatic deposit");
        tx("customer", "ACC-2048", "Campus Bookstore", "Shopping", "-3875.00", now.minusDays(8), "Card ending 7104");
        tx("customer", "ACC-8831", "Fixed deposit opened", "Deposit", "-50000.00", now.minusDays(9), "Deposit funding");
        tx("customer", "ACC-4620", "Fixed deposit opened", "Deposit", "-25000.00", now.minusDays(10), "Deposit funding");
        cards.save(new BankCardRecord("CARD-7104", "customer", "ByteBharat Everyday", "•••• 7104", "VISA", "09/29", false, new BigDecimal("100000.00")));
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        fd("customer", "FD-1001", "ACC-8831", "50000", 12, today);
        fd("customer", "FD-1002", "ACC-4620", "25000", 24, today);
        loan("customer", "LN-2001", "500000", 36, "Home improvement", today);
        loan("customer", "LN-2002", "150000", 24, "Education", today);
    }

    private void seedCustomer(String owner, String firstId, String secondId, String cardId,
            String firstName, String firstType, String firstNumber, String firstBalance,
            String secondName, String secondType, String secondNumber, String secondBalance,
            String customerName, String income, String spend) {
        if (users.findByUserIdIgnoreCase(owner).isEmpty() || accounts.existsByOwnerUserId(owner)) return;
        accounts.save(new BankAccountRecord(firstId, owner, firstName, firstType, firstNumber, new BigDecimal(firstBalance), "INR", "ACTIVE"));
        accounts.save(new BankAccountRecord(secondId, owner, secondName, secondType, secondNumber, new BigDecimal(secondBalance), "INR", "ACTIVE"));
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Asia/Kolkata"));
        tx(owner, firstId, "Monthly salary", "Income", income, now.minusDays(1), "Salary credit");
        tx(owner, firstId, "Grocery market", "Shopping", "-" + spend, now.minusHours(4), "Card ending " + firstNumber.substring(firstNumber.length() - 4));
        tx(owner, secondId, "Automatic savings", "Savings", "2500.00", now.minusDays(3), "Monthly contribution");
        cards.save(new BankCardRecord(cardId, owner, customerName + " Everyday", "•••• " + cardId.substring(cardId.length() - 4), "VISA", "11/29", false, new BigDecimal("75000.00")));
    }

    private void tx(String owner, String account, String counterparty, String category, String amount, OffsetDateTime at, String note) {
        String id = "TX-" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
        transactions.save(new BankTransactionRecord(id, owner, account, counterparty, category, new BigDecimal(amount), at, "POSTED", note));
    }

    private void fd(String owner, String id, String account, String amount, int months, LocalDate opened) {
        BigDecimal principal = new BigDecimal(amount);
        BigDecimal rate = new BigDecimal("6.75");
        BigDecimal maturity = principal.multiply(BigDecimal.ONE.add(rate.divide(new BigDecimal("1200"), 8, java.math.RoundingMode.HALF_UP)).pow(months)).setScale(2, java.math.RoundingMode.HALF_UP);
        deposits.save(new FixedDepositRecord(id, owner, account, principal, rate, months, maturity, opened.plusMonths(months), "ACTIVE"));
    }

    private void loan(String owner, String id, String amount, int months, String purpose, LocalDate applied) {
        BigDecimal principal = new BigDecimal(amount);
        BigDecimal monthlyRate = new BigDecimal("12.00").divide(new BigDecimal("1200"), 10, java.math.RoundingMode.HALF_UP);
        double power = Math.pow(1 + monthlyRate.doubleValue(), months);
        BigDecimal payment = principal.multiply(monthlyRate).multiply(BigDecimal.valueOf(power)).divide(BigDecimal.valueOf(power - 1), 2, java.math.RoundingMode.HALF_UP);
        loans.save(new LoanRecord(id, owner, principal, months, purpose, payment, "UNDER_REVIEW", applied));
    }
}
