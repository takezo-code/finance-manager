// RELATIVE paths (no leading "/"): work on localhost:8080
// and also behind a reverse proxy under /finance/ in the future.
const ACCOUNTS_API = "api/accounts";
const CATEGORIES_API = "api/categories";

const money = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

const ACCOUNT_TYPE_LABELS = { CHECKING: "Checking", SAVINGS: "Savings", WALLET: "Wallet" };
const CATEGORY_TYPE_LABELS = { INCOME: "Income", EXPENSE: "Expense" };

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

/** Builds one list row: name on the left, tag/extra info + delete button on the right. */
function listItem({ name, tagText, tagClass, extra, onDelete }) {
  const li = document.createElement("li");

  const nameEl = document.createElement("span");
  nameEl.textContent = name; // textContent prevents HTML injection (XSS)

  const actions = document.createElement("span");
  actions.className = "actions";

  if (extra) {
    const extraEl = document.createElement("span");
    extraEl.className = "amount-value";
    extraEl.textContent = extra;
    actions.append(extraEl);
  }

  const tag = document.createElement("span");
  tag.className = `tag ${tagClass}`;
  tag.textContent = tagText;

  const deleteButton = document.createElement("button");
  deleteButton.className = "delete-button";
  deleteButton.textContent = "Delete";
  deleteButton.addEventListener("click", onDelete);

  actions.append(tag, deleteButton);
  li.append(nameEl, actions);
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

// ---------- Accounts ----------

const accountForm = document.getElementById("account-form");
const accountList = document.getElementById("account-list");
const accountsTotal = document.getElementById("accounts-total");
const accountMessage = document.getElementById("account-message");

async function loadAccounts() {
  const response = await fetch(`${ACCOUNTS_API}?size=100&sort=name,asc`);
  if (!response.ok) {
    showMessage(accountMessage, await readError(response), true);
    return;
  }

  const page = await response.json();
  accountList.replaceChildren(...page.content.map((account) => listItem({
    name: account.name,
    tagText: ACCOUNT_TYPE_LABELS[account.type],
    tagClass: "account",
    extra: money.format(account.initialBalance),
    onDelete: () => deleteResource(`${ACCOUNTS_API}/${account.id}`, account.name, accountMessage, loadAccounts),
  })));

  // Display-only sum. Real balance math belongs to the backend (BigDecimal).
  const total = page.content.reduce((sum, account) => sum + Number(account.initialBalance), 0);
  accountsTotal.textContent = `Total: ${money.format(total)}`;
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

  const response = await fetch(`${CATEGORIES_API}?${params}`);
  if (!response.ok) {
    showMessage(categoryMessage, await readError(response), true);
    return;
  }

  const page = await response.json(); // { content: [...], page: {...} }
  categoryList.replaceChildren(...page.content.map((category) => listItem({
    name: category.name,
    tagText: CATEGORY_TYPE_LABELS[category.type],
    tagClass: category.type.toLowerCase(),
    onDelete: () => deleteResource(`${CATEGORIES_API}/${category.id}`, category.name, categoryMessage, loadCategories),
  })));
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
});

categoryTypeFilter.addEventListener("change", loadCategories);

// ---------- Start ----------

loadAccounts();
loadCategories();
