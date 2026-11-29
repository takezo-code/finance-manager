// RELATIVE paths (no leading "/"): work on localhost:8080
// and also behind a reverse proxy under /finance/ in the future.
const ACCOUNTS_API = "api/accounts";
const CATEGORIES_API = "api/categories";
const TRANSACTIONS_API = "api/transactions";
const GOALS_API = "api/goals";
const REPORTS_API = "api/reports";

const money = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const dateFormat = new Intl.DateTimeFormat("pt-BR", { timeZone: "UTC" });

const ACCOUNT_TYPE_LABELS = { CHECKING: "Checking", SAVINGS: "Savings", WALLET: "Wallet" };
const CATEGORY_TYPE_LABELS = { INCOME: "Income", EXPENSE: "Expense" };
const GOAL_STATUS_LABELS = { IN_PROGRESS: "In progress", COMPLETED: "Completed", OVERDUE: "Overdue" };

// ---------- Shared helpers ----------

function showMessage(element, text, isError = false) {
  element.textContent = text;
  element.classList.toggle("error", isError);
}

// The API returns errors as ProblemDetail: { title, detail, errors: { field: message } }
async function readError(response) {
  try {
    const problem = await response.json();
    if (problem.errors) {
      return Object.entries(problem.errors).map(([field, msg]) => `${field} ${msg}`).join(", ");
    }
    return problem.detail || problem.title || `Error ${response.status}`;
  } catch {
    return `Error ${response.status}`;
  }
}

async function postJson(url, data) {
  return fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });
}

/** GET a paginated endpoint and return its "content" array (or show the error). */
async function fetchAll(url, messageElement) {
  const response = await fetch(url);
  if (!response.ok) {
    showMessage(messageElement, await readError(response), true);
    return null;
  }
  return (await response.json()).content;
}

/** Builds one list row: name on the left, tag/extra info + delete button on the right. */
function listItem({ name, subtitle, tagText, tagClass, extra, extraClass, onDelete }) {
  const li = document.createElement("li");

  const left = document.createElement("span");
  left.className = "item-main";
  const nameEl = document.createElement("span");
  nameEl.textContent = name; // textContent prevents HTML injection (XSS)
  left.append(nameEl);
  if (subtitle) {
    const subtitleEl = document.createElement("small");
    subtitleEl.textContent = subtitle;
    left.append(subtitleEl);
  }

  const actions = document.createElement("span");
  actions.className = "actions";

  if (extra) {
    const extraEl = document.createElement("span");
    extraEl.className = `amount-value ${extraClass ?? ""}`;
    extraEl.textContent = extra;
    actions.append(extraEl);
  }

  if (tagText) {
    const tag = document.createElement("span");
    tag.className = `tag ${tagClass}`;
    tag.textContent = tagText;
    actions.append(tag);
  }

  const deleteButton = document.createElement("button");
  deleteButton.className = "delete-button";
  deleteButton.textContent = "Delete";
  deleteButton.addEventListener("click", onDelete);
  actions.append(deleteButton);

  li.append(left, actions);
  return li;
}

async function deleteResource(url, label, messageElement, reload) {
  if (!confirm(`Delete "${label}"?`)) return;

  const response = await fetch(url, { method: "DELETE" });
  if (!response.ok) {
    showMessage(messageElement, await readError(response), true);
    return;
  }
  showMessage(messageElement, `"${label}" deleted.`);
  reload();
}

function fillSelect(select, items, { placeholder, label }) {
  const previous = select.value;
  const options = items.map((item) => new Option(label(item), item.id));
  select.replaceChildren(new Option(placeholder, ""), ...options);
  select.value = previous; // keep the user's choice when the list is refreshed
}

// ---------- Monthly report ----------

const reportFilters = document.getElementById("report-filters");
const reportMessage = document.getElementById("report-message");

/** One category row: name, total and a bar whose width is the category's share of its type. */
function breakdownItem(line, type) {
  const li = document.createElement("li");
  li.className = "breakdown-item";

  const header = document.createElement("div");
  header.className = "breakdown-header";
  const name = document.createElement("span");
  name.textContent = line.category.name;
  const value = document.createElement("span");
  value.className = "amount-value";
  value.textContent = `${money.format(line.total)} · ${line.percentage}%`;
  header.append(name, value);

  const bar = document.createElement("div");
  bar.className = "share-bar";
  const fill = document.createElement("div");
  fill.className = `share-fill ${type}`;
  fill.style.width = `${line.percentage}%`;
  bar.append(fill);

  li.append(header, bar);
  return li;
}

function renderBreakdown(listId, lines, type, emptyText) {
  const list = document.getElementById(listId);
  if (lines.length === 0) {
    const empty = document.createElement("li");
    empty.className = "empty";
    empty.textContent = emptyText;
    list.replaceChildren(empty);
    return;
  }
  list.replaceChildren(...lines.map((line) => breakdownItem(line, type)));
}

