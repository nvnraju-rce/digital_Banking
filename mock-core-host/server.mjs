import { randomUUID, timingSafeEqual } from "node:crypto";
import { createServer } from "node:http";

const port = Number(process.env.PORT || 8090);
const host = process.env.HOST || "127.0.0.1";
const apiKey = process.env.CORE_BANKING_HOST_API_KEY;

if (!apiKey || apiKey.length < 24) {
  console.error("Set CORE_BANKING_HOST_API_KEY to a sandbox-only key of at least 24 characters.");
  process.exit(1);
}

const customers = new Map();
const roundMoney = (value) => Math.round((Number(value) + Number.EPSILON) * 100) / 100;
const sampleCustomer = () => {
  const now = new Date();
  const ago = (days) => new Date(now.getTime() - days * 86_400_000).toISOString();
  return {
    profile: { name: "Account Holder", initials: "AH", customerId: "CUSTOMER-10042", memberSince: "2023" },
    accounts: [
      { id: "ACC-2048", name: "Everyday account", type: "Savings", maskedNumber: "•••• 2048", balance: 84205.55, currency: "INR", status: "ACTIVE" },
      { id: "ACC-8831", name: "Growth savings", type: "Savings", maskedNumber: "•••• 8831", balance: 76802.2, currency: "INR", status: "ACTIVE" },
      { id: "ACC-4620", name: "Rainy day reserve", type: "Savings", maskedNumber: "•••• 4620", balance: 6500, currency: "INR", status: "ACTIVE" },
    ],
    transactions: [
      { id: "TX-SANDBOX-001", accountId: "ACC-2048", counterparty: "Blue Bottle Coffee", category: "Food & drink", amount: -680, occurredAt: ago(0), status: "POSTED", note: "Card ending 7104" },
      { id: "TX-SANDBOX-002", accountId: "ACC-2048", counterparty: "Transfer from Maya", category: "Transfer", amount: 12500, occurredAt: ago(1), status: "POSTED", note: "Received" },
      { id: "TX-SANDBOX-003", accountId: "ACC-2048", counterparty: "Metro Transit", category: "Transport", amount: -125, occurredAt: ago(3), status: "POSTED", note: "Card ending 7104" },
    ],
    cards: [{ id: "CARD-7104", name: "ByteBharat Everyday", maskedNumber: "•••• 7104", network: "VISA", expiry: "09/29", frozen: false, monthlyLimit: 100000 }],
  };
};

function customerState(userId) {
  if (!customers.has(userId)) {
    const state = sampleCustomer();
    if (userId !== "customer") {
      state.profile = { name: userId, initials: userId.slice(0, 2).toUpperCase(), customerId: `SANDBOX-${userId}`, memberSince: String(new Date().getFullYear()) };
      state.accounts = [];
      state.transactions = [];
      state.cards = [];
    }
    customers.set(userId, state);
  }
  return customers.get(userId);
}

function makeDashboard(state) {
  const spend = state.transactions.filter((tx) => tx.amount < 0 && !["Transfer", "Deposit", "Savings", "Account"].includes(tx.category));
  const total = roundMoney(spend.reduce((sum, tx) => sum + Math.abs(tx.amount), 0));
  const groups = new Map();
  for (const tx of spend) groups.set(tx.category, roundMoney((groups.get(tx.category) || 0) + Math.abs(tx.amount)));
  const palette = ["#087f88", "#db8b3b", "#5272b8", "#609a71"];
  const categories = [...groups].sort((a, b) => b[1] - a[1]).map(([category, amount], index) => ({ category, amount, color: palette[index % palette.length] }));
  const weeklySpend = [0, 0, 0, 0, 0];
  for (const tx of spend) {
    const occurred = new Date(tx.occurredAt);
    if (occurred.getFullYear() === new Date().getFullYear() && occurred.getMonth() === new Date().getMonth()) {
      const week = Math.min(4, Math.floor((occurred.getDate() - 1) / 7));
      weeklySpend[week] = roundMoney(weeklySpend[week] + Math.abs(tx.amount));
    }
  }
  return {
    profile: state.profile,
    accounts: state.accounts,
    transactions: [...state.transactions].sort((a, b) => b.occurredAt.localeCompare(a.occurredAt)).slice(0, 30),
    cards: state.cards,
    insights: { monthlySpend: total, savingsGoal: 0, savedTowardGoal: 0, categories, weeklySpend },
    updatedAt: new Date().toISOString(),
  };
}

