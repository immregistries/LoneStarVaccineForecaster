(function () {
    'use strict';
    if (window.lonestarTheme) return;

    const storageKey = 'lonestar-theme';
    const preference = window.matchMedia('(prefers-color-scheme: dark)');
    let saved = null;
    try {
        saved = localStorage.getItem(storageKey);
    } catch {
        // Theme selection also works when browser storage is unavailable.
    }
    // Performs the valid operation.
    function valid(value) {
        return value === 'dark' || value === 'light';
    }
    // Performs the update operation.
    function update(theme) {
        document.documentElement.dataset.theme = theme;
        for (const button of document.querySelectorAll('[data-theme-toggle]')) {
            const dark = theme === 'dark';
            button.textContent = dark ? 'Light mode' : 'Dark mode';
            button.setAttribute('aria-pressed', String(dark));
            button.setAttribute('aria-label', dark ? 'Switch to light mode' : 'Switch to dark mode');
        }
    }
    update(valid(saved) ? saved : preference.matches ? 'dark' : 'light');
    window.lonestarTheme = { update };

    // Performs the initialize operation.
    function initialize() {
        let button = document.querySelector('[data-theme-toggle]');
        if (!button) {
            button = document.createElement('button');
            button.type = 'button';
            button.className = 'theme-toggle';
            button.setAttribute('data-theme-toggle', '');
            document.body.append(button);
        }
        button.addEventListener('click', () => {
            saved = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
            update(saved);
            try {
                localStorage.setItem(storageKey, saved);
            } catch {
                // Keep the selected theme for this page when storage is unavailable.
            }
        });
        update(document.documentElement.dataset.theme);
    }
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initialize, { once: true });
    } else {
        initialize();
    }
    preference.addEventListener('change', () => {
        if (!valid(saved)) update(preference.matches ? 'dark' : 'light');
    });
    window.addEventListener('storage', event => {
        if (event.key === storageKey || event.key === null) {
            saved = event.newValue;
            update(valid(saved) ? saved : preference.matches ? 'dark' : 'light');
        }
    });
})();
