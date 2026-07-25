// ---------------------------------------------------------------------------
// Ledger - Expense Tracker front-end
// Talks to the Spring Boot API at /api/*. Served by Spring Boot itself in
// production (same origin), so no base URL is needed there. When opened
// directly from disk or a dev static server, API_BASE can be overridden.
// ---------------------------------------------------------------------------

const API_BASE = window.API_BASE || '/api';
const PAGE_SIZE = 8;

const state = {
  categories: [],
  page: 0,
  totalPages: 1,
  editingId: null,
};

// ---------- DOM refs ----------
const els = {
  form: document.getElementById('expenseForm'),
  expenseId: document.getElementById('expenseId'),
  amount: document.getElementById('amount'),
  description: document.getElementById('description'),
  date: document.getElementById('date'),
  categorySelect: document.getElementById('categorySelect'),
  submitBtn: document.getElementById('submitBtn'),
  cancelEditBtn: document.getElementById('cancelEditBtn'),
  formError: document.getElementById('formError'),

  newCategoryName: document.getElementById('newCategoryName'),
  newCategoryColor: document.getElementById('newCategoryColor'),
  addCategoryBtn: document.getElementById('addCategoryBtn'),
  categoryList: document.getElementById('categoryList'),

  filterCategory: document.getElementById('filterCategory'),
  filterStart: document.getElementById('filterStart'),
  filterEnd: document.getElementById('filterEnd'),
  clearFiltersBtn: document.getElementById('clearFiltersBtn'),

  expenseRows: document.getElementById('expenseRows'),
  emptyState: document.getElementById('emptyState'),
  prevPageBtn: document.getElementById('prevPageBtn'),
  nextPageBtn: document.getElementById('nextPageBtn'),
  pageIndicator: document.getElementById('pageIndicator'),

  periodTotal: document.getElementById('periodTotal'),
};

let categoryChart, monthChart;