function addTransaction(state, accountId, counterparty, category, amount, note) {
  state.transactions.unshift({
    id: `TX-${randomUUID().replaceAll("-", "").slice(0, 20).toUpperCase()}`,
    accountId, counterparty, category, amount: roundMoney(amount), occurredAt: new Date().toISOString(), status: "RECORDED", note,
  });
}

async function readJson(request) {
  const chunks = [];
  let size = 0;
  for await (const chunk of request) {
    size += chunk.length;
    if (size > 1_048_576) throw Object.assign(new Error("Request body is too large."), { status: 413 });
    chunks.push(chunk);
  }
  if (!size) return {};
  try { return JSON.parse(Buffer.concat(chunks).toString("utf8")); }
  catch { throw Object.assign(new Error("Request body must be valid JSON."), { status: 400 }); }
}

function send(response, status, value) {
  response.writeHead(status, { "Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store" });
  response.end(JSON.stringify(value));
}

function requireAccount(state, accountId) {
  const account = state.accounts.find((item) => item.id === accountId);
  if (!account) throw Object.assign(new Error("Account was not found."), { status: 404 });
  return account;
}

function doTransfer(state, request) {
  const amount = Number(request.amount);
  if (!request.sourceAccountId || !request.destinationAccountId || !Number.isFinite(amount) || amount <= 0 || request.sourceAccountId === request.destinationAccountId) {
    throw Object.assign(new Error("Choose two different accounts and a positive amount."), { status: 400 });
  }
  const source = requireAccount(state, request.sourceAccountId);
  const destination = requireAccount(state, request.destinationAccountId);
  if (source.balance < amount) throw Object.assign(new Error("Insufficient funds."), { status: 400 });
  source.balance = roundMoney(source.balance - amount);
  destination.balance = roundMoney(destination.balance + amount);
  const memo = String(request.memo || "Account transfer").slice(0, 80);
  addTransaction(state, source.id, `Transfer to ${destination.name}`, "Transfer", -amount, memo);
  addTransaction(state, destination.id, `Transfer from ${source.name}`, "Transfer", amount, memo);
  return { message: "Sandbox host recorded the transfer. No real funds moved.", recorded: true, dashboard: makeDashboard(state) };
}

function timingSafeKeyMatches(received) {
  if (typeof received !== "string") return false;
  const expectedBytes = Buffer.from(apiKey);
  const receivedBytes = Buffer.from(received);
  return expectedBytes.length === receivedBytes.length && timingSafeEqual(expectedBytes, receivedBytes);
}

