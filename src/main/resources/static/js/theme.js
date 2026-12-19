(function () {
    const STORAGE_KEY = 'skybookTheme';
    const ATTR = 'data-theme';

    function getSavedTheme() {
        const v = localStorage.getItem(STORAGE_KEY);
        return v === 'dark' || v === 'light' ? v : null;
    }

    function getSystemTheme() {
        try {
            return window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
        } catch {
            return 'light';
        }
    }

    function setTheme(theme) {
        document.documentElement.setAttribute(ATTR, theme);
        localStorage.setItem(STORAGE_KEY, theme);
        updateToggleLabel(theme);
    }

    function toggleTheme() {
        const current = document.documentElement.getAttribute(ATTR) || 'light';
        setTheme(current === 'dark' ? 'light' : 'dark');
    }

    function updateToggleLabel(theme) {
        const btn = document.getElementById('themeToggle');
        if (!btn) return;
        btn.textContent = theme === 'dark' ? 'Светлая тема' : 'Тёмная тема';
        btn.setAttribute('aria-pressed', theme === 'dark' ? 'true' : 'false');
    }

    function ensureToggle() {
        if (document.getElementById('themeToggle')) return;

        const btn = document.createElement('button');
        btn.id = 'themeToggle';
        btn.type = 'button';
        btn.className = 'theme-toggle';
        btn.addEventListener('click', toggleTheme);

        document.body.appendChild(btn);
        updateToggleLabel(document.documentElement.getAttribute(ATTR) || 'light');
    }

    document.addEventListener('DOMContentLoaded', function () {
        const initial = getSavedTheme() || getSystemTheme();
        document.documentElement.setAttribute(ATTR, initial);
        ensureToggle();
        updateToggleLabel(initial);
    });
})();
