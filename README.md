# ByteBharat Digital Banking

ByteBharat is a full-stack banking learning application with a Java Spring Boot REST API and a React + Vite frontend. Account balances and activity are maintained by the application; no financial institution or payment network is connected, and transactions do not move real funds.

## What is included

- Overview, CASA accounts, fixed deposits, loan applications, payments, cards, statements, profile maintenance, and spending insights
- API-backed account, deposit, and loan details and statements
- Database-backed, customer-scoped accounts, balances, transactions, cards, deposits, and loan applications
- Dashboard personalization, light and dark themes, and responsive layouts
- Password reset by email through SMTP

## Run on Windows

Requirements: Java 21, Maven 3.6.3+ (or Eclipse with Maven integration), Node.js 20.19+ or 22.12+, and npm.

### Start the API

Create a strong signing key for this PowerShell session, then start the API. Keep the key in an environment variable or deployment secret store; do not commit it.

    $env:JWT_SECRET = node -e "process.stdout.write(require('node:crypto').randomBytes(32).toString('base64'))"
    cd backend
    mvn spring-boot:run

The API runs at `http://localhost:8080`.

### Start the frontend

Open another PowerShell window in `frontend` and run:

    npm install
    npm run dev

Open the Vite URL, usually `http://localhost:5173`. Vite forwards `/api` requests to port 8080.

When the API is running with `DEMO_DATA_ENABLED=true`, enable the local demo customer picker in the sign-in screen by setting `$env:VITE_DEMO_DATA_ENABLED = "true"` in the frontend PowerShell window before `npm run dev`. Keep this flag disabled in shared or hosted frontend builds; it reveals the local demo password.

## Sign in

Demo data is disabled by default. For local demonstration only, set `DEMO_DATA_ENABLED=true` before starting the API. The customer IDs below are also their login IDs; all use the local demo password `Banking@12345`. Never enable demo data in a shared or hosted environment. Passwords are BCrypt-hashed, and five consecutive invalid attempts lock an account for 15 minutes.

| Customer ID / login ID | Demo profile |
| --- | --- |
| `CUSTOMER-10043` | Aarav Mehta |
| `CUSTOMER-10044` | Ananya Rao |
| `CUSTOMER-10045` | Rohan Iyer |

Each profile receives two synthetic accounts and a masked card on first demo startup. The legacy `customer` login remains available for local compatibility.

JWTs are signed with the required `JWT_SECRET`, include issuer and audience claims, and expire after 30 minutes. The same secret must be configured across all API instances so tokens remain verifiable after restarts. Rotate it through the deployment secret store when planned session invalidation is needed. The browser keeps the token in memory only.

## Password reset email

Configure `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, and `MAIL_FROM` in the backend environment. Gmail defaults use SMTP on port 587 with STARTTLS. Set `MAIL_PASSWORD` to a Google App Password in the active PowerShell session; do not commit mail credentials. Reset codes are stored as password hashes, expire after 10 minutes, allow at most five guesses, and are single-use. Reset request responses do not confirm whether an account exists.

## API routes

- `GET /api/health`
- `GET /api/core/dashboard`, `/api/core/accounts`, `/api/core/transactions`, `/api/core/cards`
- `POST /api/core/transfers` and `PATCH /api/core/cards/{cardId}`
- `POST /api/auth/login`, `/api/auth/password-reset/request`, and `/api/auth/password-reset/complete`
- `GET` and `POST /api/modules/casa`, `/api/modules/deposits`, and `/api/modules/loans`
- `POST /api/modules/payments`
- `GET /api/auth/me` and `PATCH /api/auth/profile`
- `PUT /api/modules/casa/{accountId}` to update an account name

Banking API routes require the bearer token returned by `/api/auth/login`; health and sign-in routes are public.

## Database configuration

User credentials, profile changes, account details, account balances, transactions, card controls, deposits, and loan applications are stored in the database and scoped to the authenticated user. Account-name changes and account activity remain after the backend restarts. Spending insights are calculated from that user's saved transactions. Dashboard appearance preferences remain in browser storage.

Local runs use the existing file-based H2 database at `C:/Softwares/h2/h2 database/northstar`, preserving the current local user records. Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` to use PostgreSQL or another configured JDBC database. PostgreSQL's JDBC driver is included. For a hosted deployment, use a persistent database, set `JWT_SECRET` and database credentials in the platform's secret manager, leave `DEMO_DATA_ENABLED` unset or false, and set `JPA_DDL_AUTO=validate` after schema creation/migration. Container-local H2 files can be lost when an ephemeral service is replaced.

Demo profile and sample account creation are both opt-in with `DEMO_DATA_ENABLED=true`; the default is disabled so a deployment does not create known demo passwords or sample financial data. Existing records are not removed when the flag is disabled, but the known demo password is rejected unless demo mode is explicitly enabled.

Protected customer data is queried using the authenticated JWT subject as the owner key. API authorization is deny-by-default for API paths, and responses carry no-store cache controls. The API does not implement MFA, verified email changes, or a real banking rail; add these controls and complete an independent security review before handling real financial data.

This learning app has no bank integration or payment rail; account movements are simulated and do not move real funds.

`CoreBankingService` reads and writes account, transaction, and card data through the JPA repositories under `backend/src/main/java/com/bytebharat/banking/persistence/`.

The application is a modular monolith: controllers delegate to module services and outbound adapters. Payment rails use a Strategy registry through `PaymentProcessor`; account processing is isolated behind `AccountLedgerPort`.

Core banking access is selected at startup using `CORE_BANKING_TYPE`. A Spring-managed adapter factory routes the application's stable ports to the one matching `CoreBankingProvider`. The `database` provider is the default and reads/writes accounts, balances, cards, and transactions through the database-backed `CoreBankingService`. Add host-specific providers behind the same port, mark each as conditional on its type, and map host DTOs to the application models inside that provider. If no provider or multiple providers match, startup fails rather than falling back to the database. Changing the type requires an application restart. A real host provider still needs that host's API contract, credentials setup, and transport configuration.

### Run the sandbox core host

The repository includes a separate local mock host so the HTTP adapter path can be exercised without connecting to a bank. It uses in-memory sample data and binds to `127.0.0.1` by default. In one PowerShell window:

    $env:CORE_BANKING_HOST_API_KEY = 'local-mock-core-host-key-only-2026'
    node .\mock-core-host\server.mjs

In a second window, set the same mock host key and a JWT signing key, then start the API with `CORE_BANKING_TYPE=sandbox-host` and `DEMO_DATA_ENABLED=true`. The sandbox host supports account inquiry/open/update, statements, cards, transfers, payment debits, and deposit reserves. It simulates changes only in its process memory; it does not connect to a real bank or move funds. Keep this mock key and host local.

## Frontend customization

Use the **Customize** button to arrange dashboard widgets and change appearance. Navigation and widgets are in `frontend/src/App.jsx`. Shared design tokens, application-shell layout, and reusable control styles live in `frontend/src/ui-framework.css`; screen and feature styling remains in `frontend/src/styles.css`.
