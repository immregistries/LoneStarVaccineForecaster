'use strict';

const report = JSON.parse(document.getElementById('data').textContent);
const all = report.cases;
// Finds a page element by its identifier.
const element = id => document.getElementById(id);
// Encodes untrusted text for HTML output.
const escapeHtml = value => String(value ?? '—').replace(/[&<>"']/g, character => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
}[character]));
// Performs the count operation.
const count = value => value.toLocaleString();
const pageSize = 40;
const labels = { PASS: 'Passed', FAIL: 'Mismatch', ERROR: 'Error' };
let page = 0;
let filtered = all;
const totals = {
    PASS: all.filter(item => item.status === 'PASS').length,
    FAIL: all.filter(item => item.status === 'FAIL').length,
    ERROR: all.filter(item => item.status === 'ERROR').length
};
// Performs the failures operation.
const failures = all.filter(item => item.required && item.status !== 'PASS');
// Performs the required count operation.
const requiredCount = all.filter(item => item.required).length;
// Performs the schedules operation.
const schedules = [...new Set(all.map(item => item.schedule).filter(Boolean))];
// Performs the percent operation.
const percent = (value, total) => total ? `${(value / total * 100).toFixed(1)}%` : '—';

element('metadata').textContent = [
    `Started ${new Date(report.startedAt).toLocaleString()}`,
    `Finished ${new Date(report.finishedAt).toLocaleString()}`,
    `Schedule ${schedules.join(', ') || 'unavailable'}`,
    report.strict ? 'Strict full suite' : 'Regression baseline and local cases required'
].join(' · ');
element('agreement-value').textContent = percent(totals.PASS, all.length);
element('agreement-caption').textContent = `${count(totals.PASS)} of ${count(all.length)} cases passed`;
element('gate').textContent = all.length === 0 ? 'No cases executed'
    : failures.length ? 'Required checks failed' : 'Required checks passed';
element('gate').className = failures.length || !all.length ? 'FAIL' : 'PASS';
element('gate-description').textContent = `${count(requiredCount)} required cases · ${count(failures.length)} required failures`;

// Performs the segments operation.
function segments(passed, mismatched, errors) {
    const total = passed + mismatched + errors;
    return [['pass', passed], ['fail', mismatched], ['error', errors]].map(([type, value]) =>
        `<span class="segment-${type}" style="width:${total ? value / total * 100 : 0}%"></span>`).join('');
}
element('distribution').innerHTML = segments(totals.PASS, totals.FAIL, totals.ERROR);
element('distribution').setAttribute('aria-label', `${totals.PASS} passed, ${totals.FAIL} mismatched, ${totals.ERROR} errors`);
const metrics = [
    ['Executed', all.length, ''], ['Passed', totals.PASS, 'PASS'],
    ['Mismatched', totals.FAIL, 'FAIL'], ['Errors', totals.ERROR, 'ERROR'],
    ['Required failures', failures.length, 'regression']
];
element('cards').innerHTML = metrics.map(([name, value, result]) => `
    <button class="metric" data-result="${result}" title="Show ${name.toLowerCase()} cases">
        <span>${name}</span><strong>${count(value)}</strong>
    </button>`).join('');

