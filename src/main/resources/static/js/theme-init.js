(function () {
    'use strict';

    var storageKey = 'mediashelf.theme';
    var validPreferences = ['system', 'light', 'dark'];
    var preference = 'system';

    try {
        var stored = window.localStorage.getItem(storageKey);
        if (validPreferences.indexOf(stored) !== -1) {
            preference = stored;
        }
    } catch (error) {
        // A blocked storage API should never block first paint.
    }

    var systemDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    var resolved = preference === 'system' ? (systemDark ? 'dark' : 'light') : preference;
    document.documentElement.dataset.theme = resolved;
    document.documentElement.dataset.themePreference = preference;
    document.documentElement.style.colorScheme = resolved;
    document.documentElement.style.backgroundColor = resolved === 'dark' ? '#1a1410' : '#f8f6f1';

    var supportsCrossDocumentTransition = 'onpageswap' in window && window.CSS &&
        window.CSS.supports('view-transition-name: root');
    if (!supportsCrossDocumentTransition) {
        document.documentElement.classList.add('page-transition-fallback');
    }
}());
