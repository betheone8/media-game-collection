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
}());