// Performs the options operation.
function options(id, values) {
    for (const value of [...new Set(values)].sort()) {
        const option = document.createElement('option');
        option.value = value;
        option.textContent = value;
        element(id).append(option);
    }
}
options('group', all.map(item => item.input.groupName || ''));
// Performs the plans operation.
const plans = new Map(all.map(item => [item.input.testPlanId, item.input.testPlanName]));
for (const [id, name] of plans) {
    const option = document.createElement('option');
    option.value = id;
    option.textContent = name ? `${name} (${id})` : id;
    element('plan').append(option);
}
// Performs the groups operation.
const groups = [...new Set(all.map(item => item.input.groupName || ''))].sort();
element('groups').innerHTML = groups.map(group => {
    // Performs the rows operation.
    const rows = all.filter(item => (item.input.groupName || '') === group);
    // Performs the passed operation.
    const passed = rows.filter(item => item.status === 'PASS').length;
    // Performs the mismatched operation.
    const mismatched = rows.filter(item => item.status === 'FAIL').length;
    // Performs the errors operation.
    const errors = rows.filter(item => item.status === 'ERROR').length;
    // Performs the required failures operation.
    const requiredFailures = rows.filter(item => item.required && item.status !== 'PASS').length;
    return `<tr>
        <td><button data-group="${escapeHtml(group)}">${escapeHtml(group || '(ungrouped)')}</button></td>
        <td class="numeric">${count(rows.length)}</td>
        <td class="agreement-cell"><strong>${percent(passed, rows.length)}</strong>
            <div class="group-bar" aria-hidden="true">${segments(passed, mismatched, errors)}</div></td>
        <td class="numeric PASS">${count(passed)}</td>
        <td class="numeric FAIL">${count(mismatched)}</td>
        <td class="numeric ERROR">${count(errors)}</td>
        <td class="numeric ${requiredFailures ? 'FAIL' : 'muted'}">${count(requiredFailures)}</td>
    </tr>`;
}).join('');
element('groups').addEventListener('click', event => {
    if (event.target.matches('button')) {
        element('group').value = event.target.dataset.group;
        apply();
        element('case-results').scrollIntoView({ block: 'start' });
        element('search').focus({ preventScroll: true });
    }
});

// Performs the table operation.
function table(rows, fields) {
    if (!rows?.length) return '<p class="empty">None recorded</p>';
    return `<div class="table-panel scroll"><table><thead><tr>
        ${fields.map(([key, label]) => `<th>${escapeHtml(label)}</th>`).join('')}
        </tr></thead><tbody>${rows.map(row => `<tr>
            ${fields.map(([key]) => `<td>${escapeHtml(row[key])}</td>`).join('')}
        </tr>`).join('')}</tbody></table></div>`;
}

// Performs the detail operation.
function detail(item) {
    const input = item.input;
    const source = input.source;
    const sourceDetails = source
        ? `<p class="case-provenance">${escapeHtml(source.publisher)} v${escapeHtml(source.version)} · ${escapeHtml(source.sheet)} · Row ${escapeHtml(source.row)} · ${escapeHtml(source.url)}</p>`
        : '';
    const observations = input.observations?.length
        ? `<div class="detail-section"><h3>Patient observations</h3>${table(input.observations,
            [['code', 'Code'], ['text', 'Observation'], ['date', 'Date']])}</div>`
        : '';
    let verdict = '<div class="comparison-alert PASS">All supplied forecast assertions matched.</div>';
    if (item.error) {
        verdict = `<div class="comparison-alert ERROR"><strong>Execution error</strong><pre>${escapeHtml(item.error)}</pre></div>`;
    } else if (item.differences.length) {
        verdict = `<div class="comparison-alert FAIL"><strong>Forecast differences</strong>
            <ul>${item.differences.map(difference => `<li>${escapeHtml(difference)}</li>`).join('')}</ul></div>`;
    }
    return `
        <dl class="case-meta">
            <div><dt>Birth date</dt><dd>${escapeHtml(input.birthDate)}</dd></div>
            <div><dt>Sex</dt><dd>${escapeHtml(input.patientSex)}</dd></div>
            <div><dt>Assessment date</dt><dd>${escapeHtml(input.evalDate)}</dd></div>
            <div><dt>Execution time</dt><dd>${item.durationMs} ms</dd></div>
        </dl>
        <p class="case-provenance">Plan ${escapeHtml(input.testPlanName)} · ${escapeHtml(input.testPlanId)} · Schedule ${escapeHtml(item.schedule)}</p>
        ${sourceDetails}
        ${verdict}
        ${observations}
        <div class="detail-section"><h3>Vaccination history</h3>
            ${table(input.vaccinations, [['date', 'Date'], ['cvx', 'CVX'], ['mvx', 'Manufacturer'], ['doseCondition', 'Condition']])}</div>
        <div class="columns">
            <div class="detail-section"><h3>Expected forecasts</h3>
                ${table(input.expectedForecasts, [['vaccineCvx', 'CVX'], ['forecastName', 'Group'], ['serieStatus', 'Status'], ['earliestDate', 'Earliest'], ['recommendedDate', 'Recommended'], ['pastDueDate', 'Past due'], ['doseNumber', 'Dose']])}</div>
            <div class="detail-section"><h3>Actual forecasts</h3>
                ${table(item.forecasts, [['name', 'Group'], ['status', 'Status'], ['earliest', 'Earliest'], ['recommended', 'Recommended'], ['pastDue', 'Past due'], ['dose', 'Dose']])}</div>
        </div>
        <div class="detail-section"><h3>Engine dose evaluations</h3>
            ${table(item.evaluations, [['date', 'Date'], ['cvx', 'CVX'], ['forecast', 'Forecast'], ['status', 'Status'], ['reason', 'Reason']])}</div>`;
}

