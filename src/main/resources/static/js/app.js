(function () {
    'use strict';

    var root = document.documentElement;
    var reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    var finePointer = window.matchMedia('(hover: hover) and (pointer: fine)');
    root.classList.add('has-js');

    function setupThemeControl() {
        var control = document.getElementById('theme-control');
        var icon = control && control.querySelector('[data-theme-icon]');
        var label = control && control.querySelector('[data-theme-label]');
        if (!control || !icon || !label) {
            return;
        }

        var storageKey = 'mediashelf.theme';
        var preferences = ['system', 'light', 'dark'];
        var systemDark = window.matchMedia('(prefers-color-scheme: dark)');
        var preference = root.dataset.themePreference;
        if (preferences.indexOf(preference) === -1) {
            preference = 'system';
        }

        function resolvedTheme(value) {
            return value === 'system' ? (systemDark.matches ? 'dark' : 'light') : value;
        }

        function controlCopy(value) {
            if (value === 'light') {
                return {icon: '☼', label: '日间档案室'};
            }
            if (value === 'dark') {
                return {icon: '☾', label: '夜间档案室'};
            }
            return {icon: '◐', label: '跟随系统'};
        }

        function updateControl() {
            var copy = controlCopy(preference);
            icon.textContent = copy.icon;
            label.textContent = copy.label;
            control.title = '主题：' + copy.label;
            control.setAttribute('aria-label', '主题：' + copy.label + '，点击切换');
        }

        function applyTheme(value) {
            var resolved = resolvedTheme(value);
            root.dataset.themePreference = value;
            root.dataset.theme = resolved;
            root.style.colorScheme = resolved;
            updateControl();
        }

        function storePreference(value) {
            try {
                window.localStorage.setItem(storageKey, value);
            } catch (error) {
                // Theme switching remains available when storage is blocked.
            }
        }

        function switchTheme(nextPreference) {
            preference = nextPreference;
            storePreference(preference);
            if (document.startViewTransition && !reducedMotion.matches) {
                var bounds = control.getBoundingClientRect();
                root.style.setProperty('--theme-origin-x', (bounds.left + bounds.width / 2) + 'px');
                root.style.setProperty('--theme-origin-y', (bounds.top + bounds.height / 2) + 'px');
                root.classList.add('theme-transitioning');
                var transition = document.startViewTransition(function () {
                    applyTheme(preference);
                });
                transition.finished.finally(function () {
                    root.classList.remove('theme-transitioning');
                });
                return;
            }
            applyTheme(preference);
        }

        control.addEventListener('click', function () {
            var currentIndex = preferences.indexOf(preference);
            switchTheme(preferences[(currentIndex + 1) % preferences.length]);
        });
        systemDark.addEventListener('change', function () {
            if (preference === 'system') {
                applyTheme(preference);
            }
        });
        applyTheme(preference);
        root.classList.add('theme-ready');
    }

    function setupNavigation() {
        var header = document.querySelector('.site-header');
        var toggle = document.querySelector('.nav-toggle');
        var nav = document.getElementById('site-nav');
        if (!header || !toggle || !nav) {
            return;
        }

        function closeNavigation() {
            header.classList.remove('is-menu-open');
            toggle.setAttribute('aria-expanded', 'false');
        }

        toggle.addEventListener('click', function () {
            var willOpen = !header.classList.contains('is-menu-open');
            header.classList.toggle('is-menu-open', willOpen);
            toggle.setAttribute('aria-expanded', String(willOpen));
        });
        nav.addEventListener('click', function (event) {
            if (event.target.closest('a')) {
                closeNavigation();
            }
        });
        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape' && header.classList.contains('is-menu-open')) {
                closeNavigation();
                toggle.focus();
            }
        });
        document.addEventListener('click', function (event) {
            if (header.classList.contains('is-menu-open') && !header.contains(event.target)) {
                closeNavigation();
            }
        });
        window.addEventListener('resize', function () {
            if (window.innerWidth > 720 && header.classList.contains('is-menu-open')) {
                closeNavigation();
            }
        }, {passive: true});
    }

    function setupCommandPalette() {
        var trigger = document.getElementById('open-command-palette');
        var dialog = document.getElementById('command-palette');
        var input = document.getElementById('command-search-input');
        var results = dialog && dialog.querySelector('.command-results');
        var commands = results && Array.prototype.slice.call(results.querySelectorAll('[data-command]'));
        var librarySearch = results && results.querySelector('[data-command-library-search]');
        var libraryQuery = librarySearch && librarySearch.querySelector('[data-command-query]');
        var librarySearchBase = librarySearch && librarySearch.getAttribute('href');
        var recent = results && results.querySelector('[data-command-recent]');
        var recentList = recent && recent.querySelector('[data-command-recent-list]');
        var empty = dialog && dialog.querySelector('[data-command-empty]');
        var count = document.getElementById('command-result-count');
        var close = dialog && dialog.querySelector('[data-command-close]');
        if (!trigger || !dialog || !input || !results || !commands || !commands.length ||
                !librarySearch || !libraryQuery || !librarySearchBase || !recent || !recentList ||
                !empty || !count || !close || typeof dialog.showModal !== 'function') {
            return;
        }

        var returnFocus = null;
        var recentStorageKey = 'mediashelf.recent-items';
        var shortcut = trigger.querySelector('[data-command-shortcut]');
        if (shortcut && /Mac|iPhone|iPad/.test(navigator.platform || '')) {
            shortcut.textContent = '⌘ K';
        }
        root.classList.add('command-ready');

        function normalize(value) {
            return String(value || '').toLocaleLowerCase('zh-CN').replace(/\s+/g, ' ').trim();
        }

        function fuzzyMatches(text, query) {
            var compactText = normalize(text).replace(/\s/g, '');
            var compactQuery = normalize(query).replace(/\s/g, '');
            if (!compactQuery || compactText.indexOf(compactQuery) !== -1) {
                return true;
            }
            var cursor = 0;
            for (var index = 0; index < compactQuery.length; index += 1) {
                cursor = compactText.indexOf(compactQuery.charAt(index), cursor);
                if (cursor === -1) {
                    return false;
                }
                cursor += 1;
            }
            return true;
        }

        function readRecentItems() {
            try {
                var parsed = JSON.parse(window.sessionStorage.getItem(recentStorageKey) || '[]');
                if (!Array.isArray(parsed)) {
                    return [];
                }
                return parsed.filter(function (item) {
                    return item && typeof item.path === 'string' && /^\/items\/\d+$/.test(item.path) &&
                            typeof item.label === 'string' && item.label.trim();
                });
            } catch (error) {
                return [];
            }
        }

        function currentItemPath() {
            var match = window.location.pathname.match(/^(\/items\/\d+)(?:;[^/]*)?$/);
            return match ? match[1] : null;
        }

        function recordCurrentItem() {
            var itemPath = currentItemPath();
            if (!document.body.classList.contains('page-detail') || !itemPath) {
                return;
            }
            var heading = document.querySelector('main h1');
            var label = heading && heading.textContent.trim();
            if (!label) {
                return;
            }
            var items = readRecentItems().filter(function (item) {
                return item.path !== itemPath;
            });
            items.unshift({path: itemPath, label: label.slice(0, 80)});
            try {
                window.sessionStorage.setItem(recentStorageKey, JSON.stringify(items.slice(0, 4)));
            } catch (error) {
                // Storage can be disabled without affecting navigation.
            }
        }

        function renderRecentItems() {
            while (recentList.firstChild) {
                recentList.removeChild(recentList.firstChild);
            }
            var itemPath = currentItemPath();
            var items = readRecentItems().filter(function (item) {
                return item.path !== itemPath;
            }).slice(0, 3);
            items.forEach(function (item) {
                var link = document.createElement('a');
                link.href = item.path;
                link.setAttribute('data-command-recent-item', '');

                var mark = document.createElement('span');
                mark.className = 'command-result-mark';
                mark.setAttribute('aria-hidden', 'true');
                mark.textContent = '↺';

                var copy = document.createElement('span');
                var title = document.createElement('strong');
                title.textContent = item.label;
                var description = document.createElement('small');
                description.textContent = '继续查看条目详情';
                copy.appendChild(title);
                copy.appendChild(description);

                var arrow = document.createElement('i');
                arrow.setAttribute('aria-hidden', 'true');
                arrow.textContent = '↗';
                link.appendChild(mark);
                link.appendChild(copy);
                link.appendChild(arrow);
                recentList.appendChild(link);
            });
            recent.hidden = items.length === 0;
        }

        function visibleCommands() {
            var selector = '[data-command], [data-command-library-search], [data-command-recent-item]';
            return Array.prototype.slice.call(results.querySelectorAll(selector)).filter(function (command) {
                return !command.hidden && !command.closest('[hidden]');
            });
        }

        function filterCommands() {
            var query = input.value;
            var trimmedQuery = query.trim();
            var staticCount = 0;
            results.hidden = false;
            commands.forEach(function (command) {
                var searchable = command.getAttribute('data-command-search') + ' ' + command.textContent;
                var visible = fuzzyMatches(searchable, query);
                command.hidden = !visible;
                if (visible) {
                    staticCount += 1;
                }
            });
            recent.hidden = Boolean(trimmedQuery) || recentList.children.length === 0;
            librarySearch.hidden = !trimmedQuery || staticCount > 0;
            if (!librarySearch.hidden) {
                libraryQuery.textContent = trimmedQuery;
                librarySearch.href = librarySearchBase + '?keyword=' + encodeURIComponent(trimmedQuery);
            }
            var visibleCount = visibleCommands().length;
            results.hidden = visibleCount === 0;
            empty.hidden = visibleCount !== 0;
            if (!librarySearch.hidden) {
                count.textContent = '可在收藏库中搜索';
            } else {
                count.textContent = trimmedQuery ? '找到 ' + visibleCount + ' 个入口' : visibleCount + ' 个可用入口';
            }
        }

        function openPalette() {
            if (dialog.open) {
                input.focus();
                return;
            }
            returnFocus = document.activeElement;
            var header = document.querySelector('.site-header');
            var navToggle = document.querySelector('.nav-toggle');
            if (header) {
                header.classList.remove('is-menu-open');
            }
            if (navToggle) {
                navToggle.setAttribute('aria-expanded', 'false');
            }
            input.value = '';
            renderRecentItems();
            filterCommands();
            dialog.showModal();
            trigger.setAttribute('aria-expanded', 'true');
            window.requestAnimationFrame(function () {
                input.focus();
            });
        }

        function closePalette() {
            if (dialog.open) {
                dialog.close();
            }
        }

        function focusRelative(command, direction) {
            var visible = visibleCommands();
            var current = visible.indexOf(command);
            if (!visible.length) {
                input.focus();
                return;
            }
            var next = (current + direction + visible.length) % visible.length;
            visible[next].focus();
        }

        trigger.addEventListener('click', openPalette);
        close.addEventListener('click', closePalette);
        input.addEventListener('input', filterCommands);
        input.addEventListener('keydown', function (event) {
            var visible = visibleCommands();
            if (event.key === 'ArrowDown' && visible.length) {
                event.preventDefault();
                visible[0].focus();
            } else if (event.key === 'ArrowUp' && visible.length) {
                event.preventDefault();
                visible[visible.length - 1].focus();
            } else if (event.key === 'Enter' && visible.length === 1) {
                event.preventDefault();
                visible[0].click();
            }
        });
        results.addEventListener('keydown', function (event) {
            var command = event.target.closest('[data-command], [data-command-library-search], [data-command-recent-item]');
            if (!command) {
                return;
            }
            if (event.key === 'ArrowDown') {
                event.preventDefault();
                focusRelative(command, 1);
            } else if (event.key === 'ArrowUp') {
                event.preventDefault();
                focusRelative(command, -1);
            } else if (event.key === 'Home') {
                event.preventDefault();
                visibleCommands()[0].focus();
            } else if (event.key === 'End') {
                event.preventDefault();
                var visible = visibleCommands();
                visible[visible.length - 1].focus();
            }
        });
        results.addEventListener('click', function (event) {
            if (event.target.closest('[data-command], [data-command-library-search], [data-command-recent-item]')) {
                closePalette();
            }
        });
        dialog.addEventListener('click', function (event) {
            if (event.target === dialog) {
                closePalette();
            }
        });
        dialog.addEventListener('close', function () {
            trigger.setAttribute('aria-expanded', 'false');
            if (returnFocus && returnFocus.isConnected) {
                returnFocus.focus();
            }
            returnFocus = null;
        });
        document.addEventListener('keydown', function (event) {
            if ((event.ctrlKey || event.metaKey) && !event.altKey && event.key.toLowerCase() === 'k') {
                event.preventDefault();
                openPalette();
            }
        });
        recordCurrentItem();
        renderRecentItems();
    }

    function setupScrollState() {
        var header = document.querySelector('.site-header');
        var progress = document.querySelector('.scroll-progress');
        var ticking = false;

        function update() {
            var top = window.scrollY || document.documentElement.scrollTop;
            var scrollable = Math.max(1, document.documentElement.scrollHeight - window.innerHeight);
            if (header) {
                header.classList.toggle('is-scrolled', top > 18);
            }
            if (progress) {
                progress.style.transform = 'scaleX(' + Math.min(1, top / scrollable) + ')';
            }
            ticking = false;
        }

        function requestUpdate() {
            if (!ticking) {
                window.requestAnimationFrame(update);
                ticking = true;
            }
        }

        window.addEventListener('scroll', requestUpdate, {passive: true});
        window.addEventListener('resize', requestUpdate, {passive: true});
        update();
    }

    function setupCoverFallbacks() {
        var images = Array.prototype.slice.call(document.querySelectorAll('[data-cover-image]'));
        images.forEach(function (image) {
            var container = image.closest('[data-cover]');
            var fallback = container && container.querySelector('[data-cover-fallback]');
            if (!container || !fallback) {
                return;
            }

            function showFallback() {
                if (container.classList.contains('has-cover-error')) {
                    return;
                }
                container.classList.add('has-cover-error');
                image.hidden = true;
                fallback.hidden = false;
            }

            image.addEventListener('error', showFallback, {once: true});
            if (image.complete && image.naturalWidth === 0) {
                showFallback();
            }
        });
    }

    function setupFormGuidance() {
        var form = document.querySelector('.item-form');
        var steps = form && Array.prototype.slice.call(document.querySelectorAll('.form-steps > li'));
        if (!form || !steps || steps.length < 3) {
            return;
        }

        var requiredFields = ['title', 'mediaType', 'collectionStatus'].map(function (id) {
            return document.getElementById(id);
        }).filter(Boolean);
        Array.prototype.slice.call(form.querySelectorAll('.is-invalid')).forEach(function (field) {
            field.setAttribute('aria-invalid', 'true');
        });

        function setCurrentStep(index) {
            steps.forEach(function (step, stepIndex) {
                var current = stepIndex === index;
                step.classList.toggle('is-current', current);
                if (current) {
                    step.setAttribute('aria-current', 'step');
                } else {
                    step.removeAttribute('aria-current');
                }
            });
        }

        function updateRequiredState() {
            var complete = requiredFields.length === 3 && requiredFields.every(function (field) {
                return field.value.trim() !== '';
            });
            steps[0].classList.toggle('is-complete', complete);
        }

        requiredFields.forEach(function (field) {
            field.addEventListener('input', updateRequiredState);
            field.addEventListener('change', updateRequiredState);
        });
        form.addEventListener('focusin', function (event) {
            if (event.target.closest('.form-actions')) {
                setCurrentStep(2);
                return;
            }
            var section = event.target.closest('.form-section');
            if (section) {
                setCurrentStep(section.getAttribute('aria-labelledby') === 'basic-info-title' ? 0 : 1);
            }
        });
        form.addEventListener('submit', function () {
            setCurrentStep(2);
        });
        updateRequiredState();
    }

    function setupRevealMotion() {
        var groups = [
            '.hero-copy', '.hero-shelf', '.hero-archive', '.page-heading', '.breadcrumb',
            '.stat-card', '.dashboard-panel', '.feature-card', '.filter-bar',
            '.view-toolbar', '.item-card', '.detail-cover', '.detail-content > *',
            '.form-section', '.help-start', '.help-section', '.metadata-card',
            '.metadata-source-card', '.tag-row', '.error-card', '.exhibition-room',
            '.exhibition-media-bars article', '.exhibition-artwork', '.chronicle-year-card',
            '.chronicle-type-orbit article', '.chronicle-moment', '.compare-profile',
            '.compare-ledger-row', '.compare-tag-wing', '.compare-tag-core', '.compare-lab-grid > article',
            '.journey-hero-copy', '.journey-radar', '.journey-console', '.journey-section-heading',
            '.journey-empty', '.journey-quiet', '.journey-stats article', '.journey-focus-card',
            '.journey-card', '.journey-arrival-list li', '.journey-afterword'
        ];
        var targets = Array.prototype.slice.call(document.querySelectorAll(groups.join(',')));
        if (!targets.length) {
            return;
        }

        targets.forEach(function (element, index) {
            element.setAttribute('data-reveal', '');
            element.style.setProperty('--reveal-order', String(index % 8));
        });

        if (reducedMotion.matches || !('IntersectionObserver' in window)) {
            targets.forEach(function (element) {
                element.classList.add('is-visible');
            });
            return;
        }

        root.classList.add('motion-ready');
        var observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.classList.add('is-visible');
                    observer.unobserve(entry.target);
                }
            });
        }, {rootMargin: '0px 0px -7% 0px', threshold: 0.08});
        targets.forEach(function (element) {
            observer.observe(element);
        });
    }

    function setupCounters() {
        var counters = Array.prototype.slice.call(document.querySelectorAll('.stat-value'));
        if (!counters.length || reducedMotion.matches || !('IntersectionObserver' in window)) {
            return;
        }

        var observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (!entry.isIntersecting) {
                    return;
                }
                var element = entry.target;
                var target = Number(element.textContent.trim());
                if (!Number.isFinite(target) || target < 1) {
                    observer.unobserve(element);
                    return;
                }
                var startedAt;
                var duration = Math.min(1100, 520 + target * 24);
                function draw(timestamp) {
                    if (startedAt === undefined) {
                        startedAt = timestamp;
                    }
                    var progress = Math.min(1, (timestamp - startedAt) / duration);
                    var eased = 1 - Math.pow(1 - progress, 4);
                    element.textContent = String(Math.round(target * eased));
                    if (progress < 1) {
                        window.requestAnimationFrame(draw);
                    } else {
                        element.textContent = String(target);
                    }
                }
                window.requestAnimationFrame(draw);
                observer.unobserve(element);
            });
        }, {threshold: 0.65});
        counters.forEach(function (counter) {
            observer.observe(counter);
        });
    }

    function setupPointerLight() {
        if (!finePointer.matches || reducedMotion.matches) {
            return;
        }
        var pointerFrame = 0;
        var pointerX = window.innerWidth * 0.72;
        var pointerY = window.innerHeight * 0.22;

        document.addEventListener('pointermove', function (event) {
            pointerX = event.clientX;
            pointerY = event.clientY;
            if (pointerFrame) {
                return;
            }
            pointerFrame = window.requestAnimationFrame(function () {
                root.style.setProperty('--pointer-x', pointerX + 'px');
                root.style.setProperty('--pointer-y', pointerY + 'px');
                pointerFrame = 0;
            });
        }, {passive: true});
    }

    function setupTiltCards() {
        if (!finePointer.matches || reducedMotion.matches) {
            return;
        }
        var cards = document.querySelectorAll('.item-card, .feature-card, .hero-shelf, .hero-archive');
        cards.forEach(function (card) {
            card.classList.add('can-tilt');
            card.addEventListener('pointermove', function (event) {
                var bounds = card.getBoundingClientRect();
                var x = (event.clientX - bounds.left) / bounds.width;
                var y = (event.clientY - bounds.top) / bounds.height;
                card.style.setProperty('--tilt-x', ((0.5 - y) * 4).toFixed(2) + 'deg');
                card.style.setProperty('--tilt-y', ((x - 0.5) * 5).toFixed(2) + 'deg');
                card.style.setProperty('--card-light-x', (x * 100).toFixed(1) + '%');
                card.style.setProperty('--card-light-y', (y * 100).toFixed(1) + '%');
            });
            card.addEventListener('pointerleave', function () {
                card.style.setProperty('--tilt-x', '0deg');
                card.style.setProperty('--tilt-y', '0deg');
                card.style.setProperty('--card-light-x', '50%');
                card.style.setProperty('--card-light-y', '0%');
            });
        });
    }

    function setupPressEffects() {
        document.addEventListener('pointerdown', function (event) {
            if (reducedMotion.matches) {
                return;
            }
            var control = event.target.closest('.button, .view-switcher a, .site-nav a');
            if (!control) {
                return;
            }
            var bounds = control.getBoundingClientRect();
            var pulse = document.createElement('span');
            pulse.className = 'press-pulse';
            pulse.style.left = (event.clientX - bounds.left) + 'px';
            pulse.style.top = (event.clientY - bounds.top) + 'px';
            control.appendChild(pulse);
            pulse.addEventListener('animationend', function () {
                pulse.remove();
            });
        });
    }

    function setupConstellation() {
        var explorer = document.querySelector('[data-constellation]');
        if (!explorer) {
            return;
        }
        var nodes = Array.prototype.slice.call(explorer.querySelectorAll('[data-node-id]'));
        var edges = Array.prototype.slice.call(explorer.querySelectorAll('.constellation-lines line'));
        var filters = Array.prototype.slice.call(explorer.querySelectorAll('[data-constellation-filter]'));
        var count = explorer.querySelector('[data-constellation-count]');
        if (!nodes.length || !filters.length || !count) {
            return;
        }

        function visibleNodeIds() {
            var ids = new Set();
            nodes.forEach(function (node) {
                if (!node.hidden) {
                    ids.add(node.dataset.nodeId);
                }
            });
            return ids;
        }

        function clearRelations() {
            nodes.forEach(function (node) {
                node.classList.remove('is-related', 'is-dimmed');
            });
            edges.forEach(function (edge) {
                edge.classList.remove('is-related');
            });
        }

        function highlight(node) {
            clearRelations();
            var nodeId = node.dataset.nodeId;
            var relatedIds = new Set([nodeId]);
            edges.forEach(function (edge) {
                if (edge.hidden) {
                    return;
                }
                if (edge.dataset.source === nodeId || edge.dataset.target === nodeId) {
                    edge.classList.add('is-related');
                    relatedIds.add(edge.dataset.source);
                    relatedIds.add(edge.dataset.target);
                }
            });
            nodes.forEach(function (candidate) {
                if (candidate.hidden) {
                    return;
                }
                var related = relatedIds.has(candidate.dataset.nodeId);
                candidate.classList.toggle('is-related', related);
                candidate.classList.toggle('is-dimmed', !related);
            });
        }

        function applyFilter(media) {
            clearRelations();
            filters.forEach(function (button) {
                var active = button.dataset.constellationFilter === media;
                button.classList.toggle('is-active', active);
                button.setAttribute('aria-pressed', String(active));
            });
            nodes.forEach(function (node) {
                node.hidden = media !== 'ALL' && node.dataset.media !== media;
            });
            var ids = visibleNodeIds();
            edges.forEach(function (edge) {
                edge.hidden = !ids.has(edge.dataset.source) || !ids.has(edge.dataset.target);
            });
            count.textContent = String(ids.size);
        }

        filters.forEach(function (button) {
            button.addEventListener('click', function () {
                applyFilter(button.dataset.constellationFilter);
            });
        });
        nodes.forEach(function (node) {
            node.addEventListener('pointerenter', function () { highlight(node); });
            node.addEventListener('pointerleave', function () {
                if (document.activeElement !== node) {
                    clearRelations();
                }
            });
            node.addEventListener('focus', function () { highlight(node); });
            node.addEventListener('blur', clearRelations);
        });
        explorer.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                clearRelations();
                filters[0].focus();
            }
        });
        applyFilter('ALL');
    }

    function setupExhibitionGallery() {
        var gallery = document.querySelector('[data-exhibition-gallery]');
        if (!gallery) {
            return;
        }
        var items = Array.prototype.slice.call(gallery.querySelectorAll('[data-exhibition-item]'));
        var filters = Array.prototype.slice.call(gallery.querySelectorAll('[data-exhibition-filter]'));
        var count = gallery.querySelector('[data-exhibition-count]');
        if (!items.length || !filters.length || !count) {
            return;
        }

        function applyFilter(media) {
            var visible = 0;
            filters.forEach(function (button) {
                var active = button.dataset.exhibitionFilter === media;
                button.classList.toggle('is-active', active);
                button.setAttribute('aria-pressed', String(active));
            });
            items.forEach(function (item) {
                var show = media === 'ALL' || item.dataset.media === media;
                item.hidden = !show;
                if (show) {
                    visible++;
                }
            });
            count.textContent = String(visible);
        }

        filters.forEach(function (button) {
            button.addEventListener('click', function () {
                applyFilter(button.dataset.exhibitionFilter);
            });
        });
        gallery.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                applyFilter('ALL');
                filters[0].focus();
            }
        });
        applyFilter('ALL');
    }

    function setupChronicleFilters() {
        var timeline = document.querySelector('[data-chronicle-timeline]');
        if (!timeline) {
            return;
        }
        var moments = Array.prototype.slice.call(timeline.querySelectorAll('[data-chronicle-moment]'));
        var filters = Array.prototype.slice.call(timeline.querySelectorAll('[data-chronicle-filter]'));
        var count = timeline.querySelector('[data-chronicle-count]');
        if (!moments.length || !filters.length || !count) {
            return;
        }

        function applyFilter(type) {
            var visible = 0;
            filters.forEach(function (button) {
                var active = button.dataset.chronicleFilter === type;
                button.classList.toggle('is-active', active);
                button.setAttribute('aria-pressed', String(active));
            });
            moments.forEach(function (moment) {
                var show = type === 'ALL' || moment.dataset.momentType === type;
                moment.hidden = !show;
                if (show) {
                    visible++;
                }
            });
            count.textContent = String(visible);
        }

        filters.forEach(function (button) {
            button.addEventListener('click', function () {
                applyFilter(button.dataset.chronicleFilter);
            });
        });
        timeline.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                applyFilter('ALL');
                filters[0].focus();
            }
        });
        applyFilter('ALL');
    }

    function setupComparison() {
        var form = document.querySelector('[data-compare-selector]');
        var left = form && form.querySelector('[data-compare-left]');
        var right = form && form.querySelector('[data-compare-right]');
        var swap = form && form.querySelector('[data-compare-swap]');
        if (!form || !left || !right || !swap) {
            return;
        }

        function updateSwapState() {
            swap.disabled = !left.value && !right.value;
        }

        swap.addEventListener('click', function () {
            var previousLeft = left.value;
            left.value = right.value;
            right.value = previousLeft;
            updateSwapState();
            if (left.value && right.value) {
                if (typeof form.requestSubmit === 'function') {
                    form.requestSubmit();
                } else {
                    form.submit();
                }
            } else {
                (left.value ? right : left).focus();
            }
        });
        left.addEventListener('change', updateSwapState);
        right.addEventListener('change', updateSwapState);
        updateSwapState();
    }

    function setupJourneyFilters() {
        var board = document.querySelector('[data-journey-board]');
        if (!board) {
            return;
        }
        var items = Array.prototype.slice.call(board.querySelectorAll('[data-journey-item]'));
        var filters = Array.prototype.slice.call(board.querySelectorAll('[data-journey-filter]'));
        var count = board.querySelector('[data-journey-count]');
        if (!items.length || !filters.length || !count) {
            return;
        }

        function applyFilter(filter) {
            var visible = 0;
            filters.forEach(function (button) {
                var active = button.dataset.journeyFilter === filter;
                button.classList.toggle('is-active', active);
                button.setAttribute('aria-pressed', String(active));
            });
            items.forEach(function (item) {
                var show = filter === 'ALL' || item.dataset.status === filter || item.dataset.media === filter;
                item.hidden = !show;
                if (show) {
                    visible += 1;
                }
            });
            count.textContent = String(visible);
        }

        filters.forEach(function (button) {
            button.addEventListener('click', function () {
                applyFilter(button.dataset.journeyFilter);
            });
        });
        board.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                applyFilter('ALL');
                filters[0].focus();
            }
        });
        applyFilter('ALL');
    }

    setupThemeControl();
    setupNavigation();
    setupCommandPalette();
    setupScrollState();
    setupCoverFallbacks();
    setupFormGuidance();
    setupRevealMotion();
    setupCounters();
    setupPointerLight();
    setupTiltCards();
    setupPressEffects();
    setupConstellation();
    setupExhibitionGallery();
    setupChronicleFilters();
    setupComparison();
    setupJourneyFilters();
}());
