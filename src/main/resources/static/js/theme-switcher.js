(function () {
  const STORAGE_KEY = 'stockpulse-theme';
  const root = document.documentElement;
  const icons = {
    dark: (
      '<svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">' +
      '<path fill="currentColor" d="M12 4.75a.75.75 0 0 1 .75.75v1.5a.75.75 0 0 1-1.5 0V5.5a.75.75 0 0 1 .75-.75Zm0 12.5a.75.75 0 0 1 .75.75v1.5a.75.75 0 0 1-1.5 0V18a.75.75 0 0 1 .75-.75Zm7.25-4a.75.75 0 0 1 0 1.5h-1.5a.75.75 0 0 1 0-1.5h1.5ZM7.75 14a.75.75 0 0 1-.75.75H5.5a.75.75 0 0 1 0-1.5H7a.75.75 0 0 1 .75.75Zm8.308-5.808a.75.75 0 0 1 1.06 0l1.061 1.06a.75.75 0 0 1-1.06 1.061l-1.061-1.06a.75.75 0 0 1 0-1.061Zm-10.237 0a.75.75 0 0 1 1.06 1.06l-1.06 1.061A.75.75 0 1 1 4.76 9.252l1.06-1.06Zm12.359 10.237a.75.75 0 0 1-1.06 1.06l-1.061-1.06a.75.75 0 0 1 1.06-1.061l1.061 1.06ZM6.88 17.368a.75.75 0 0 1 0 1.06l-1.06 1.061a.75.75 0 1 1-1.061-1.06l1.06-1.061a.75.75 0 0 1 1.061 0ZM12 8.5a3.5 3.5 0 1 1 0 7 3.5 3.5 0 0 1 0-7Z"/>' +
      '</svg>'
    ),
    light: (
      '<svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">' +
      '<path fill="currentColor" d="M14.92 4.64a.75.75 0 0 1 .62 1.08 6.75 6.75 0 1 0 8.74 8.74.75.75 0 0 1 1.08.62 8.25 8.25 0 1 1-10.44-10.44Z" transform="translate(-2 -2)"/>' +
      '</svg>'
    )
  };

  const isDarkPreferred = window.matchMedia('(prefers-color-scheme: dark)').matches;
  const savedTheme = localStorage.getItem(STORAGE_KEY);
  const initialTheme = savedTheme === 'light' || savedTheme === 'dark'
    ? savedTheme
    : (isDarkPreferred ? 'dark' : 'light');

  const getIcon = (theme) => (theme === 'dark' ? icons.dark : icons.light);
  const getLabel = (theme) => (theme === 'dark' ? 'Dark' : 'Light');
  const getMarkup = (theme) => (
    '<span class="theme-toggle__icon" aria-hidden="true">' + getIcon(theme) + '</span>' +
    '<span class="theme-toggle__text">' + getLabel(theme) + '</span>'
  );

  const applyTheme = (theme) => {
    root.setAttribute('data-theme', theme);
    toggle.innerHTML = getMarkup(theme);
    toggle.setAttribute('data-theme-state', theme);
    toggle.setAttribute('aria-label', `Switch to ${theme === 'dark' ? 'light' : 'dark'} theme`);
    window.dispatchEvent(new CustomEvent('theme:change', {
      detail: { theme }
    }));
  };

  const toggle = document.createElement('button');
  toggle.className = 'theme-toggle';
  toggle.type = 'button';
  applyTheme(initialTheme);
  toggle.innerHTML = getMarkup(initialTheme);
  toggle.setAttribute('data-theme-state', initialTheme);
  toggle.setAttribute('aria-label', `Switch to ${initialTheme === 'dark' ? 'light' : 'dark'} theme`);

  toggle.addEventListener('click', () => {
    const next = root.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
    localStorage.setItem(STORAGE_KEY, next);
    applyTheme(next);
  });

  const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
  mediaQuery.addEventListener('change', (event) => {
    if (!localStorage.getItem(STORAGE_KEY)) {
      applyTheme(event.matches ? 'dark' : 'light');
    }
  });

  document.addEventListener('DOMContentLoaded', () => {
    document.body.appendChild(toggle);
  });
})();