// Performs the render operation.
function render() {
    const pages = Math.max(1, Math.ceil(filtered.length / pageSize));
    page = Math.min(page, pages - 1);
    element('count').textContent = `${count(filtered.length)} of ${count(all.length)} cases`;
    element('cases').innerHTML = filtered.length ? filtered.slice(page * pageSize, (page + 1) * pageSize).map((item, index) => `
        <details class="case-card" data-index="${page * pageSize + index}">
            <summary>
                <span class="status-pill ${item.status}">${labels[item.status]}</span>
                <span class="case-group">${escapeHtml(item.input.groupName)}</span>
                <span class="case-title"><code>${escapeHtml(item.input.uid)}</code>${escapeHtml(item.input.title)}</span>
                <span class="case-requirement">${item.required ? 'Required' : ''}</span>
            </summary>
            <div class="detail"></div>
        </details>`).join('') : '<p class="empty-results">No cases match these filters.</p>';
    element('page').textContent = `Page ${count(page + 1)} of ${count(pages)}`;
    element('previous').disabled = page === 0;
    element('next').disabled = page + 1 >= pages;
}
element('cases').addEventListener('toggle', event => {
    const node = event.target;
    if (node.open && node.matches('details') && !node.dataset.loaded) {
        node.querySelector('.detail').innerHTML = detail(filtered[Number(node.dataset.index)]);
        node.dataset.loaded = 'true';
    }
}, true);
// Performs the search text operation.
const searchText = new Map(all.map(item => [item, JSON.stringify(item).toLowerCase()]));
// Performs the apply operation.
function apply() {
    const query = element('search').value.trim().toLowerCase();
    filtered = all.filter(item => (!query || searchText.get(item).includes(query))
        && (!element('status').value || item.status === element('status').value)
        && (!element('group').value || item.input.groupName === element('group').value)
        && (!element('plan').value || item.input.testPlanId === element('plan').value)
        && (!element('required').value || (item.required
            && (element('required').value !== 'regression' || item.status !== 'PASS'))));
    page = 0;
    render();
}
// Performs the reset filters operation.
function resetFilters() {
    for (const id of ['search', 'status', 'group', 'plan', 'required']) element(id).value = '';
}
for (const id of ['search', 'status', 'group', 'plan', 'required']) {
    element(id).addEventListener(id === 'search' ? 'input' : 'change', apply);
}
element('cards').addEventListener('click', event => {
    const button = event.target.closest('button[data-result]');
    if (!button) return;
    resetFilters();
    if (button.dataset.result === 'regression') element('required').value = 'regression';
    else element('status').value = button.dataset.result;
    apply();
    element('case-results').scrollIntoView({ block: 'start' });
});
element('previous').onclick = () => { page--; render(); };
element('next').onclick = () => { page++; render(); };
element('reset').onclick = () => { resetFilters(); apply(); };
element('download').onclick = () => {
    const url = URL.createObjectURL(new Blob([JSON.stringify({ ...report, cases: filtered }, null, 2)], { type: 'application/json' }));
    const link = document.createElement('a');
    link.href = url;
    link.download = 'fits-results.json';
    link.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
};
render();
