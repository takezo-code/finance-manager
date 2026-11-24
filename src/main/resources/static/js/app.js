// RELATIVE path (no leading "/"): works on localhost:8080
// and also behind a reverse proxy under /finance/ in the future.
const CATEGORIES_API = "api/categories";

const form = document.getElementById("category-form");
const list = document.getElementById("category-list");
const typeFilter = document.getElementById("type-filter");
const message = document.getElementById("message");

function showMessage(text, isError = false) {
  message.textContent = text;
  message.classList.toggle("error", isError);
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

function categoryItem(category) {
  const li = document.createElement("li");

  const name = document.createElement("span");
  name.textContent = category.name; // textContent prevents HTML injection (XSS)

  const actions = document.createElement("span");
  const tag = document.createElement("span");
  tag.className = `tag ${category.type.toLowerCase()}`;
  tag.textContent = category.type === "INCOME" ? "Income" : "Expense";

  const deleteButton = document.createElement("button");
  deleteButton.className = "delete-button";
  deleteButton.textContent = "Delete";
  deleteButton.addEventListener("click", () => deleteCategory(category));

  actions.append(tag, deleteButton);
  li.append(name, actions);
  return li;
}

async function loadCategories() {
  const params = new URLSearchParams({ size: "100", sort: "name,asc" });
  if (typeFilter.value) params.set("type", typeFilter.value);

  const response = await fetch(`${CATEGORIES_API}?${params}`);
  if (!response.ok) {
    showMessage(await readError(response), true);
    return;
  }

  const page = await response.json(); // { content: [...], page: {...} }
  list.replaceChildren(...page.content.map(categoryItem));
}

async function deleteCategory(category) {
  if (!confirm(`Delete category "${category.name}"?`)) return;

  const response = await fetch(`${CATEGORIES_API}/${category.id}`, { method: "DELETE" });
  if (!response.ok) {
    showMessage(await readError(response), true);
    return;
  }
  showMessage(`Category "${category.name}" deleted.`);
  loadCategories();
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(form));

  const response = await fetch(CATEGORIES_API, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });

  if (!response.ok) {
    showMessage(await readError(response), true);
    return;
  }

  const created = await response.json();
  showMessage(`Category "${created.name}" created.`);
  form.reset();
  loadCategories();
});

typeFilter.addEventListener("change", loadCategories);

loadCategories();
