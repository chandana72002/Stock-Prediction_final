(function () {
  if (typeof window.Chart === 'undefined') {
    return;
  }

  const readTokens = () => {
    const styles = getComputedStyle(document.documentElement);
    const bodyStyles = getComputedStyle(document.body);
    const token = (name, fallback) => styles.getPropertyValue(name).trim() || fallback;

    return {
      accent: token('--accent', '#4f8cff'),
      accentStrong: token('--accent-strong', '#2563eb'),
      accentSoft: token('--accent-soft', 'rgba(79, 140, 255, 0.16)'),
      text: token('--text', '#e2e8f0'),
      textMuted: token('--text-muted', '#94a3b8'),
      textSubtle: token('--text-subtle', '#cbd5e1'),
      line: token('--line', 'rgba(148, 163, 184, 0.2)'),
      panel: token('--panel-2', '#0f172a'),
      success: token('--success', '#10b981'),
      danger: token('--danger', '#f87171'),
      warning: token('--warning', '#f59e0b'),
      fontFamily: bodyStyles.fontFamily || 'system-ui, sans-serif'
    };
  };

  const applyDefaults = () => {
    const tokens = readTokens();

    Chart.defaults.color = tokens.textMuted;
    Chart.defaults.borderColor = tokens.line;
    Chart.defaults.font.family = tokens.fontFamily;
    Chart.defaults.plugins.legend.labels.color = tokens.textMuted;
    Chart.defaults.plugins.tooltip.backgroundColor = tokens.panel;
    Chart.defaults.plugins.tooltip.titleColor = tokens.text;
    Chart.defaults.plugins.tooltip.bodyColor = tokens.textMuted;
    Chart.defaults.plugins.tooltip.borderColor = tokens.line;
    Chart.defaults.plugins.tooltip.borderWidth = 1;
    Chart.defaults.scale.grid.color = tokens.line;
    Chart.defaults.scale.ticks.color = tokens.textMuted;
  };

  applyDefaults();
  window.addEventListener('theme:change', applyDefaults);

  window.chartTheme = {
    readTokens,
    applyDefaults
  };
})();
