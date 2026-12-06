export function getUrlParam(name) {
  try {
    const params = new URLSearchParams(globalThis.location?.search || "");
    return params.get(name);
  } catch {
    return null;
  }
}

export function getEffectiveLang(state) {
  const override = getUrlParam("lang");
  if (override === "en" || override === "vi") return override;
  return state?.language === "vi" ? "vi" : "en";
}

export function resolvePageTheme(state, defaultMode = "light") {
  const override = getUrlParam("theme");
  if (override === "light" || override === "dark") return override;

  const pref = state?.theme;
  if (pref === "light" || pref === "dark") return pref;
  return defaultMode === "dark" ? "dark" : "light";
}

export function applyTheme(theme) {
  const normalized = theme === "dark" ? "dark" : "light";
  if (typeof document !== "undefined" && document.documentElement) {
    document.documentElement.dataset.theme = normalized;
  }
  return normalized;
}
