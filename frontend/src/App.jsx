import brandIcon from "../images/bytebharat-icon.svg";
import loginHeroArt from "../images/login-hero.svg";
import overviewArt from "../images/overview-banner.svg";
import transfersArt from "../images/transfers.svg";
import cardsArt from "../images/cards.svg";
import statementsArt from "../images/statements.svg";
import insightsArt from "../images/insights.svg";
import { CasaModule, DepositsModule, LoansModule, PaymentsModule, ProfileModule, PasswordReset, ProductInquiryModule } from "./BankingModules.jsx";
import { useEffect, useMemo, useRef, useState } from "react";
const NAV_GROUPS = [
  { id: "products", label: "Products", icon: "wallet", items: ["Accounts", "Deposits", "Loans"] },
  { id: "payments", label: "Money movement", icon: "send", items: ["Payments", "Transfers", "Cards"] },
  { id: "services", label: "Services", icon: "chart", items: ["Statements", "Insights", "Profile"] }
];
const PRODUCT_SUBMENUS = {
  Accounts: [{ label: "Details", view: "Account Details" }, { label: "Statements", view: "Account Statements" }],
  Deposits: [{ label: "Details", view: "Deposit Details" }, { label: "Statements", view: "Deposit Statements" }],
  Loans: [{ label: "Details", view: "Loan Details" }, { label: "Repayment statement", view: "Loan Statements" }]
};
const INQUIRY_ROUTES = {
  "Account Details": { product: "Account", mode: "details", collection: "accounts", endpoint: "/api/modules/casa" },
  "Account Statements": { product: "Account", mode: "statement", collection: "accounts", endpoint: "/api/modules/casa" },
  "Deposit Details": { product: "Deposit", mode: "details", collection: "deposits", endpoint: "/api/modules/deposits" },
  "Deposit Statements": { product: "Deposit", mode: "statement", collection: "deposits", endpoint: "/api/modules/deposits" },
  "Loan Details": { product: "Loan", mode: "details", collection: "loans", endpoint: "/api/modules/loans" },
  "Loan Statements": { product: "Loan", mode: "statement", collection: "loans", endpoint: "/api/modules/loans" }
};
const NAV_ICONS = { Overview: "home", Accounts: "wallet", Deposits: "chart", Loans: "file", Payments: "send", Transfers: "send", Cards: "card", Statements: "file", Insights: "chart", Profile: "edit" };
const WIDGETS = [
  { id: "balances", label: "Account balances" },
  { id: "quick", label: "Quick actions" },
  { id: "activity", label: "Recent activity" },
  { id: "spending", label: "Spending chart" },
  { id: "goal", label: "Savings goal" },
  { id: "insight", label: "Monthly insight" }
];
const DEFAULT_WIDGETS = WIDGETS.map((widget) => widget.id);
const DASHBOARD_PROFILE_VERSION = 1;
const DEMO_CUSTOMERS = [
  { id: "CUSTOMER-10043", name: "Aarav Mehta" },
  { id: "CUSTOMER-10044", name: "Ananya Rao" },
  { id: "CUSTOMER-10045", name: "Rohan Iyer" }
];
const SHOW_DEMO_ACCESS = import.meta.env.VITE_DEMO_DATA_ENABLED === "true";
const DEMO_PASSWORD = "Banking@12345";
const money = (amount, currency = "INR") =>
  new Intl.NumberFormat("en-IN", { style: "currency", currency, maximumFractionDigits: 2 }).format(amount);
