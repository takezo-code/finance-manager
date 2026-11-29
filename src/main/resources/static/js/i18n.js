// Translations for the page (English and Portuguese), with no library.
//
// - Static text in index.html is marked with data-i18n="key" (or data-i18n-placeholder,
//   data-i18n-aria-label) and filled by applyTranslations().
// - Text built in app.js uses t("key", { name: "value" }).
// - Every API call sends the chosen language in the Accept-Language header, so error
//   messages from the backend come back in the same language as the page.
//
// Data typed by the user (account and category names, descriptions) is never translated.

const TRANSLATIONS = {
  en: {
    "app.title": "Finance Manager",
    "app.apiDocs": "API documentation →",
    "app.language": "Language",

    "common.add": "Add",
    "common.delete": "Delete",
    "common.account": "Account",
    "common.category": "Category",
    "common.allAccounts": "All accounts",
    "common.allTypes": "All types",
    "common.all": "All",
    "common.income": "Income",
    "common.expenses": "Expenses",
    "common.from": "From",
    "common.to": "To",
    "common.confirmDelete": "Delete \"{name}\"?",
    "common.deleted": "\"{name}\" deleted.",
    "common.error": "Error {status}",

    "accountType.CHECKING": "Checking",
    "accountType.SAVINGS": "Savings",
    "accountType.WALLET": "Wallet",
    "categoryType.INCOME": "Income",
    "categoryType.EXPENSE": "Expense",
    "goalStatus.IN_PROGRESS": "In progress",
    "goalStatus.COMPLETED": "Completed",
    "goalStatus.OVERDUE": "Overdue",

    // Field names shown next to validation errors: "amount must be greater than zero"
    "field.name": "name",
    "field.type": "type",
    "field.description": "description",
    "field.amount": "amount",
    "field.date": "date",
    "field.accountId": "account",
    "field.categoryId": "category",
    "field.initialBalance": "initial balance",
    "field.targetAmount": "target amount",
    "field.deadline": "deadline",

    "report.title": "Monthly report",
    "report.month": "Month",
    "report.account": "Report account",
    "report.balance": "Balance",
    "report.expensesByCategory": "Expenses by category",
    "report.incomeByCategory": "Income by category",
    "report.noExpenses": "No expenses this month.",
    "report.noIncome": "No income this month.",

    "transaction.new": "New transaction",
    "transaction.list": "Transactions",
    "transaction.description": "Description",
    "transaction.amount": "Amount",
    "transaction.filterAccount": "Filter by account",
    "transaction.filterType": "Filter by type",
    "transaction.found": "{count} found",
    "transaction.created": "Transaction \"{name}\" created.",

    "goal.new": "New goal",
    "goal.list": "Goals",
    "goal.name": "Goal name",
    "goal.target": "Target amount",
    "goal.deadline": "Deadline",
    "goal.progress": "{saved} of {target} ({percentage}%)",
    "goal.until": "until {date}",
    "goal.monthly": "save {amount}/month",
    "goal.created": "Goal \"{name}\" created.",

    "account.new": "New account",
    "account.list": "Accounts",
    "account.name": "Account name",
    "account.initialBalance": "Initial balance",
    "account.initial": "Initial: {amount}",
    "account.total": "Total: {amount}",
    "account.created": "Account \"{name}\" created.",

    "category.new": "New category",
    "category.list": "Categories",
    "category.name": "Category name",
    "category.created": "Category \"{name}\" created.",
  },

  pt: {
    "app.title": "Finance Manager",
    "app.apiDocs": "Documentação da API →",
    "app.language": "Idioma",

    "common.add": "Adicionar",
    "common.delete": "Excluir",
    "common.account": "Conta",
    "common.category": "Categoria",
    "common.allAccounts": "Todas as contas",
    "common.allTypes": "Todos os tipos",
    "common.all": "Todas",
    "common.income": "Receitas",
    "common.expenses": "Despesas",
    "common.from": "De",
    "common.to": "Até",
    "common.confirmDelete": "Excluir \"{name}\"?",
    "common.deleted": "\"{name}\" excluído(a).",
    "common.error": "Erro {status}",

    "accountType.CHECKING": "Corrente",
    "accountType.SAVINGS": "Poupança",
    "accountType.WALLET": "Carteira",
    "categoryType.INCOME": "Receita",
    "categoryType.EXPENSE": "Despesa",
    "goalStatus.IN_PROGRESS": "Em andamento",
    "goalStatus.COMPLETED": "Concluída",
    "goalStatus.OVERDUE": "Atrasada",

    "field.name": "nome",
    "field.type": "tipo",
    "field.description": "descrição",
    "field.amount": "valor",
    "field.date": "data",
    "field.accountId": "conta",
    "field.categoryId": "categoria",
    "field.initialBalance": "saldo inicial",
    "field.targetAmount": "valor da meta",
    "field.deadline": "prazo",

    "report.title": "Relatório mensal",
    "report.month": "Mês",
    "report.account": "Conta do relatório",
    "report.balance": "Saldo",
    "report.expensesByCategory": "Despesas por categoria",
    "report.incomeByCategory": "Receitas por categoria",
    "report.noExpenses": "Nenhuma despesa neste mês.",
    "report.noIncome": "Nenhuma receita neste mês.",

    "transaction.new": "Nova transação",
    "transaction.list": "Transações",
    "transaction.description": "Descrição",
    "transaction.amount": "Valor",
    "transaction.filterAccount": "Filtrar por conta",
    "transaction.filterType": "Filtrar por tipo",
    "transaction.found": "{count} encontrada(s)",
    "transaction.created": "Transação \"{name}\" criada.",

    "goal.new": "Nova meta",
    "goal.list": "Metas",
    "goal.name": "Nome da meta",
    "goal.target": "Valor da meta",
    "goal.deadline": "Prazo",
    "goal.progress": "{saved} de {target} ({percentage}%)",
    "goal.until": "até {date}",
    "goal.monthly": "guardar {amount}/mês",
    "goal.created": "Meta \"{name}\" criada.",

    "account.new": "Nova conta",
    "account.list": "Contas",
    "account.name": "Nome da conta",
    "account.initialBalance": "Saldo inicial",
    "account.initial": "Inicial: {amount}",
    "account.total": "Total: {amount}",
    "account.created": "Conta \"{name}\" criada.",

    "category.new": "Nova categoria",
    "category.list": "Categorias",
    "category.name": "Nome da categoria",
    "category.created": "Categoria \"{name}\" criada.",
  },
};

