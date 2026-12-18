'use strict';

// Finds a page element by its identifier.
const element = id => document.getElementById(id);
// Encodes untrusted text for HTML output.
const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, character => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
}[character]));
const pageSize = 40;
const selected = new Set();
let cases = [];
let matching = [];
let page = 0;
let running = false;
let loaded = false;
let timer = null;
let starting = false;
let runToken = null;

// Performs the show error operation.
function showError(message) {
    element('error').textContent = message || '';
    element('error').hidden = !message;
}

// Performs the api operation.
async function api(path, options) {
    const response = await fetch('fits-tests/' + path, { cache: 'no-store', ...options });
    const text = await response.text();
    let value;
    try {
        value = JSON.parse(text);
    } catch {
        throw new Error(`Test runner returned HTTP ${response.status}. Check that the updated application is deployed.`);
    }
    if (!response.ok) {
        throw new Error(value.error || `HTTP ${response.status}`);
    }
    return value;
}

// Performs the update buttons operation.
function updateButtons() {
    const busy = running || starting || !loaded;
    element('run-matching').disabled = busy || !matching.length;
    element('run-selected').disabled = busy || !selected.size;
    element('run-matching').textContent = `Run matching cases (${matching.length})`;
    element('run-selected').textContent = `Run selected cases (${selected.size})`;
}

// Performs the page cases operation.
function pageCases() {
    return matching.slice(page * pageSize, (page + 1) * pageSize);
}

// Performs the render operation.
function render() {
    const pages = Math.max(1, Math.ceil(matching.length / pageSize));
    page = Math.min(page, pages - 1);
    element('case-count').textContent = `${matching.length} of ${cases.length} cases · ${selected.size} selected`;
    element('catalogue-total').textContent = cases.length.toLocaleString();
    element('catalogue-matching').textContent = matching.length.toLocaleString();
    element('catalogue-selected').textContent = selected.size.toLocaleString();
    element('cases').innerHTML = pageCases().map((item, index) => `
        <tr>
            <td><input type="checkbox" data-index="${page * pageSize + index}"
                aria-label="Select ${escapeHtml(item.group)} ${escapeHtml(item.uid)}"
                ${selected.has(item.id) ? 'checked' : ''}></td>
            <td>${escapeHtml(item.group)}</td>
            <td><strong>${escapeHtml(item.uid)}</strong><br>${escapeHtml(item.title)}</td>
            <td>${escapeHtml(item.planName)}<br><small>${escapeHtml(item.plan)}</small></td>
            <td>${item.required ? 'Yes' : 'Exploratory'}</td>
        </tr>`).join('');
    element('page').textContent = `Page ${page + 1} of ${pages}`;
    element('previous').disabled = page === 0;
    element('next').disabled = page + 1 >= pages;
    // Performs the checked operation.
    const checked = pageCases().filter(item => selected.has(item.id)).length;
    element('select-page').checked = pageCases().length > 0 && checked === pageCases().length;
    element('select-page').indeterminate = checked > 0 && checked < pageCases().length;
    updateButtons();
}

// Performs the filter operation.
function filter() {
    const query = element('search').value.trim().toLowerCase();
    matching = cases.filter(item => {
        const text = `${item.uid} ${item.title} ${item.group} ${item.planName} ${item.plan}`.toLowerCase();
        return (!query || text.includes(query))
            && (!element('group').value || item.group === element('group').value)
            && (!element('plan').value || item.plan === element('plan').value)
            && (!element('required').checked || item.required);
    });
    page = 0;
    render();
}