function readPreference(name, fallback) {
  const key = "bytebharat-" + name;
  const saved = localStorage.getItem(key);
  if (saved !== null) return saved;
  const previous = localStorage.getItem("northstar-" + name);
  if (previous !== null) { localStorage.setItem(key, previous); localStorage.removeItem("northstar-" + name); return previous; }
  return fallback;
}
function Icon({ name, size = 18 }) {
  const common = { width: size, height: size, viewBox: "0 0 24 24", fill: "none", stroke: "currentColor", strokeWidth: 1.7, strokeLinecap: "round", strokeLinejoin: "round", "aria-hidden": true };
  const paths = {
    home: <><path d="m3 10 9-7 9 7v10a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1V10Z" /></>,
    wallet: <><path d="M4 6.5A2.5 2.5 0 0 1 6.5 4H20v16H5a2 2 0 0 1-2-2V6.5ZM3 8h17M15 14h2" /></>,
    send: <><path d="m21 3-7.5 18-3.8-7.7L2 9.5 21 3ZM9.7 13.3 21 3" /></>,
    card: <><rect x="3" y="5" width="18" height="14" rx="2.5" /><path d="M3 10h18M7 15h3" /></>,
    file: <><path d="M7 3h7l5 5v13H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z" /><path d="M14 3v5h5M9 13h6m-6 4h6" /></>,
    chart: <><path d="M4 19V5m0 14h16M8 15l3-4 3 2 5-7" /></>,
    plus: <><path d="M12 5v14M5 12h14" /></>,
    bell: <><path d="M18 9a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9ZM10 21h4" /></>,
    search: <><circle cx="10.8" cy="10.8" r="6.8" /><path d="m16 16 4 4" /></>,
    menu: <><path d="M4 6h16M4 12h16M4 18h16" /></>,
    edit: <><path d="m14 5 5 5M4 20l4.2-.8L20 7.4 16.6 4 4.8 15.8 4 20Z" /></>,
    close: <><path d="m6 6 12 12M18 6 6 18" /></>,
    sun: <><circle cx="12" cy="12" r="4" /><path d="M12 2v2m0 16v2M4.9 4.9l1.4 1.4m11.4 11.4 1.4 1.4M2 12h2m16 0h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" /></>,
    moon: <><path d="M20.5 15.5A8.5 8.5 0 0 1 8.5 3.5 8.5 8.5 0 1 0 20.5 15.5Z" /></>,
    arrow: <><path d="M5 12h14m-6-6 6 6-6 6" /></>
  };
  return <svg {...common}>{paths[name] || paths.home}</svg>;
}
function Brand() {
  return <div className="brand"><span className="brand-mark"><img src={brandIcon} alt="" /></span><span>BYTEBHARAT<small>FINANCIAL · DIGITAL</small></span></div>;
}
function Welcome({ onLogin, error, busy, onResetRequest, onResetComplete }) {
  const [userId, setUserId] = useState("");
  const [password, setPassword] = useState("");
  const [reset, setReset] = useState(false);
  const [resetMessage, setResetMessage] = useState("");
  return <main className="welcome">
    <section className="welcome-hero"><Brand /><div className="welcome-copy"><span className="eyebrow">Banking, made clear</span><h1>Your money.<br />Moving forward.</h1><p>A calm, connected place to see your accounts, make a plan, and stay on top of everyday finances.</p>        <img className="welcome-art" src={loginHeroArt} alt="Secure mobile banking illustration" />
<div className="security-note"><b>ACCOUNT INFORMATION</b>No bank is connected. Transactions stay in this workspace and do not move real funds.</div></div><span className="hero-caption">EVERYDAY BANKING · MADE SIMPLE</span></section>
    <section className="welcome-panel"><div className="welcome-top"><span className="welcome-region"><i/> INDIA · DIGITAL BANKING</span><span>◎ English</span></div><div className="login-intro"><span className="eyebrow">THE BYTEBHARAT EXPERIENCE</span><h2>Banking that moves<br/>with you.</h2><p>Accounts, savings and payments in one connected place.</p></div>{reset ? <div className="welcome-card login-form"><PasswordReset onBack={(message)=>{setReset(false);setResetMessage(message);}} onRequest={onResetRequest} onComplete={onResetComplete} busy={busy}/></div> : <form className="welcome-card login-form" onSubmit={(event)=>{event.preventDefault();onLogin(userId,password);}}>
      <div className="welcome-symbol"><Icon name="wallet" size={24} /></div><h2>Sign in to ByteBharat</h2><p>Use your digital banking user ID and password.</p>
      <label>User ID<input autoComplete="username" required value={userId} onChange={(e)=>setUserId(e.target.value)} placeholder="Enter your user ID" /></label>
      <label>Password<input autoComplete="current-password" required type="password" value={password} onChange={(e)=>setPassword(e.target.value)} placeholder="Enter your password" /></label>
      {error && <div className="login-error" role="alert">{error}</div>}
      <button className="primary-btn full" disabled={busy}>{busy ? "Signing in…" : "Sign in"}<Icon name="arrow" size={16} /></button>
      <button type="button" className="link-btn forgot-link" onClick={()=>{setReset(true);setResetMessage("");}}>Forgot password?</button>
      {SHOW_DEMO_ACCESS && <details className="demo-access"><summary>Try a demo customer</summary><p>Local demo only · Password <code>{DEMO_PASSWORD}</code></p><div className="demo-customer-list">{DEMO_CUSTOMERS.map(customer=><button key={customer.id} type="button" className="demo-customer-button" onClick={()=>{setUserId(customer.id);setPassword(DEMO_PASSWORD);}}><span><b>{customer.name}</b><small>{customer.id}</small></span><Icon name="arrow" size={15}/></button>)}</div></details>}
    </form>}<div className="login-highlights"><div><i>01</i><span><b>Accounts</b><small>Everyday banking</small></span></div><div><i>02</i><span><b>Grow</b><small>Deposits & insights</small></span></div><div><i>03</i><span><b>Payments</b><small>Made simple</small></span></div></div>{resetMessage&&<div className="welcome-card reset-message">{resetMessage}</div>}<p className="welcome-footer">Privacy · Security · Accessibility · Banking for everyday life</p></section>
  </main>;
}
function BalanceCard({ account, total }) {
  return <article className={"balance-card panel " + (total ? "balance-total" : "")}>
    <div className="balance-label">{total ? "Total available balance" : account.name}<span className={total ? "" : "balance-icon"}>{total ? "•••" : <Icon name={account.type === "Savings" ? "chart" : "wallet"} size={17} />}</span></div>
    <strong className="balance-amount">{money(account.balance, account.currency)}</strong>
    <span className="balance-meta">{total ? "Across " + account.count + " accounts" : account.type + " · " + account.maskedNumber}</span>
    {total && <span className="balance-change">↑ 2.4% this month</span>}
  </article>;
}
function Transactions({ rows, query = "" }) {
  const filtered = rows.filter((tx) => (tx.counterparty + tx.category + tx.note).toLowerCase().includes(query.toLowerCase()));
  if (!filtered.length) return <p className="empty-state">No matching transactions.</p>;
  return <div className="transaction-list">{filtered.map((tx) => <div className="transaction-row" key={tx.id}>
    <span className="transaction-icon">{tx.category === "Transfer" ? "↗" : tx.category === "Food & drink" ? "☕" : tx.category === "Transport" ? "◉" : tx.category === "Home & bills" ? "▣" : "▤"}</span>
    <span className="transaction-copy"><b>{tx.counterparty}</b><small>{tx.category} · {tx.status === "RECORDED" ? "Transfer" : tx.note || "Posted"}</small></span>
    <time>{new Date(tx.occurredAt).toLocaleDateString("en-IN", { day: "2-digit", month: "short" })}</time>
    <strong className={Number(tx.amount) > 0 ? "credit" : ""}>{Number(tx.amount) > 0 ? "+" : "−"}{money(Math.abs(Number(tx.amount)))}</strong>
  </div>)}</div>;
}
function Spending({ insights }) {
  const max = Math.max(...insights.weeklySpend.map(Number), 1);
  return <section className="panel spending-panel">
    <div className="panel-heading"><div><strong>{money(insights.monthlySpend)}</strong><small>Spending this month</small></div><select aria-label="Spending period"><option>This month</option><option>Last month</option></select></div>
    <div className="bars" aria-label="Weekly spending chart">{insights.weeklySpend.map((amount, i) => <div className="bar-column" key={i}><div className="bar" style={{ height: Math.max(9, Number(amount) / max * 100) + "%" }} title={money(amount)} /><small>W{i + 1}</small></div>)}</div>
    <div className="chart-legend"><i /> Spending · totals</div>
  </section>;
}
function Widget({ id, data, query, setView }) {
  const accounts = data.accounts;
  const total = accounts.reduce((sum, account) => sum + Number(account.balance), 0);
  if (id === "balances") return <section className="widget balances-grid"><BalanceCard total account={{ balance: total, count: accounts.length }} />{accounts.map((account) => <BalanceCard key={account.id} account={account} />)}</section>;
  if (id === "quick") return <section className="widget quick-actions"><button className="quick-btn" onClick={() => setView("Transfers")}><Icon name="send" />Transfer money</button><button className="quick-btn" onClick={() => setView("Accounts")}><Icon name="plus" />Add account</button><button className="quick-btn" onClick={() => setView("Statements")}><Icon name="file" />View statements</button></section>;
  if (id === "activity") return <section className="widget panel activity-panel"><div className="panel-heading"><h2>Recent activity</h2><button className="link-btn" onClick={() => setView("Accounts")}>View accounts →</button></div><Transactions rows={data.transactions} query={query} /></section>;
  if (id === "spending") return <section className="widget"><Spending insights={data.insights} /></section>;
  if (id === "goal") {
    const pct = Math.min(100, Math.round(Number(data.insights.savedTowardGoal) / Number(data.insights.savingsGoal) * 100));
    return <section className="widget panel goal-panel"><div className="goal-ring" style={{ "--progress": pct + "%" }}><b>{pct}%</b></div><span className="eyebrow">SAVINGS GOAL</span><h2>Build your emergency fund</h2><p>Keep your goal visible and track your progress.</p><div className="progress-track"><i style={{ width: pct + "%" }} /></div><div className="goal-meta"><b>{money(data.insights.savedTowardGoal)} saved</b><span>{money(data.insights.savingsGoal)} goal</span></div></section>;
  }
  if (id === "insight") {
    const categories = [...(data.insights.categories || [])].sort((a, b) => Number(b.amount) - Number(a.amount));
    const topCategory = categories[0];
    const totalSpend = Number(data.insights.monthlySpend) || 0;
    const share = topCategory && totalSpend ? Math.round(Number(topCategory.amount) / totalSpend * 100) : 0;
    return <section className="widget panel insight-panel"><span className="tag">SPENDING INSIGHT</span><h2>{topCategory ? `${topCategory.category} is your top spend` : "Your savings are growing"}</h2><p>{topCategory ? `${money(topCategory.amount)} of ${money(totalSpend)} recorded this month (${share}%). This is a transparent summary of your spending.` : "You have made progress toward your savings goal this month."}</p><button className="link-btn" onClick={() => setView("Insights")}>Explore spending →</button></section>;
  }
  return null;
}
function Overview({ data, layout, query, setView }) {
  return <div className="widget-stack">{layout.order.filter((id) => layout.visible[id]).map((id) => <Widget id={id} key={id} data={data} query={query} setView={setView} />)}</div>;
}
function AccountsPage({ data, setView }) {
  return <><PageHeading eyebrow="YOUR MONEY, IN ONE PLACE" title="Accounts" subtitle="Balances and activity across your accounts." /><div className="two-column"><section className="panel page-panel"><h2>Deposit accounts</h2><p>Balances shown are for display; no real funds are held.</p>{data.accounts.map((account) => <div className="account-row" key={account.id}><span className="account-icon"><Icon name="wallet" /></span><span className="account-copy"><b>{account.name}</b><small>{account.type} · {account.maskedNumber}</small></span><strong>{money(account.balance, account.currency)}</strong></div>)}</section><section className="panel activity-panel"><div className="panel-heading"><h2>Recent activity</h2><button className="link-btn" onClick={() => setView("Transfers")}>Make a transfer →</button></div><Transactions rows={data.transactions.slice(0, 5)} /></section></div></>;
}
function TransfersPage({ data, onTransfer, busy }) {
  const [source, setSource] = useState(data.accounts[0]?.id || "");
  const [destination, setDestination] = useState(data.accounts[1]?.id || "");
  const [amount, setAmount] = useState("");
  const [memo, setMemo] = useState("");
  const totalBalance = data.accounts.reduce((sum, account) => sum + Number(account.balance || 0), 0);
  return <><PageHeading eyebrow="MOVE MONEY" title="Transfers" subtitle="Transfer between accounts." art={transfersArt} /><div className="two-column"><form className="panel page-panel transfer-form" onSubmit={(event) => { event.preventDefault(); onTransfer({ sourceAccountId: source, destinationAccountId: destination, amount: Number(amount), memo }); }}>
    <h2>Make a transfer</h2><p>Transfers update the account ledger only. No real funds move.</p>
    <label>From<select value={source} onChange={(e) => setSource(e.target.value)}>{data.accounts.map((a) => <option key={a.id} value={a.id}>{a.name} · {a.maskedNumber} · {money(a.balance)}</option>)}</select></label>
    <label>To<select value={destination} onChange={(e) => setDestination(e.target.value)}>{data.accounts.map((a) => <option key={a.id} value={a.id}>{a.name} · {a.maskedNumber}</option>)}</select></label>
    <label>Amount (INR)<input required min="0.01" step="0.01" inputMode="decimal" placeholder="0.00" value={amount} onChange={(e) => setAmount(e.target.value)} /></label>
    <label>Memo (optional)<input maxLength="80" placeholder="Add a note" value={memo} onChange={(e) => setMemo(e.target.value)} /></label>
    <div className="notice">Transfers remain in server memory and reset when the service restarts. No real funds move.</div>
    <button className="primary-btn" disabled={busy || !data.accounts.length}>{busy ? "Processing…" : "Review and apply transfer"}</button>
  </form><section className="panel page-panel transfer-context"><div className="panel-heading"><div><h2>Choose an account</h2><p>{data.accounts.length} accounts · {money(totalBalance)} total balance</p></div></div><div className="account-list-compact">{data.accounts.map((account) => <div className="account-row" key={account.id}><span className="account-icon"><Icon name="wallet" /></span><span className="account-copy"><b>{account.name}</b><small>{account.type} · {account.maskedNumber}</small></span><strong>{money(account.balance, account.currency)}</strong></div>)}</div><div className="panel-heading activity-subheading"><div><h2>Latest ledger activity</h2><p>Recent entries across your accounts</p></div></div><Transactions rows={data.transactions.slice(0, 4)} /></section></div></>;
}
function CardsPage({ data, onFreeze }) {
  return <><PageHeading eyebrow="PAYMENTS" title="Cards" subtitle="Manage card controls and review recent account activity." art={cardsArt} /><div className="two-column"><section className="panel page-panel"><div className="panel-heading"><div><h2>Your cards</h2><p>{data.cards.length} card{data.cards.length === 1 ? "" : "s"} · masked details for your security</p></div></div>{data.cards.length ? data.cards.map((card) => <div className="bank-card-preview" key={card.id}><div className="card-top"><span className="chip" /><b>{card.network}</b></div><div className="card-number">{card.maskedNumber}</div><div className="card-top"><span>{card.name}</span><span>Expires {card.expiry}</span></div><div className="card-actions"><span className={card.frozen ? "status paused" : "status"}>{card.frozen ? "Paused" : "Active"}</span><button className="secondary-btn" onClick={() => onFreeze(card)}>{card.frozen ? "Unpause card" : "Pause card"}</button></div></div>) : <p className="empty-state">No cards are linked to this profile.</p>}</section><section className="panel page-panel"><div className="panel-heading"><div><h2>Card controls</h2><p>Manage how your card can be used</p></div></div><SettingRow label="Online purchases" detail="Allow online card transactions" /><SettingRow label="Contactless payments" detail="Tap to pay at supported terminals" /><SettingRow label="International use" detail="Use card outside your home country" /><div className="panel-heading activity-subheading"><div><h2>Recent account activity</h2><p>Latest ledger entries</p></div></div><Transactions rows={data.transactions.slice(0, 3)} /></section></div></>;
}
function SettingRow({ label, detail }) {
  const [enabled, setEnabled] = useState(label !== "International use");
  return <div className="setting-row"><span><b>{label}</b><small>{detail}</small></span><button className={"switch " + (enabled ? "enabled" : "")} aria-pressed={enabled} onClick={() => setEnabled(!enabled)}><i /></button></div>;
}
function StatementsPage({ transactions }) {
  const months = [...new Set(transactions.map((tx) => tx.occurredAt.slice(0, 7)))].sort().reverse();
  const [selectedMonth, setSelectedMonth] = useState(months[0] || "");
  const monthTransactions = transactions.filter((tx) => tx.occurredAt.startsWith(selectedMonth));
  const monthDebits = monthTransactions.filter((tx) => Number(tx.amount) < 0).reduce((sum, tx) => sum + Math.abs(Number(tx.amount)), 0);
  const monthCredits = monthTransactions.filter((tx) => Number(tx.amount) > 0).reduce((sum, tx) => sum + Number(tx.amount), 0);
  const monthLabel = selectedMonth
    ? new Intl.DateTimeFormat("en-IN", { month: "long", year: "numeric", timeZone: "Asia/Kolkata" }).format(new Date(`${selectedMonth}-01T00:00:00+05:30`))
    : "No activity";
  const csvCell = (value) => {
    const raw = String(value);
    const safe = typeof value !== "number" && /^[=+@\-]/.test(raw) ? `'${raw}` : raw;
    return `"${safe.replaceAll('"', '""')}"`;
  };
  const downloadStatement = () => {
    if (!monthTransactions.length) return;
    const rows = [
      ["Date", "Account ID", "Description", "Category", "Amount (INR)", "Status", "Note"],
      ...monthTransactions.map((tx) => [tx.occurredAt, tx.accountId, tx.counterparty, tx.category, Number(tx.amount), tx.status, tx.note || ""])
    ];
    const csv = rows.map((row) => row.map(csvCell).join(",")).join("\r\n");
    const url = URL.createObjectURL(new Blob(["\uFEFF", csv], { type: "text/csv;charset=utf-8" }));
    const link = document.createElement("a");
    link.href = url;
    link.download = `bytebharat-statement-${selectedMonth}.csv`;
    link.click();
    URL.revokeObjectURL(url);
  };
  return <><PageHeading eyebrow="DOCUMENTS" title="Statements" subtitle="Review and export monthly activity from your account ledger." art={statementsArt} /><section className="panel page-panel statement-panel"><div className="statement-summary"><div><small>PERIOD</small><b>{monthLabel}</b></div><div><small>TRANSACTIONS</small><b>{monthTransactions.length}</b></div><div><small>MONEY OUT</small><b>{money(monthDebits)}</b></div><div><small>MONEY IN</small><b>{money(monthCredits)}</b></div></div><div className="panel-heading"><div><h2>Account activity</h2><p>Export creates a CSV file on this device.</p></div><button className="secondary-btn" onClick={downloadStatement} disabled={!monthTransactions.length}>Download CSV</button></div><label>Statement period<select value={selectedMonth} onChange={(event) => setSelectedMonth(event.target.value)} disabled={!months.length}>{months.map((month) => <option key={month} value={month}>{new Intl.DateTimeFormat("en-IN", { month: "long", year: "numeric", timeZone: "Asia/Kolkata" }).format(new Date(`${month}-01T00:00:00+05:30`))}</option>)}</select></label><div className="statement-row"><span className="statement-icon"><Icon name="file" /></span><span><b>{monthLabel} statement</b><small>{monthTransactions.length} transaction{monthTransactions.length === 1 ? "" : "s"} · CSV export</small></span><span className="status">{monthTransactions.length ? "Ready" : "No activity"}</span></div>{monthTransactions.length ? <Transactions rows={monthTransactions} /> : <p className="empty-state">There are no transactions for this statement period.</p>}</section></>;
}
function InsightsPage({ insights }) {
  const total = Number(insights.monthlySpend) || 0;
  return <><PageHeading eyebrow="SPENDING & SAVING" title="Insights" subtitle="Monthly spending categories." art={insightsArt} /><div className="two-column"><Spending insights={insights} /><section className="panel page-panel category-panel"><div className="panel-heading"><div><h2>Where your money goes</h2><p>Category share of {money(total)} monthly spend</p></div></div>{insights.categories.map((category) => { const amount = Number(category.amount) || 0; const share = total ? Math.round(amount / total * 100) : 0; return <div className="category-row" key={category.category}><span className="category-dot" style={{ background: category.color }} /><span className="category-copy"><b>{category.category}</b><i><span style={{ width: `${Math.min(100, share)}%`, background: category.color }} /></i></span><span className="category-value"><strong>{money(amount)}</strong><small>{share}%</small></span></div>; })}</section></div></>;
}
function PageHeading({ eyebrow, title, subtitle, art }) {
  return <div className="page-heading"><div><span className="eyebrow">{eyebrow}</span><h1>{title}</h1><p>{subtitle}</p></div>{art && <img className="page-illustration" src={art} alt="" loading="lazy" />}</div>;
}
function CustomizePanel({ layout, setLayout, theme, setTheme, compact, setCompact, close }) {
  const [profileMessage, setProfileMessage] = useState("");
  const profileFile = useRef(null);
  const exportProfile = () => {
    const profile = { version: DASHBOARD_PROFILE_VERSION, layout, theme, compact };
    const file = new Blob([JSON.stringify(profile, null, 2)], { type: "application/json" });
    const url = URL.createObjectURL(file);
    const link = document.createElement("a");
    link.href = url;
    link.download = "bytebharat-dashboard-profile.json";
    link.click();
    URL.revokeObjectURL(url);
    setProfileMessage("Dashboard profile exported.");
  };
  const importProfile = async (event) => {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;
    try {
      const profile = JSON.parse(await file.text());
      const validIds = new Set(DEFAULT_WIDGETS);
      if (profile.version !== DASHBOARD_PROFILE_VERSION || !profile.layout || !Array.isArray(profile.layout.order) || !profile.layout.visible || !["light", "dark"].includes(profile.theme) || typeof profile.compact !== "boolean") throw new Error("Unsupported dashboard profile.");
      const order = profile.layout.order.filter((id) => validIds.has(id));
      DEFAULT_WIDGETS.forEach((id) => { if (!order.includes(id)) order.push(id); });
      const visible = Object.fromEntries(DEFAULT_WIDGETS.map((id) => [id, typeof profile.layout.visible[id] === "boolean" ? profile.layout.visible[id] : true]));
      setLayout({ order, visible });
      setTheme(profile.theme);
      setCompact(profile.compact);
      setProfileMessage("Dashboard profile imported.");
    } catch {
      setProfileMessage("That file is not a supported ByteBharat dashboard profile.");
    }
  };
  const toggle = (id) => setLayout((current) => ({ ...current, visible: { ...current.visible, [id]: !current.visible[id] } }));
  const move = (id, direction) => setLayout((current) => {
    const order = [...current.order], at = order.indexOf(id), to = at + direction;
    if (to < 0 || to >= order.length) return current;
    [order[at], order[to]] = [order[to], order[at]];
    return { ...current, order };
  });
  return <div className="drawer-backdrop" onMouseDown={(event) => event.target === event.currentTarget && close()}><aside className="customizer">
    <div className="drawer-heading"><div><span className="eyebrow">PERSONALIZE</span><h2>Dashboard settings</h2></div><button className="icon-button" onClick={close} aria-label="Close settings"><Icon name="close" /></button></div>
    <p>Reorder or hide dashboard widgets. Your choices are saved in this browser.</p>
    <h3>Widgets</h3><div className="widget-options">{layout.order.map((id, index) => <div className="widget-option" key={id}><label><input type="checkbox" checked={!!layout.visible[id]} onChange={() => toggle(id)} /><span>{WIDGETS.find((w) => w.id === id)?.label}</span></label><span className="move-buttons"><button disabled={index === 0} onClick={() => move(id, -1)} aria-label={"Move " + id + " up"}>↑</button><button disabled={index === layout.order.length - 1} onClick={() => move(id, 1)} aria-label={"Move " + id + " down"}>↓</button></span></div>)}</div>
    <h3>Appearance</h3><div className="appearance-buttons"><button className={theme === "light" ? "chosen" : ""} onClick={() => setTheme("light")}><Icon name="sun" />Light</button><button className={theme === "dark" ? "chosen" : ""} onClick={() => setTheme("dark")}><Icon name="moon" />Dark</button></div>
    <label className="compact-setting"><input type="checkbox" checked={compact} onChange={(e) => setCompact(e.target.checked)} />Use compact spacing</label>
    <h3>Portable profile</h3><p>Move your widget order, visibility, theme and spacing between browsers. Account data and sign-in details are never included.</p><div className="profile-actions"><button className="secondary-btn" onClick={exportProfile}>Export profile</button><button className="secondary-btn" onClick={() => profileFile.current?.click()}>Import profile</button><input ref={profileFile} className="profile-file" type="file" accept="application/json,.json" onChange={importProfile} /></div>{profileMessage && <p className="profile-message" role="status">{profileMessage}</p>}
    <button className="secondary-btn reset-btn" onClick={() => { ["layout", "theme", "compact"].forEach((key) => { localStorage.removeItem("bytebharat-" + key); localStorage.removeItem("northstar-" + key); }); location.reload(); }}>Reset dashboard layout</button>
  </aside></div>;
}
export default function App() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [apiError, setApiError] = useState("");
  const [token, setToken] = useState("");
  const [authError, setAuthError] = useState("");
  const [authBusy, setAuthBusy] = useState(false);
  const [profile, setProfile] = useState(null);
  const [deposits, setDeposits] = useState([]);
  const [loans, setLoans] = useState([]);
  const [paymentReceipt, setPaymentReceipt] = useState(null);
  const [inquiryResult, setInquiryResult] = useState(null);
  const [inquiryItems, setInquiryItems] = useState([]);
  const [inquiryBusy, setInquiryBusy] = useState(false);
  const [view, setView] = useState("Overview");
  const [mobileNavOpen, setMobileNavOpen] = useState(false);
  const [expandedNav, setExpandedNav] = useState(null);
  const [drawer, setDrawer] = useState(false);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState("");
  const [query, setQuery] = useState("");
  const [theme, setTheme] = useState(() => readPreference("theme", "light"));
  const [compact, setCompact] = useState(() => readPreference("compact", "false") === "true");
  const [layout, setLayout] = useState(() => {
    try { return JSON.parse(readPreference("layout", "")) || { order: DEFAULT_WIDGETS, visible: Object.fromEntries(DEFAULT_WIDGETS.map((id) => [id, true])) }; }
    catch { return { order: DEFAULT_WIDGETS, visible: Object.fromEntries(DEFAULT_WIDGETS.map((id) => [id, true])) }; }
  });
  const totalBalance = useMemo(() => data?.accounts.reduce((sum, account) => sum + Number(account.balance), 0) || 0, [data]);
  async function apiFetch(path, options = {}, fallback = "The request could not be completed.") {
    let response;
    try {
      response = await fetch(path, options);
    } catch {
      throw new Error("Unable to connect to ByteBharat. Check that the backend is running and try again.");
    }
    let body = null;
    if (response.status !== 204) {
      const responseText = await response.text();
      if (responseText.trim()) {
        try { body = JSON.parse(responseText); }
        catch {
          if (response.ok) throw new Error("The server returned an unexpected response. Please try again.");
        }
      }
    }
    if (!response.ok) {
      const backendMessage = body?.message || body?.detail || body?.title;
      const friendlyByStatus = {
        400: "Some details are missing or invalid. Please review them and try again.",
        401: "Your session has expired or your sign-in details are incorrect. Please sign in again.",
        403: "You are not authorized to perform this action.",
        404: "The requested item could not be found.",
        409: "This request conflicts with the current account state. Refresh and try again.",
        429: "Too many requests. Please wait a moment and try again.",
      };
      const message = response.status >= 500
        ? "The banking service is temporarily unavailable. Please try again shortly."
        : backendMessage || friendlyByStatus[response.status] || fallback;
      throw new Error(message);
    }
    return body;
  }
  async function load(accessToken = token, authenticatedProfile = profile) {
    setLoading(true); setApiError("");
    try {
      const dashboard = await apiFetch("/api/core/dashboard", { headers: { Authorization: "Bearer " + accessToken } }, "Could not load your banking dashboard.");
      setData({ ...dashboard, profile: authenticatedProfile || dashboard.profile });
    } catch (error) {
      if (error.message.includes("session has expired")) { setToken(""); setData(null); }
      setApiError(error.message || "Could not load your banking dashboard. Please try again.");
    } finally { setLoading(false); }
  }
  useEffect(() => {
    let icon = document.querySelector('link[rel="icon"]');
    if (!icon) { icon = document.createElement("link"); icon.rel = "icon"; document.head.appendChild(icon); }
    icon.type = "image/svg+xml"; icon.href = brandIcon;
  }, []);
  useEffect(() => { localStorage.setItem("bytebharat-layout", JSON.stringify(layout)); }, [layout]);
  useEffect(() => { localStorage.setItem("bytebharat-theme", theme); }, [theme]);
  useEffect(() => { localStorage.setItem("bytebharat-compact", String(compact)); }, [compact]);
  useEffect(() => {
    if (!mobileNavOpen) return;
    const closeOnEscape = (event) => { if (event.key === "Escape") setMobileNavOpen(false); };
    document.addEventListener("keydown", closeOnEscape);
    return () => document.removeEventListener("keydown", closeOnEscape);
  }, [mobileNavOpen]);
  async function login(userId, password) {
    setAuthBusy(true); setAuthError("");
    try {
      const body = await apiFetch("/api/auth/login", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ userId, password }) }, "Sign-in failed. Check your details and try again.");
      setToken(body.accessToken);
      const userProfile = await apiFetch("/api/auth/me", { headers: { Authorization: "Bearer " + body.accessToken } }, "Could not load your user profile.");
      setProfile(userProfile);
      await load(body.accessToken, userProfile);
    } catch (error) { setAuthError(error.message || "Unable to sign in."); }
    finally { setAuthBusy(false); }
  }
  function signOut() { setToken(""); setData(null); setProfile(null); setAuthError(""); setView("Overview"); }
  async function apiRequest(path, options = {}) {
    return apiFetch(path, { ...options, headers: { ...(options.headers || {}), Authorization: "Bearer " + token } });
  }
  async function navigate(item) {
    setView(item); setNotice(""); setMobileNavOpen(false);
    try {
      const route = INQUIRY_ROUTES[item];
      if (route) {
        setInquiryBusy(true); setInquiryResult(null);
        let records = route.collection === "accounts" ? data.accounts : await apiRequest(route.endpoint);
        if (route.collection === "deposits") setDeposits(records);
        if (route.collection === "loans") setLoans(records);
        setInquiryItems(records.map((record) => ({
          id: record.id,
          name: route.collection === "accounts"
            ? `${record.name} · ${record.maskedNumber}`
            : route.collection === "deposits"
              ? `${record.id} · ${record.tenureMonths} months · ${money(record.principal)}`
              : `${record.id} · ${record.purpose} · ${money(record.amount)}`
        })));
        if (records.length) {
          const record = records[0];
          const suffix = route.mode === "statement" ? "/statement" : "";
          setInquiryResult(await apiRequest(`${route.endpoint}/${encodeURIComponent(record.id)}${suffix}`));
        }
        return;
      }
      if (item === "Deposits") setDeposits(await apiRequest("/api/modules/deposits"));
      if (item === "Loans") setLoans(await apiRequest("/api/modules/loans"));
      if (item === "Profile") { const userProfile=await apiRequest("/api/auth/me");setProfile(userProfile);setData(current=>current?{...current,profile:userProfile}:current); }
      if (item === "Accounts") await load();
    } catch (error) { setNotice(error.message); }
    finally { if (INQUIRY_ROUTES[item]) setInquiryBusy(false); }
  }
  async function selectInquiryRecord(item, recordId) {
    const route = INQUIRY_ROUTES[item];
    if (!route) return;
    setInquiryBusy(true);
    try {
      const suffix = route.mode === "statement" ? "/statement" : "";
      setInquiryResult(await apiRequest(`${route.endpoint}/${encodeURIComponent(recordId)}${suffix}`));
    } catch (error) { setNotice(error.message); }
    finally { setInquiryBusy(false); }
  }
  async function requestReset(payload) {
    return apiFetch("/api/auth/password-reset/request", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(payload) }, "Could not request a password reset. Please try again.");
  }
  async function completeReset(payload) {
    await apiFetch("/api/auth/password-reset/complete", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(payload) }, "Could not reset your password. Please try again.");
  }
  async function openCasa(payload) { setBusy(true); try { await apiRequest("/api/modules/casa", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(payload) }); await load(); setNotice("Account opened."); } catch(e) { setNotice(e.message); } finally { setBusy(false); } }
  async function renameAccount(accountId,name) { setBusy(true);try { await apiRequest(`/api/modules/casa/${encodeURIComponent(accountId)}`,{method:"PUT",headers:{"Content-Type":"application/json"},body:JSON.stringify({name})});await load();setNotice("Account details saved."); } catch(e){setNotice(e.message);}finally{setBusy(false);} }
  async function openDeposit(payload) { setBusy(true); try { const item=await apiRequest("/api/modules/deposits",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(payload)});setDeposits(current=>[...current,item]);setNotice("Fixed deposit opened "); } catch(e) { setNotice(e.message); } finally { setBusy(false); } }
  async function applyLoan(payload) { setBusy(true); try { const item=await apiRequest("/api/modules/loans",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(payload)});setLoans(current=>[...current,item]);setNotice("Loan application submitted."); } catch(e) { setNotice(e.message); } finally { setBusy(false); } }
  async function makePayment(payload) { setBusy(true);setPaymentReceipt(null);try {const item=await apiRequest("/api/modules/payments",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(payload)});setPaymentReceipt(item);await load();}catch(e){setNotice(e.message);}finally{setBusy(false);}}
  async function saveProfile(payload) { setBusy(true);try{const updated=await apiRequest("/api/auth/profile",{method:"PATCH",headers:{"Content-Type":"application/json"},body:JSON.stringify(payload)});setProfile(updated);setData(current=>current?{...current,profile:updated}:current);setNotice("Profile details saved.");}catch(e){setNotice(e.message);}finally{setBusy(false);}}
  async function transfer(payload) {
    setBusy(true); setNotice("");
    try {
      const body = await apiFetch("/api/core/transfers", { method: "POST", headers: { "Content-Type": "application/json", Authorization: "Bearer " + token }, body: JSON.stringify(payload) }, "Transfer could not be completed. Please try again.");
      setData(body.dashboard); setNotice(body.message); setView("Overview");
    } catch (error) { setNotice(error.message); }
    finally { setBusy(false); }
  }
  async function freezeCard(card) {
    try {
      await apiFetch("/api/core/cards/" + card.id, { method: "PATCH", headers: { "Content-Type": "application/json", Authorization: "Bearer " + token }, body: JSON.stringify({ frozen: !card.frozen }) }, "Could not update the card.");
      await load();
    } catch (error) { setNotice(error.message); }
  }
  if (loading && token && !data) return <div className="loading-screen"><div className="spinner" /><p>Connecting to the banking service…</p></div>;
  if (!token || !data) return <Welcome busy={authBusy} error={authError || apiError} onLogin={login} onResetRequest={requestReset} onResetComplete={completeReset} />;
  const page = !data ? null : ({
    Overview: <Overview data={data} layout={layout} query={query} setView={setView} />,
    Accounts: <CasaModule accounts={data.accounts} onOpen={openCasa} onRename={renameAccount} busy={busy} />,
    "Account Details": <ProductInquiryModule key={view} product="Account" mode="details" items={inquiryItems} result={inquiryResult} onSelect={(id) => selectInquiryRecord(view, id)} busy={inquiryBusy} />,
    "Account Statements": <ProductInquiryModule key={view} product="Account" mode="statement" items={inquiryItems} result={inquiryResult} onSelect={(id) => selectInquiryRecord(view, id)} busy={inquiryBusy} />,
    Deposits: <DepositsModule accounts={data.accounts} deposits={deposits} onOpen={openDeposit} busy={busy} />,
    "Deposit Details": <ProductInquiryModule key={view} product="Deposit" mode="details" items={inquiryItems} result={inquiryResult} onSelect={(id) => selectInquiryRecord(view, id)} busy={inquiryBusy} />,
    "Deposit Statements": <ProductInquiryModule key={view} product="Deposit" mode="statement" items={inquiryItems} result={inquiryResult} onSelect={(id) => selectInquiryRecord(view, id)} busy={inquiryBusy} />,
    Loans: <LoansModule loans={loans} onApply={applyLoan} busy={busy} />,
    "Loan Details": <ProductInquiryModule key={view} product="Loan" mode="details" items={inquiryItems} result={inquiryResult} onSelect={(id) => selectInquiryRecord(view, id)} busy={inquiryBusy} />,
    "Loan Statements": <ProductInquiryModule key={view} product="Loan" mode="statement" items={inquiryItems} result={inquiryResult} onSelect={(id) => selectInquiryRecord(view, id)} busy={inquiryBusy} />,
    Payments: <PaymentsModule accounts={data.accounts} onPay={makePayment} busy={busy} receipt={paymentReceipt} />,
    Profile: <ProfileModule profile={profile || {}} onSave={saveProfile} busy={busy} />,
    Transfers: <TransfersPage data={data} onTransfer={transfer} busy={busy} />,
    Cards: <CardsPage data={data} onFreeze={freezeCard} />,
    Statements: <StatementsPage transactions={data.transactions} />,
    Insights: <InsightsPage insights={data.insights} />
  })[view];
  return <div className={"app-frame theme-" + theme + (compact ? " compact" : "")}>
    <aside className={"sidebar" + (mobileNavOpen ? " open" : "")} id="sidebar"><span className="sidebar-label">PERSONAL BANKING</span><nav className="banking-nav" aria-label="Banking navigation">
      <button className={"nav-item primary-nav " + (view === "Overview" ? "active" : "")} onClick={() => navigate("Overview")} aria-label="Dashboard" data-tooltip="Dashboard"><Icon name="home" /><span className="nav-text">Dashboard</span></button>
      {NAV_GROUPS.map((group) => <div className="nav-group" key={group.id}><button className="nav-group-toggle" aria-label={group.label} data-tooltip={group.label} aria-expanded={expandedNav === group.id} onClick={() => setExpandedNav((current) => current === group.id ? null : group.id)}><Icon name={group.icon} /><span>{group.label}</span><i className={expandedNav === group.id ? "expanded" : ""}>⌄</i></button>{expandedNav === group.id && <div className="nav-submenu">{group.items.map((item) => <div className="nav-product" key={item}><button className={"nav-item " + (view === item ? "active" : "")} onClick={() => navigate(item)}><span className="nav-dot" />{item}</button>{PRODUCT_SUBMENUS[item]?.map((subitem) => <button className={"nav-item nav-child " + (view === subitem.view ? "active" : "")} key={subitem.view} onClick={() => navigate(subitem.view)}><span className="nav-dot" />{subitem.label}</button>)}</div>)}</div>}</div>)}
    </nav><div className="sidebar-spacer" /><div className="sidebar-note"><b>Account activity</b><span>Transfers update only the in-memory account ledger.</span></div><div className="profile"><span className="avatar">{data?.profile.initials || "AH"}</span><span><b>{profile?.name || data?.profile.name || "Account holder"}</b><small>Account · {profile?.userId || data?.profile.customerId}</small></span></div></aside>
    {mobileNavOpen && <button className="sidebar-backdrop" aria-label="Close navigation menu" onClick={() => setMobileNavOpen(false)} />}
    <main className="main-area"><header className="topbar"><div className="topbar-left"><button className="icon-button mobile-menu" onClick={() => setMobileNavOpen((open) => !open)} aria-label={mobileNavOpen ? "Close navigation" : "Open navigation"} aria-expanded={mobileNavOpen} aria-controls="sidebar"><Icon name={mobileNavOpen ? "close" : "menu"} /></button><span className="breadcrumb"><strong>Personal banking</strong><b>/</b> {view}</span></div><div className="topbar-brand"><Brand /></div><div className="topbar-actions"><label className="search-box"><Icon name="search" /><input aria-label="Search transactions" placeholder="Search activity" value={query} onChange={(e) => setQuery(e.target.value)} /></label><button className="icon-button" onClick={() => setTheme(theme === "light" ? "dark" : "light")} aria-label="Toggle color theme"><Icon name={theme === "light" ? "moon" : "sun"} /></button><button className="icon-button" onClick={() => setNotice("You are all caught up.")} aria-label="Notifications"><Icon name="bell" /><i className="notification-dot" /></button><button className="customize-button" onClick={() => setDrawer(true)}><Icon name="edit" size={16} />Customize</button><button className="secondary-btn" onClick={signOut}>Sign out</button></div></header>
      <div className="service-banner">BYTEBHARAT · BANKING SERVICES</div>
      {apiError && <div className="inline-error">{apiError}<button onClick={load}>Retry</button></div>}
      {notice && <div className="inline-notice">{notice}<button onClick={() => setNotice("")} aria-label="Dismiss">×</button></div>}
      {view === "Overview" ? <div className="page-heading"><div><span className="eyebrow">MONDAY · YOUR MONEY AT A GLANCE</span><h1>{"Good morning, " + (data?.profile.name.split(" ")[0] || "there")}</h1><p>Your account position and recent activity.</p></div><span className="as-of">As of {new Date(data?.updatedAt || Date.now()).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" })} IST</span></div> : <div className="page-meta"><span className="as-of">As of {new Date(data?.updatedAt || Date.now()).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" })} IST</span></div>}
      {view === "Overview" && <section className="overview-art-banner"><div><span className="eyebrow">BYTEBHARAT · YOUR FINANCIAL OVERVIEW</span><h2>Everyday banking,<br/>at a glance.</h2><p>Accounts, savings and activity in one place.</p></div><img src={overviewArt} alt="Savings, growth and cards illustration" /></section>}
      {view === "Overview" && <div className="overview-summary"><span><b>{money(totalBalance)}</b> total across {data?.accounts.length || 0} accounts</span><span className="summary-status"><i /> API connected</span></div>}
      {page}
      <footer className="page-footer">No bank or payment network is connected. Transfers do not move real funds.</footer>
    </main>
    {drawer && <CustomizePanel layout={layout} setLayout={setLayout} theme={theme} setTheme={setTheme} compact={compact} setCompact={setCompact} close={() => setDrawer(false)} />}
  </div>;
}