async function loadReport() {
  const params = new URLSearchParams();
  for (const [key, value] of new FormData(reportFilters)) {
    if (value) params.set(key, value); // empty month = current month, empty account = all accounts
  }

  const response = await fetch(`${REPORTS_API}/monthly?${params}`);
  if (!response.ok) {
    showMessage(reportMessage, await readError(response), true);
    return;
  }
  showMessage(reportMessage, "");

  // All the math (totals, balance, percentages) comes ready from the backend.
  const report = await response.json();
  document.getElementById("report-income").textContent = money.format(report.totalIncome);
  document.getElementById("report-expense").textContent = money.format(report.totalExpense);
  const balance = document.getElementById("report-balance");
  balance.textContent = money.format(report.balance);
  balance.classList.toggle("income", report.balance >= 0);
  balance.classList.toggle("expense", report.balance < 0);

  renderBreakdown("report-expenses", report.expenses, "expense", "No expenses this month.");
  renderBreakdown("report-incomes", report.income, "income", "No income this month.");
}

reportFilters.addEventListener("change", loadReport);

// ---------- Transactions ----------

const transactionForm = document.getElementById("transaction-form");
const transactionList = document.getElementById("transaction-list");
const transactionsCount = document.getElementById("transactions-count");
const transactionMessage = document.getElementById("transaction-message");
const transactionFilters = document.getElementById("transaction-filters");

async function loadTransactions() {
  const params = new URLSearchParams({ size: "50" });
  for (const [key, value] of new FormData(transactionFilters)) {
    if (value) params.set(key, value); // only send the filters that were filled
  }

  const response = await fetch(`${TRANSACTIONS_API}?${params}`);
  if (!response.ok) {
    showMessage(transactionMessage, await readError(response), true);
    return;
  }

  const page = await response.json();
  transactionsCount.textContent = `${page.page.totalElements} found`;
  transactionList.replaceChildren(...page.content.map((transaction) => {
    const isIncome = transaction.type === "INCOME";
    return listItem({
      name: transaction.description,
      subtitle: `${dateFormat.format(new Date(transaction.date))} · ${transaction.category.name} · ${transaction.account.name}`,
      extra: `${isIncome ? "+" : "−"} ${money.format(transaction.amount)}`,
      extraClass: isIncome ? "income" : "expense",
      onDelete: () => deleteResource(`${TRANSACTIONS_API}/${transaction.id}`, transaction.description,
        transactionMessage, refreshAfterTransactionChange),
    });
  }));
}

function refreshAfterTransactionChange() {
  loadTransactions();
  loadAccounts(); // balances changed
  loadGoals(); // goal progress follows the balances
  loadReport(); // the month's totals changed
}

transactionForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(transactionForm));

  const response = await postJson(TRANSACTIONS_API, data);
  if (!response.ok) {
    showMessage(transactionMessage, await readError(response), true);
    return;
  }

  const created = await response.json();
  showMessage(transactionMessage, `Transaction "${created.description}" created.`);
  transactionForm.reset();
  transactionForm.date.valueAsDate = new Date();
  refreshAfterTransactionChange();
});

transactionFilters.addEventListener("change", loadTransactions);

// ---------- Goals ----------

const goalForm = document.getElementById("goal-form");
const goalList = document.getElementById("goal-list");
const goalMessage = document.getElementById("goal-message");

function goalItem(goal) {
  const { progress } = goal;
  const statusClass = progress.status.toLowerCase().replace("_", "-");

  const li = document.createElement("li");
  li.className = "goal";

  const header = document.createElement("div");
  header.className = "goal-header";
  const name = document.createElement("span");
  name.className = "goal-name";
  name.textContent = goal.name;
  const actions = document.createElement("span");
  actions.className = "actions";
  const tag = document.createElement("span");
  tag.className = `tag ${statusClass}`;
  tag.textContent = GOAL_STATUS_LABELS[progress.status];
  const deleteButton = document.createElement("button");
  deleteButton.className = "delete-button";
  deleteButton.textContent = "Delete";
  deleteButton.addEventListener("click",
    () => deleteResource(`${GOALS_API}/${goal.id}`, goal.name, goalMessage, loadGoals));
  actions.append(tag, deleteButton);
  header.append(name, actions);

  // <progress> is the native HTML progress bar (accessible by default).
  const bar = document.createElement("progress");
  bar.className = statusClass;
  bar.max = 100;
  bar.value = progress.percentage;
  bar.setAttribute("aria-label", `${goal.name}: ${progress.percentage}%`);

  const details = document.createElement("small");
  const parts = [
    `${money.format(progress.savedAmount)} of ${money.format(goal.targetAmount)} (${progress.percentage}%)`,
    goal.account.name,
    `until ${dateFormat.format(new Date(goal.deadline))}`,
  ];
  if (progress.status === "IN_PROGRESS") {
    parts.push(`save ${money.format(progress.monthlySavingNeeded)}/month`);
  }
  details.textContent = parts.join(" · ");

  li.append(header, bar, details);
  return li;
}

