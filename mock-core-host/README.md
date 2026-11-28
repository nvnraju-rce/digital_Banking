# ByteBharat mock core host

This dependency-free Node.js server implements the sandbox contract used by `SandboxCoreBankingAdapter`. It is for local end-to-end development with synthetic data only.

## Start

Use Node.js 20 or newer. In a PowerShell window:

```powershell
$env:CORE_BANKING_HOST_API_KEY = 'local-mock-core-host-key-only-2026'
node .\mock-core-host\server.mjs
```

The service listens on `127.0.0.1:8090` by default. It keeps its sample data in memory, so restarting it resets the sandbox balances and transactions. Set `HOST=0.0.0.0` only when a separate local container needs to connect.

## Backend configuration

In another PowerShell window, use the same host key and select the sandbox provider:

```powershell
$env:CORE_BANKING_HOST_API_KEY = 'local-mock-core-host-key-only-2026'
$env:CORE_BANKING_HOST_URL = 'http://localhost:8090'
$env:CORE_BANKING_TYPE = 'sandbox-host'
$env:DEMO_DATA_ENABLED = 'true'
$env:JWT_SECRET = node -e "process.stdout.write(require('node:crypto').randomBytes(32).toString('base64'))"
cd .\backend
mvn spring-boot:run
```

Do not use the example API key or mock host for a shared or production environment. A production provider must implement the bank's actual authentication, API contract, timeouts, error mapping, and DTO translation.

## HTTP contract

Every `/v1/**` request requires `X-Core-Host-Key`. The customer identity is taken from the authenticated application token and passed as the customer path segment.

| Operation | Route |
| --- | --- |
| Dashboard | `GET /v1/customers/{userId}/dashboard` |
| Open account | `POST /v1/customers/{userId}/accounts` |
| Account details / statement | `GET /v1/customers/{userId}/accounts/{accountId}` and `/statement` |
| Rename account | `PUT /v1/customers/{userId}/accounts/{accountId}` |
| Transfer | `POST /v1/customers/{userId}/transfers` |
| Freeze card | `PATCH /v1/customers/{userId}/cards/{cardId}` |
| Payment debit / deposit reserve | `POST /v1/customers/{userId}/ledger/debit` and `/ledger/reserve` |

`GET /health` is a sandbox liveness endpoint.