// ---------- Helpers ----------
function money(n) {
  return '$' + Number(n).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function todayISO() {
  return new Date().toISOString().slice(0, 10);
}

async function api(path, options = {}) {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (!res.ok) {
    let message = `Request failed (${res.status})`;
    try {
      const body = await res.json();
      message = body.message || message;
    } catch (_) { /* ignore parse errors */ }
    throw new Error(message);
  }
  if (res.status === 204) return null;
  return res.json();
}

// ---------- Categories ----------
async function loadCategories() {
  state.categories = await api('/categories');
  renderCategorySelects();
  renderCategoryList();
}

function renderCategorySelects() {
  const options = state.categories
    .map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`)
    .join('');
  els.categorySelect.innerHTML = options || '<option value="">Add a category first</option>';
  els.filterCategory.innerHTML =
    '<option value="">All categories</option>' + options;
}

function renderCategoryList() {
  els.categoryList.innerHTML = state.categories.map(c => `
    <li>
      <span class="category-swatch" style="background:${c.colorHex || '#999'}"></span>
      <span class="cat-name">${escapeHtml(c.name)}</span>
      <button type="button" data-delete-category="${c.id}" title="Delete category">&times;</button>
    </li>
  `).join('');
}

els.addCategoryBtn.addEventListener('click', async () => {
  const name = els.newCategoryName.value.trim();
  if (!name) return;
  try {
    await api('/categories', {
      method: 'POST',
      body: JSON.stringify({ name, colorHex: els.newCategoryColor.value }),
    });
    els.newCategoryName.value = '';
    await loadCategories();
  } catch (err) {
    alert(err.message);
  }
});

els.categoryList.addEventListener('click', async (e) => {
  const id = e.target.getAttribute('data-delete-category');
  if (!id) return;
  if (!confirm('Delete this category? Expenses in it will be affected.')) return;
  try {
    await api(`/categories/${id}`, { method: 'DELETE' });
    await loadCategories();
    await loadExpenses();
  } catch (err) {
    alert(err.message);
  }
});

// ---------- Expenses ----------
async function loadExpenses() {
  const params = new URLSearchParams({ page: state.page, size: PAGE_SIZE });
  if (els.filterCategory.value) params.set('categoryId', els.filterCategory.value);
  if (els.filterStart.value) params.set('startDate', els.filterStart.value);
  if (els.filterEnd.value) params.set('endDate', els.filterEnd.value);

  const result = await api(`/expenses?${params.toString()}`);
  state.totalPages = result.totalPages || 1;
  renderExpenseRows(result.content || []);
  updatePaginationUI();
}

function renderExpenseRows(rows) {
  els.emptyState.hidden = rows.length > 0;
  els.expenseRows.innerHTML = rows.map(r => `
    <tr>
      <td>${r.date}</td>
      <td>${escapeHtml(r.description || '—')}</td>
      <td>
        <span class="cat-pill">
          <span class="dot" style="background:${r.categoryColorHex || '#999'}"></span>
          ${escapeHtml(r.categoryName || 'Uncategorized')}
        </span>
      </td>
      <td class="amount-cell">${money(r.amount)}</td>
      <td>
        <div class="row-actions">
          <button type="button" data-edit="${r.id}">Edit</button>
          <button type="button" class="delete" data-delete="${r.id}">Delete</button>
        </div>
      </td>
    </tr>
  `).join('');
}

function updatePaginationUI() {
  els.pageIndicator.textContent = `Page ${state.page + 1} of ${Math.max(state.totalPages, 1)}`;
  els.prevPageBtn.disabled = state.page <= 0;
  els.nextPageBtn.disabled = state.page >= state.totalPages - 1;
}

els.expenseRows.addEventListener('click', async (e) => {
  const editId = e.target.getAttribute('data-edit');
  const deleteId = e.target.getAttribute('data-delete');

  if (editId) {
    const expense = await api(`/expenses/${editId}`);
    fillFormForEdit(expense);
  }

  if (deleteId) {
    if (!confirm('Delete this entry?')) return;
    try {
      await api(`/expenses/${deleteId}`, { method: 'DELETE' });
      await refreshAll();
    } catch (err) {
      alert(err.message);
    }
  }
});

function fillFormForEdit(expense) {
  state.editingId = expense.id;
  els.expenseId.value = expense.id;
  els.amount.value = expense.amount;
  els.description.value = expense.description || '';
  els.date.value = expense.date;
  els.categorySelect.value = expense.categoryId;
  els.submitBtn.textContent = 'Save changes';
  els.cancelEditBtn.hidden = false;
  els.amount.focus();
}

function resetForm() {
  state.editingId = null;
  els.form.reset();
  els.expenseId.value = '';
  els.date.value = todayISO();
  els.submitBtn.textContent = 'Add entry';
  els.cancelEditBtn.hidden = true;
  els.formError.hidden = true;
}

els.cancelEditBtn.addEventListener('click', resetForm);

els.form.addEventListener('submit', async (e) => {
  e.preventDefault();
  els.formError.hidden = true;

  const payload = {
    amount: parseFloat(els.amount.value),
    description: els.description.value.trim(),
    date: els.date.value,
    categoryId: Number(els.categorySelect.value),
  };

  if (!payload.categoryId) {
    showFormError('Add a category before creating an entry.');
    return;
  }

  try {
    if (state.editingId) {
      await api(`/expenses/${state.editingId}`, { method: 'PUT', body: JSON.stringify(payload) });
    } else {
      await api('/expenses', { method: 'POST', body: JSON.stringify(payload) });
    }
    resetForm();
    await refreshAll();
  } catch (err) {
    showFormError(err.message);
  }
});

function showFormError(message) {
  els.formError.textContent = message;
  els.formError.hidden = false;
}

// ---------- Filters & pagination ----------
[els.filterCategory, els.filterStart, els.filterEnd].forEach(el => {
  el.addEventListener('change', () => { state.page = 0; loadExpenses(); });
});
els.clearFiltersBtn.addEventListener('click', () => {
  els.filterCategory.value = '';
  els.filterStart.value = '';
  els.filterEnd.value = '';
  state.page = 0;
  loadExpenses();
});
els.prevPageBtn.addEventListener('click', () => {
  if (state.page > 0) { state.page -= 1; loadExpenses(); }
});
els.nextPageBtn.addEventListener('click', () => {
  if (state.page < state.totalPages - 1) { state.page += 1; loadExpenses(); }
});

// ---------- Summary / charts ----------
async function loadSummary() {
  const now = new Date();
  const startOfMonth = new Date(now.getFullYear(), now.getMonth(), 1).toISOString().slice(0, 10);
  const endOfMonth = new Date(now.getFullYear(), now.getMonth() + 1, 0).toISOString().slice(0, 10);

  const summary = await api(`/expenses/summary?startDate=${startOfMonth}&endDate=${endOfMonth}`);
  els.periodTotal.textContent = money(summary.totalForPeriod || 0);
  renderCategoryChart(summary.byCategory || []);
  renderMonthChart(summary.byMonth || []);
}

function renderCategoryChart(data) {
  const ctx = document.getElementById('categoryChart');
  const cfg = {
    type: 'doughnut',
    data: {
      labels: data.map(d => d.categoryName),
      datasets: [{
        data: data.map(d => d.total),
        backgroundColor: data.map(d => d.colorHex || '#999'),
        borderWidth: 2,
        borderColor: '#fff',
      }],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { position: 'bottom', labels: { boxWidth: 10, font: { size: 11 } } } },
    },
  };
  if (categoryChart) { categoryChart.data = cfg.data; categoryChart.update(); }
  else { categoryChart = new Chart(ctx, cfg); }
}

function renderMonthChart(data) {
  const ctx = document.getElementById('monthChart');
  const cfg = {
    type: 'bar',
    data: {
      labels: data.map(d => d.month),
      datasets: [{
        data: data.map(d => d.total),
        backgroundColor: '#2F6F4E',
        borderRadius: 3,
      }],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        y: { grid: { color: '#EEEBE2' }, ticks: { callback: v => '$' + v } },
        x: { grid: { display: false }, ticks: { font: { size: 10 } } },
      },
    },
  };
  if (monthChart) { monthChart.data = cfg.data; monthChart.update(); }
  else { monthChart = new Chart(ctx, cfg); }
}

// ---------- Utilities ----------
function escapeHtml(str) {
  const div = document.createElement('div');
  div.textContent = str ?? '';
  return div.innerHTML;
}

async function refreshAll() {
  await Promise.all([loadExpenses(), loadSummary()]);
}

// ---------- Init ----------
(async function init() {
  els.date.value = todayISO();
  try {
    await loadCategories();
    await refreshAll();
  } catch (err) {
    console.error(err);
    els.emptyState.hidden = false;
    els.emptyState.textContent = 'Could not reach the API. Is the backend running?';
  }
})();
