package com.bytebharat.banking.adapter.out;

import com.bytebharat.banking.model.BankingModels.Account;
import com.bytebharat.banking.model.BankingModels.AccountStatement;
import com.bytebharat.banking.model.BankingModels.BankCard;
import com.bytebharat.banking.model.BankingModels.DashboardResponse;
import com.bytebharat.banking.model.BankingModels.FreezeRequest;
import com.bytebharat.banking.model.BankingModels.TransferRequest;
import com.bytebharat.banking.model.BankingModels.TransferResponse;
import com.bytebharat.banking.model.ProductModels.CasaRequest;
import com.bytebharat.banking.model.ProductModels.CasaUpdateRequest;
import com.bytebharat.banking.port.out.CoreBankingProvider;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;

/** HTTP boundary for the local mock host; production hosts should use their published contract and credentials. */
@Component
@ConditionalOnProperty(prefix = "core.banking", name = "type", havingValue = "sandbox-host")
public class SandboxCoreBankingAdapter implements CoreBankingProvider {
    private final RestClient client;

    public SandboxCoreBankingAdapter(@Value("${core.banking.host.url:http://localhost:8090}") String baseUrl,
            @Value("${core.banking.host.api-key:}") String apiKey) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("CORE_BANKING_HOST_URL is required for sandbox-host mode.");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("CORE_BANKING_HOST_API_KEY is required for sandbox-host mode.");
        }
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(8));
        this.client = RestClient.builder()
                .baseUrl(baseUrl.trim().replaceAll("/+$", ""))
                .requestFactory(requestFactory)
                .defaultHeader("X-Core-Host-Key", apiKey)
                .build();
    }

    @Override public String type() { return "sandbox-host"; }

    @Override
    public DashboardResponse dashboard(String userId) {
        return get(customerPath(userId) + "/dashboard", DashboardResponse.class);
    }

    @Override
    public Account openAccount(String userId, CasaRequest request) {
        return client.post().uri(customerPath(userId) + "/accounts").body(request).retrieve().body(Account.class);
    }

    @Override
    public Account updateAccount(String userId, String accountId, String name) {
        return client.put().uri(customerPath(userId) + "/accounts/" + segment(accountId))
                .body(new CasaUpdateRequest(name)).retrieve().body(Account.class);
    }

    @Override
    public Account accountDetails(String userId, String accountId) {
        return get(customerPath(userId) + "/accounts/" + segment(accountId), Account.class);
    }

    @Override
    public AccountStatement accountStatement(String userId, String accountId) {
        return get(customerPath(userId) + "/accounts/" + segment(accountId) + "/statement", AccountStatement.class);
    }

    @Override
    public TransferResponse transfer(String userId, TransferRequest request) {
        return client.post().uri(customerPath(userId) + "/transfers").body(request)
                .retrieve().body(TransferResponse.class);
    }

    @Override
    public BankCard setCardFrozen(String userId, String cardId, boolean frozen) {
        return client.patch().uri(customerPath(userId) + "/cards/" + segment(cardId))
                .body(new FreezeRequest(frozen)).retrieve().body(BankCard.class);
    }

    @Override
    public TransferResponse transferOwnAccounts(String userId, TransferRequest request) {
        return transfer(userId, request);
    }

    @Override
    public void debitForPayment(String userId, String sourceAccountId, BigDecimal amount, BigDecimal fee,
            String category, String memo) {
        postLedger(userId, "/ledger/debit", new DebitRequest(sourceAccountId, amount, fee, category, memo));
    }

    @Override
    public void reserveForDeposit(String userId, String sourceAccountId, BigDecimal principal) {
        postLedger(userId, "/ledger/reserve", new ReserveRequest(sourceAccountId, principal));
    }

    private void postLedger(String userId, String operation, Object body) {
        client.post().uri(customerPath(userId) + operation).body(body).retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new IllegalStateException("Sandbox core host rejected the ledger operation (HTTP "
                            + response.getStatusCode().value() + ").");
                }).toBodilessEntity();
    }

    private <T> T get(String path, Class<T> type) {
        return client.get().uri(path).retrieve().body(type);
    }

    private String customerPath(String userId) {
        return "/v1/customers/" + segment(userId);
    }

    private String segment(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Core host resource identifiers are required.");
        return UriUtils.encodePathSegment(value, StandardCharsets.UTF_8);
    }

    private record DebitRequest(String sourceAccountId, BigDecimal amount, BigDecimal fee, String category, String memo) {}
    private record ReserveRequest(String sourceAccountId, BigDecimal principal) {}
}
