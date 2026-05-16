(function () {
  const body = document.body;

  const formatNumber = (value, decimals) => {
    if (Number.isNaN(value)) {
      return '';
    }

    return value.toLocaleString(undefined, {
      minimumFractionDigits: decimals,
      maximumFractionDigits: decimals
    });
  };

  const createScrim = () => {
    if (!document.querySelector('.app-shell') || document.querySelector('.shell-scrim')) {
      return null;
    }

    const scrim = document.createElement('div');
    scrim.className = 'shell-scrim';
    document.body.appendChild(scrim);
    return scrim;
  };

  const setupSidebarToggle = () => {
    const sidebar = document.querySelector('[data-sidebar]');
    const toggle = document.querySelector('[data-nav-toggle]');

    if (!sidebar || !toggle) {
      return;
    }

    const scrim = createScrim();

    const close = () => {
      body.classList.remove('nav-open');
      toggle.setAttribute('aria-expanded', 'false');
    };

    const open = () => {
      body.classList.add('nav-open');
      toggle.setAttribute('aria-expanded', 'true');
    };

    toggle.addEventListener('click', () => {
      if (body.classList.contains('nav-open')) {
        close();
      } else {
        open();
      }
    });

    if (scrim) {
      scrim.addEventListener('click', close);
    }

    sidebar.querySelectorAll('a').forEach((link) => {
      link.addEventListener('click', close);
    });

    window.addEventListener('resize', () => {
      if (window.innerWidth > 980) {
        close();
      }
    });
  };

  const setupCounters = () => {
    const counters = document.querySelectorAll('[data-counter]');

    if (!counters.length) {
      return;
    }

    const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    const animate = (element) => {
      const rawTarget = element.getAttribute('data-counter');
      const target = Number(rawTarget);

      if (Number.isNaN(target)) {
        return;
      }

      const prefix = element.getAttribute('data-prefix') || '';
      const suffix = element.getAttribute('data-suffix') || '';
      const decimals = Number(element.getAttribute('data-decimals') || '0');

      if (prefersReducedMotion) {
        element.textContent = prefix + formatNumber(target, decimals) + suffix;
        return;
      }

      const duration = 900;
      const start = performance.now();

      const step = (timestamp) => {
        const progress = Math.min((timestamp - start) / duration, 1);
        const eased = 1 - Math.pow(1 - progress, 3);
        const value = target * eased;
        element.textContent = prefix + formatNumber(value, decimals) + suffix;

        if (progress < 1) {
          requestAnimationFrame(step);
        } else {
          element.textContent = prefix + formatNumber(target, decimals) + suffix;
        }
      };

      requestAnimationFrame(step);
    };

    if (!('IntersectionObserver' in window)) {
      counters.forEach(animate);
      return;
    }

    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting || entry.target.getAttribute('data-counted') === 'true') {
          return;
        }

        entry.target.setAttribute('data-counted', 'true');
        animate(entry.target);
        observer.unobserve(entry.target);
      });
    }, { threshold: 0.5 });

    counters.forEach((counter) => observer.observe(counter));
  };

  const setupFilters = () => {
    const inputs = document.querySelectorAll('[data-filter-input]');

    inputs.forEach((input) => {
      const selector = input.getAttribute('data-filter-input');
      if (!selector) {
        return;
      }

      const rows = Array.from(document.querySelectorAll(selector));
      const empty = input.getAttribute('data-empty-target')
        ? document.querySelector(input.getAttribute('data-empty-target'))
        : null;

      const applyFilter = () => {
        const term = input.value.trim().toLowerCase();
        let visibleCount = 0;

        rows.forEach((row) => {
          const haystack = (row.getAttribute('data-search') || row.textContent || '').toLowerCase();
          const matches = !term || haystack.includes(term);
          row.hidden = !matches;

          if (matches) {
            visibleCount += 1;
          }
        });

        if (empty) {
          empty.hidden = visibleCount !== 0;
        }
      };

      input.addEventListener('input', applyFilter);
      applyFilter();
    });
  };

  const setupUppercaseInputs = () => {
    document.querySelectorAll('[data-uppercase]').forEach((input) => {
      input.addEventListener('input', () => {
        const { selectionStart, selectionEnd } = input;
        input.value = input.value.toUpperCase();
        if (typeof selectionStart === 'number' && typeof selectionEnd === 'number') {
          input.setSelectionRange(selectionStart, selectionEnd);
        }
      });
    });
  };

  const setupFillButtons = () => {
    document.querySelectorAll('[data-fill-value]').forEach((button) => {
      button.addEventListener('click', () => {
        const targetSelector = button.getAttribute('data-fill-target');
        const value = button.getAttribute('data-fill-value');

        if (!targetSelector || !value) {
          return;
        }

        const target = document.querySelector(targetSelector);
        if (!target) {
          return;
        }

        target.value = value;
        target.dispatchEvent(new Event('input', { bubbles: true }));
        target.focus();
      });
    });
  };

  const setupPasswordStrength = () => {
    const passwordInput = document.querySelector('[data-password-strength]');
    if (!passwordInput) {
      return;
    }

    const bars = Array.from(document.querySelectorAll('.strength-bar'));
    const text = document.querySelector('[data-strength-text]');

    const render = () => {
      const length = passwordInput.value.length;
      let activeBars = 0;
      let label = 'Use at least 8 characters';

      if (length >= 1) {
        activeBars = 1;
        label = 'Weak';
      }

      if (length >= 6) {
        activeBars = 2;
        label = 'Good';
      }

      if (length >= 10) {
        activeBars = 3;
        label = 'Strong';
      }

      bars.forEach((bar, index) => {
        bar.classList.toggle('is-active', index < activeBars);
      });

      if (text) {
        text.textContent = label;
      }
    };

    passwordInput.addEventListener('input', render);
    render();
  };

  const setupLocalClock = () => {
    const clock = document.querySelector('[data-local-clock]');
    if (!clock) {
      return;
    }

    const update = () => {
      clock.textContent = new Date().toLocaleString(undefined, {
        weekday: 'short',
        month: 'short',
        day: 'numeric',
        hour: 'numeric',
        minute: '2-digit'
      });
    };

    update();
    setInterval(update, 60000);
  };

  document.addEventListener('DOMContentLoaded', () => {
    setupSidebarToggle();
    setupCounters();
    setupFilters();
    setupUppercaseInputs();
    setupFillButtons();
    setupPasswordStrength();
    setupLocalClock();
  });
})();