const LANGUAGE_STORAGE_KEY = "finance-manager.language";

// Language codes used by the browser APIs (Intl, <html lang>, Accept-Language).
const LOCALES = { en: "en-US", pt: "pt-BR" };

let currentLanguage = detectLanguage();

/** Saved choice first; otherwise the browser's language; otherwise English. */
function detectLanguage() {
  try {
    const saved = localStorage.getItem(LANGUAGE_STORAGE_KEY);
    if (saved in TRANSLATIONS) return saved;
  } catch {
    // localStorage can be blocked (private mode, strict settings): just use the default.
  }
  return navigator.language?.toLowerCase().startsWith("pt") ? "pt" : "en";
}

/** t("goal.until", { date: "31/12/2026" }) -> "até 31/12/2026" */
function t(key, params = {}) {
  const text = TRANSLATIONS[currentLanguage][key] ?? TRANSLATIONS.en[key] ?? key;
  return text.replace(/\{(\w+)\}/g, (match, name) => (name in params ? params[name] : match));
}

function currentLocale() {
  return LOCALES[currentLanguage];
}

function setLanguage(language) {
  if (!(language in TRANSLATIONS)) return;
  currentLanguage = language;
  try {
    localStorage.setItem(LANGUAGE_STORAGE_KEY, language);
  } catch {
    // Not saved, but the page still switches.
  }
  applyTranslations();
}

/** Fills every element marked with data-i18n* in the page. */
function applyTranslations() {
  document.documentElement.lang = currentLocale();
  document.title = t("app.title");
  document.querySelectorAll("[data-i18n]").forEach((element) => {
    element.textContent = t(element.dataset.i18n);
  });
  document.querySelectorAll("[data-i18n-placeholder]").forEach((element) => {
    element.placeholder = t(element.dataset.i18nPlaceholder);
  });
  document.querySelectorAll("[data-i18n-aria-label]").forEach((element) => {
    element.setAttribute("aria-label", t(element.dataset.i18nAriaLabel));
  });
}

// ---------- Formatting in the current language ----------

// The currency is always the Brazilian real; only the format changes:
// "R$ 1.234,56" in Portuguese, "R$1,234.56" in English.
function formatMoney(value) {
  return new Intl.NumberFormat(currentLocale(), { style: "currency", currency: "BRL" }).format(value);
}

// Dates from the API are "yyyy-MM-dd". Formatting in UTC keeps the same day in any time zone.
function formatDate(isoDate) {
  return new Intl.DateTimeFormat(currentLocale(), { timeZone: "UTC" }).format(new Date(isoDate));
}