// Performs the show status operation.
function showStatus(state) {
    if (state.runToken) runToken = state.runToken;
    element('development-home').hidden = !state.development;
    element('xml-workbench').hidden = !state.development;
    if (state.development) {
        document.querySelector('.page-heading p').textContent =
            'Each new run uses the saved, generated schedule from disk. Save & regenerate in the XML workbench before running.';
    }
    running = state.status === 'RUNNING';
    element('catalogue-completed').textContent = Number(state.completed || 0).toLocaleString();
    element('progress').hidden = !running;
    element('progress').max = state.total || 1;
    element('progress').value = state.completed || 0;
    element('report-links').hidden = state.status !== 'COMPLETE';
    const time = state.startedAt ? ` · Started ${new Date(state.startedAt).toLocaleString()}` : '';
    if (running) {
        element('run-status').textContent = `Running ${state.completed} of ${state.total} cases${time}`;
    } else if (state.status === 'COMPLETE') {
        const verdict = state.requiredFailures ? 'Required checks failed' : 'Required checks passed';
        element('run-status').textContent = `Completed ${state.completed} cases · ${verdict}${time}`;
    } else if (state.status === 'ERROR') {
        element('run-status').textContent = 'The test run could not complete.';
        showError(state.error);
    } else {
        element('run-status').textContent = 'Ready to run test cases.';
    }
    const metrics = [
        ['passed', 'Passed'], ['mismatched', 'Mismatched'],
        ['errors', 'Errors'], ['requiredFailures', 'Required failures']
    ];
    element('counts').innerHTML = state.total ? metrics.map(([key, label]) =>
        `<span>${label} <strong>${Number(state[key] || 0)}</strong></span>`).join('') : '';
    element('last-case').textContent = state.lastCase || '';
    updateButtons();
}

// Performs the poll operation.
async function poll() {
    clearTimeout(timer);
    try {
        const state = await api('status');
        showError('');
        showStatus(state);
        if (running) {
            timer = setTimeout(poll, 1000);
        }
    } catch (failure) {
        showError(failure.message);
        timer = setTimeout(poll, 3000);
    }
}

// Performs the run operation.
async function run(items) {
    if (running || starting || !items.length) {
        return;
    }
    starting = true;
    updateButtons();
    showError('');
    clearTimeout(timer);
    try {
        const state = await api('run', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', 'X-LoneStar-Token': runToken },
            body: JSON.stringify({
                caseIds: items.map(item => item.id),
                strict: element('strict').checked
            })
        });
        showStatus(state);
        timer = setTimeout(poll, 500);
    } catch (failure) {
        await poll();
        showError(failure.message);
    } finally {
        starting = false;
        updateButtons();
    }
}

for (const id of ['group', 'plan', 'required']) {
    element(id).addEventListener('change', filter);
}
element('search').addEventListener('input', filter);
element('cases').addEventListener('change', event => {
    if (!event.target.matches('input[data-index]')) {
        return;
    }
    const item = matching[Number(event.target.dataset.index)];
    if (event.target.checked) {
        selected.add(item.id);
    } else {
        selected.delete(item.id);
    }
    render();
});
element('select-page').onchange = () => {
    for (const item of pageCases()) {
        if (element('select-page').checked) {
            selected.add(item.id);
        } else {
            selected.delete(item.id);
        }
    }
    render();
};
element('previous').onclick = () => { page--; render(); };
element('next').onclick = () => { page++; render(); };
element('clear').onclick = () => { selected.clear(); render(); };
element('reset').onclick = () => {
    element('search').value = '';
    element('group').value = '';
    element('plan').value = '';
    element('required').checked = false;
    filter();
};
element('run-matching').onclick = () => run([...matching]);
element('run-selected').onclick = () => run(cases.filter(item => selected.has(item.id)));
element('refresh').onclick = poll;

// Performs the initialize operation.
async function initialize() {
    try {
        cases = await api('cases');
        for (const group of [...new Set(cases.map(item => item.group))].sort()) {
            const option = document.createElement('option');
            option.value = group;
            option.textContent = group;
            element('group').append(option);
        }
        // Performs the plans operation.
        const plans = new Map(cases.map(item => [item.plan, item.planName]));
        for (const [id, name] of plans) {
            const option = document.createElement('option');
            option.value = id;
            option.textContent = `${name} (${id})`;
            element('plan').append(option);
        }
        loaded = true;
        filter();
        await poll();
    } catch (failure) {
        showError(failure.message);
        element('run-status').textContent = 'Unable to load test cases. Reload this page to retry.';
    }
}

initialize();
