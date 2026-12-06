import {
  extApi,
  hasRequiredHostPermissions,
  requestRequiredHostPermissions,
  isAllowedIncognitoAccess,
  sendRuntimeMessage,
} from "../lib/browser-api.js";
import { getState, updateState, computeResilienceSummary } from "../lib/storage.js";
import { t } from "../lib/i18n.js";
import { getEffectiveLang, resolvePageTheme, applyTheme } from "../lib/theme.js";

let appState = null;
let activeLang = "en";
let activeTheme = "light";
let protectionStatus = {
  paused: false,
  strictActive: false,
  pausedUntil: null,
  hasHostPermission: true,
  syncedDomainCount: 0,
  customDomainCount: 0,
};
let incognitoAllowed = null;
let hasHostPerm = true;

async function fetchStatus() {
  const res = await sendRuntimeMessage({ type: "GET_PROTECTION_STATUS" });
  if (res?.ok && res.status) {
    protectionStatus = res.status;
  }
  hasHostPerm = await hasRequiredHostPermissions();
  incognitoAllowed = await isAllowedIncognitoAccess();
}

function render() {
  document.documentElement.lang = activeLang;
  document.getElementById("theme-toggle-btn").textContent =
    activeTheme === "dark" ? "☀️" : "🌙";

  const summary = computeResilienceSummary(appState);

  document.getElementById("stat-today").textContent = String(summary.todayWins);
  document.getElementById("stat-redirects").textContent = String(summary.totalRedirects);
  document.getElementById("stat-actions").textContent = String(summary.totalActionsDone);

  document.getElementById("lbl-today").textContent = t("todayWins", activeLang);
  document.getElementById("momentum-msg").textContent =
    summary.todayWins > 0
      ? t("momentumPositive", activeLang, { count: summary.todayWins })
      : t("momentumZero", activeLang);
  document.getElementById("lbl-redirects").textContent = t("totalRedirected", activeLang);
  document.getElementById("lbl-actions").textContent = t("actionsDone", activeLang);

  const banner = document.getElementById("status-banner");
  const statusText = document.getElementById("status-text");
  const statusSub = document.getElementById("status-sub");
  const resumeBtn = document.getElementById("resume-btn");
  const pauseLinkBtn = document.getElementById("pause-link-btn");
  const pairRow = document.querySelector(".popup-action-pair");

  const permAlert = document.getElementById("perm-alert");
  if (!hasHostPerm) {
    permAlert.classList.remove("hidden");
    document.getElementById("perm-alert-text").textContent = t("grantPermTitle", activeLang);
    document.getElementById("grant-perm-btn").textContent = t("grantPermBtn", activeLang);
  } else {
    permAlert.classList.add("hidden");
  }

  if (protectionStatus.paused && protectionStatus.pausedUntil) {
    const mins = Math.max(1, Math.ceil((protectionStatus.pausedUntil - Date.now()) / 60_000));
    banner.classList.add("paused");
    statusText.textContent = t("statusPaused", activeLang, { min: mins });
    resumeBtn.classList.remove("hidden");
    pauseLinkBtn.classList.add("hidden");
    pairRow.style.gridTemplateColumns = "1fr";
  } else if (protectionStatus.strictActive) {
    banner.classList.remove("paused");
    statusText.textContent = t("statusStrict", activeLang);
    resumeBtn.classList.add("hidden");
    pauseLinkBtn.classList.add("hidden");
    pairRow.style.gridTemplateColumns = "1fr";
  } else {
    banner.classList.remove("paused");
    statusText.textContent = t("statusProtected", activeLang);
    resumeBtn.classList.add("hidden");
    pauseLinkBtn.classList.remove("hidden");
    pairRow.style.gridTemplateColumns = "1fr 1fr";
  }

  const totalSynced = protectionStatus.syncedDomainCount || 0;
  statusSub.textContent =
    totalSynced > 0
      ? t("syncedDomainsCount", activeLang, { count: totalSynced.toLocaleString() })
      : "";

  const incEl = document.getElementById("incognito-note");
  if (incognitoAllowed === true) {
    incEl.textContent = `✓ ${t("incognitoOk", activeLang)}`;
    incEl.classList.add("ok");
  } else {
    incEl.textContent = `ℹ️ ${t("incognitoWarn", activeLang)}`;
    incEl.classList.remove("ok");
  }

  document.getElementById("proactive-btn").textContent = t("proactiveInterrupt", activeLang);
  document.getElementById("resume-btn").textContent = t("resumeNow", activeLang);
  document.getElementById("dashboard-btn").textContent = t("dashboardShort", activeLang);
  document.getElementById("pause-link-btn").textContent = t("pauseShort", activeLang);

  document.querySelectorAll(".lang-toggle button").forEach((b) => {
    b.classList.toggle("active", b.dataset.lang === activeLang);
  });
}

async function init() {
  appState = await getState();
  activeLang = getEffectiveLang(appState);
  activeTheme = applyTheme(resolvePageTheme(appState, "light"));
  await fetchStatus();
  render();

  document.getElementById("grant-perm-btn").addEventListener("click", async () => {
    const granted = await requestRequiredHostPermissions();
    if (granted) {
      await sendRuntimeMessage({ type: "SYNC_RULES" });
      sendRuntimeMessage({ type: "SYNC_BLOCKLISTS_NOW" }).catch(() => {});
      await fetchStatus();
      render();
    }
  });

  document.getElementById("proactive-btn").addEventListener("click", () => {
    extApi.tabs.create({ url: extApi.runtime.getURL("pages/redirect.html?preview=1") });
  });

  document.getElementById("dashboard-btn").addEventListener("click", () => {
    extApi.tabs.create({ url: extApi.runtime.getURL("pages/dashboard.html") });
  });

  document.getElementById("pause-link-btn").addEventListener("click", () => {
    extApi.tabs.create({ url: extApi.runtime.getURL("pages/dashboard.html#protection") });
  });

  document.getElementById("resume-btn").addEventListener("click", async () => {
    await sendRuntimeMessage({ type: "RESUME_PROTECTION" });
    await fetchStatus();
    render();
  });

  document.getElementById("theme-toggle-btn").addEventListener("click", async () => {
    activeTheme = applyTheme(activeTheme === "dark" ? "light" : "dark");
    appState = await updateState((curr) => ({ ...curr, theme: activeTheme }));
    render();
  });

  document.querySelectorAll(".lang-toggle button").forEach((btn) => {
    btn.addEventListener("click", async () => {
      activeLang = btn.dataset.lang;
      appState = await updateState((curr) => ({ ...curr, language: activeLang }));
      render();
    });
  });
}

init();