const server = createServer(async (request, response) => {
  try {
    const url = new URL(request.url, `http://${request.headers.host || "localhost"}`);
    if (request.method === "GET" && url.pathname === "/health") return send(response, 200, { status: "UP", provider: "sandbox-host" });
    if (!timingSafeKeyMatches(request.headers["x-core-host-key"])) return send(response, 401, { message: "Unauthorized sandbox host request." });

    const parts = url.pathname.split("/").filter(Boolean).map(decodeURIComponent);
    if (parts[0] !== "v1" || parts[1] !== "customers" || !parts[2]) return send(response, 404, { message: "Host route was not found." });
    const [,, userId, resource, resourceId, subresource] = parts;
    const state = customerState(userId);
    const body = await readJson(request);

    if (request.method === "GET" && resource === "dashboard") return send(response, 200, makeDashboard(state));
    if (request.method === "POST" && resource === "accounts") {
      const name = String(body.name || "").trim();
      const requestedType = String(body.type || "").trim().toLowerCase();
      const type = requestedType === "savings" ? "Savings" : requestedType === "current" ? "Current" : "";
      const openingBalance = Number(body.openingBalance);
      if (!name || name.length > 120 || !["Savings", "Current"].includes(type) || !Number.isFinite(openingBalance) || openingBalance < 0) {
        throw Object.assign(new Error("Enter a valid account name, type, and opening balance."), { status: 400 });
      }
      const id = `ACC-${randomUUID().replaceAll("-", "").slice(0, 12).toUpperCase()}`;
      const account = { id, name, type, maskedNumber: `•••• ${id.slice(-4)}`, balance: roundMoney(openingBalance), currency: "INR", status: "ACTIVE" };
      state.accounts.push(account);
      if (account.balance > 0) addTransaction(state, id, "Account opened", "Account", account.balance, "Opening balance");
      return send(response, 201, account);
    }
    if (resource === "accounts" && resourceId) {
      const account = requireAccount(state, resourceId);
      if (request.method === "GET" && subresource === "statement") {
        return send(response, 200, { account, transactions: state.transactions.filter((tx) => tx.accountId === account.id) });
      }
      if (request.method === "GET" && !subresource) return send(response, 200, account);
      if (request.method === "PUT" && !subresource) {
        const name = String(body.name || "").trim();
        if (!name || name.length > 120) throw Object.assign(new Error("Enter an account name up to 120 characters."), { status: 400 });
        account.name = name;
        return send(response, 200, account);
      }
    }
    if (request.method === "POST" && resource === "transfers") return send(response, 200, doTransfer(state, body));
    if (resource === "cards" && resourceId && request.method === "PATCH") {
      const card = state.cards.find((item) => item.id === resourceId);
      if (!card) throw Object.assign(new Error("Card was not found."), { status: 404 });
      if (typeof body.frozen !== "boolean") throw Object.assign(new Error("Provide the frozen state."), { status: 400 });
      card.frozen = body.frozen;
      return send(response, 200, card);
    }
    if (request.method === "POST" && resource === "ledger" && resourceId === "debit") {
      const account = requireAccount(state, body.sourceAccountId);
      const amount = Number(body.amount);
      const fee = Number(body.fee || 0);
      if (!Number.isFinite(amount) || amount <= 0 || !Number.isFinite(fee) || fee < 0 || account.balance < amount + fee) {
        throw Object.assign(new Error("Sandbox host rejected the debit because the amount is invalid or funds are insufficient."), { status: 400 });
      }
      account.balance = roundMoney(account.balance - amount - fee);
      addTransaction(state, account.id, String(body.category || "Payment"), String(body.category || "Payment"), -amount, String(body.memo || ""));
      if (fee > 0) addTransaction(state, account.id, "Payment fee", "Fee", -fee, String(body.category || "Payment"));
      return send(response, 204, {});
    }
    if (request.method === "POST" && resource === "ledger" && resourceId === "reserve") {
      const account = requireAccount(state, body.sourceAccountId);
      const amount = Number(body.principal);
      if (!Number.isFinite(amount) || amount <= 0 || account.balance < amount) {
        throw Object.assign(new Error("Sandbox host rejected the reserve because the principal is invalid or funds are insufficient."), { status: 400 });
      }
      account.balance = roundMoney(account.balance - amount);
      addTransaction(state, account.id, "Fixed deposit opened", "Deposit", -amount, "Deposit funding");
      return send(response, 204, {});
    }
    return send(response, 404, { message: "Host route was not found." });
  } catch (error) {
    if (!response.headersSent) send(response, error.status || 500, { message: error.status ? error.message : "Sandbox host could not process the request." });
    else response.destroy();
  }
});

server.listen(port, host, () => console.log(`ByteBharat mock core host listening at http://${host}:${port}`));