async function loadGoals() {
  const goals = await fetchAll(`${GOALS_API}?size=100`, goalMessage);
  if (!goals) return;
  goalList.replaceChildren(...goals.map(goalItem));
}

goalForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(goalForm));

  const response = await postJson(GOALS_API, data);
  if (!response.ok) {
    showMessage(goalMessage, await readError(response), true);
    return;
  }

  const created = await response.json();
  showMessage(goalMessage, `Goal "${created.name}" created.`);
  goalForm.reset();
  loadGoals();
});

// ---------- Accounts ----------

const accountForm = document.getElementById("account-form");
const accountList = document.getElementById("account-list");
const accountsTotal = document.getElementById("accounts-total");
const accountMessage = document.getElementById("account-message");

async function loadAccounts() {
  const accounts = await fetchAll(`${ACCOUNTS_API}?size=100&sort=name,asc`, accountMessage);
  if (!accounts) return;

  accountList.replaceChildren(...accounts.map((account) => listItem({
    name: account.name,
    subtitle: `Initial: ${money.format(account.initialBalance)}`,
    tagText: ACCOUNT_TYPE_LABELS[account.type],
    tagClass: "account",
    extra: money.format(account.currentBalance),
    extraClass: account.currentBalance < 0 ? "expense" : "",
    onDelete: () => deleteResource(`${ACCOUNTS_API}/${account.id}`, account.name, accountMessage, loadAccounts),
  })));

  // Display-only sum. Real balance math is done by the backend (BigDecimal).
  const total = accounts.reduce((sum, account) => sum + Number(account.currentBalance), 0);
  accountsTotal.textContent = `Total: ${money.format(total)}`;

  const label = (account) => account.name;
  fillSelect(document.getElementById("transaction-account"), accounts, { placeholder: "Account", label });
  fillSelect(document.getElementById("filter-account"), accounts, { placeholder: "All accounts", label });
  fillSelect(document.getElementById("goal-account"), accounts, { placeholder: "Account", label });
  fillSelect(document.getElementById("report-account"), accounts, { placeholder: "All accounts", label });
}

accountForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(accountForm));

  const response = await postJson(ACCOUNTS_API, data);
  if (!response.ok) {
    showMessage(accountMessage, await readError(response), true);
    return;
  }

  const created = await response.json();
  showMessage(accountMessage, `Account "${created.name}" created.`);
  accountForm.reset();
  loadAccounts();
});

// ---------- Categories ----------

const categoryForm = document.getElementById("category-form");
const categoryList = document.getElementById("category-list");
const categoryTypeFilter = document.getElementById("category-type-filter");
const categoryMessage = document.getElementById("category-message");

async function loadCategories() {
  const params = new URLSearchParams({ size: "100", sort: "name,asc" });
  if (categoryTypeFilter.value) params.set("type", categoryTypeFilter.value);

  const categories = await fetchAll(`${CATEGORIES_API}?${params}`, categoryMessage);
  if (!categories) return;

  categoryList.replaceChildren(...categories.map((category) => listItem({
    name: category.name,
    tagText: CATEGORY_TYPE_LABELS[category.type],
    tagClass: category.type.toLowerCase(),
    onDelete: () => deleteResource(`${CATEGORIES_API}/${category.id}`, category.name, categoryMessage, loadCategories),
  })));
}

/** The transaction form always lists every category, regardless of the filter above. */
async function loadCategoryOptions() {
  const categories = await fetchAll(`${CATEGORIES_API}?size=100&sort=type,desc&sort=name,asc`, transactionMessage);
  if (!categories) return;
  fillSelect(document.getElementById("transaction-category"), categories, {
    placeholder: "Category",
    label: (category) => `${category.name} (${CATEGORY_TYPE_LABELS[category.type]})`,
  });
}

categoryForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(categoryForm));

  const response = await postJson(CATEGORIES_API, data);
  if (!response.ok) {
    showMessage(categoryMessage, await readError(response), true);
    return;
  }

  const created = await response.json();
  showMessage(categoryMessage, `Category "${created.name}" created.`);
  categoryForm.reset();
  loadCategories();
  loadCategoryOptions();
});

categoryTypeFilter.addEventListener("change", loadCategories);

// ---------- Start ----------

transactionForm.date.valueAsDate = new Date();
// "yyyy-MM" in LOCAL time (toISOString() is UTC and would jump to next month at night on the last day).
const now = new Date();
reportFilters.month.value = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}`;
loadAccounts();
loadCategories();
loadCategoryOptions();
loadTransactions();
loadGoals();
loadReport();
