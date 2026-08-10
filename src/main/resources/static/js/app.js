(function () {
    'use strict';

    var root = document.documentElement;
    var reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    var finePointer = window.matchMedia('(hover: hover) and (pointer: fine)');
    root.classList.add('has-js');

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
            '.metadata-source-card', '.tag-row', '.error-card'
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

    setupNavigation();
    setupScrollState();
    setupCoverFallbacks();
    setupFormGuidance();
    setupRevealMotion();
    setupCounters();
    setupPointerLight();
    setupTiltCards();
    setupPressEffects();
}());
