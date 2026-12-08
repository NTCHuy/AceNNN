import {
  hasRequiredHostPermissions,
  requestRequiredHostPermissions,
  sendRuntimeMessage,
} from "../lib/browser-api.js";
import { el, createSvgImage } from "../lib/dom.js";
import { CUTE_ANIMAL_CARDS, RARE_SECRET_MEMES } from "../lib/cute-animals.js";
import { renderSanctuarySvg } from "../lib/sanctuary-art.js";
import {
  REWARD_CATALOG,
  getRankForXp,
  getSanctuaryStage,
  normalizeGamification,
  refreshDailyQuests,
  setActivePalette,
} from "../lib/gamification.js";
import {
  getState,
  saveState,
  updateState,
  getCache,
  createDefaultState,
  computeResilienceSummary,
  validateImportPayload,
  normalizeIfThenProfiles,
  syncLegacyIfThenPlan,
  toDateKey,
} from "../lib/storage.js";
import { normalizeDomain, isInStrictWindow, isPauseActive } from "../lib/rules-helper.js";
import { TRIGGER_TAGS } from "../lib/presets.js";
import { t, pickLocalized } from "../lib/i18n.js";
import {
  getUrlParam,
  getEffectiveLang,
  resolvePageTheme,
  applyTheme,
} from "../lib/theme.js";

let appState = null;
let appCache = null;
let activeLang = "en";
let activeTheme = "light";
let hasHostPerm = true;
let countdownTimer = null;
let countdownReady = false;
let pendingCustomImageDataUrl = null;

function showToast(msg) {
  const el = document.getElementById("toast");
  el.textContent = msg;
  el.classList.add("show");
  setTimeout(() => el.classList.remove("show"), 2400);
}

async function syncBackgroundRules() {
  await sendRuntimeMessage({ type: "SYNC_RULES" });
}

function setActiveTab(tabName) {
  const valid = ["overview", "hobbies", "memes", "protection", "data"];
  const target = valid.includes(tabName) ? tabName : "overview";

  document.querySelectorAll(".tab-btn").forEach((btn) => {
    const isActive = btn.dataset.tab === target;
    btn.classList.toggle("active", isActive);
    btn.setAttribute("aria-selected", isActive ? "true" : "false");
  });
  document.querySelectorAll(".tab-panel").forEach((panel) => {
    panel.classList.toggle("hidden", panel.id !== `panel-${target}`);
  });
}

function populateHourSelect(selectEl) {
  selectEl.replaceChildren();
  for (let h = 0; h < 24; h += 1) {
    const opt = document.createElement("option");
    opt.value = String(h);
    opt.textContent = `${String(h).padStart(2, "0")}:00`;
    selectEl.appendChild(opt);
  }
}

function populateIntervalSelect(selectEl, lang, selectedVal) {
  selectEl.replaceChildren();
  const opts = [
    { val: 24, label: t("hours24", lang) },
    { val: 72, label: t("hours72", lang) },
    { val: 168, label: t("hours168", lang) },
  ];
  for (const o of opts) {
    const optEl = document.createElement("option");
    optEl.value = String(o.val);
    optEl.textContent = o.label;
    selectEl.appendChild(optEl);
  }
  selectEl.value = String(selectedVal || 24);
}

function formatSyncTime(iso, lang) {
  if (!iso) return t("neverSynced", lang);
  try {
    const d = new Date(iso);
    return t("lastSynced", lang, { time: d.toLocaleString() });
  } catch {
    return t("neverSynced", lang);
  }
}

function renderPermissionBanner() {
  const lang = activeLang;
  const banner = document.getElementById("dash-perm-banner");
  if (hasHostPerm) {
    banner.classList.add("hidden");
  } else {
    banner.classList.remove("hidden");
    document.getElementById("dash-perm-title").textContent = t("grantPermTitle", lang);
    document.getElementById("dash-perm-desc").textContent = t("grantPermDesc", lang);
    document.getElementById("dash-perm-btn").textContent = t("grantPermBtn", lang);
  }
}

function renderSanctuaryAndVault() {
  const lang = activeLang;
  const gami = normalizeGamification(appState.gamification, toDateKey());
  const rank = getRankForXp(gami.xp);
  const stage = getSanctuaryStage(gami.xp);

  const sancArt = document.getElementById("dash-sanctuary-art");
  if (sancArt) {
    sancArt.replaceChildren(
      createSvgImage(renderSanctuarySvg(stage.stage, gami.activePalette), pickLocalized(stage.name, lang))
    );
    document.getElementById("dash-rank-pill").textContent = t("xpBadgeText", lang, {
      level: rank.level,
      rank: pickLocalized(rank.name, lang),
      xp: gami.xp,
    });
    document.getElementById("dash-stage-label").textContent = t("sanctuaryStageLabel", lang, {
      stage: stage.stage + 1,
      total: stage.totalStages,
      name: pickLocalized(stage.name, lang),
    });
    document.getElementById("dash-sanctuary-title").textContent = t("sanctuaryTitle", lang);
    document.getElementById("dash-sanctuary-sub").textContent = t("sanctuaryNeverWilts", lang);
    document.getElementById("dash-xp-fill").style.width = `${rank.progressPct}%`;
    document.getElementById("dash-xp-meta").textContent = rank.nextLevelXp
      ? `${gami.xp} / ${rank.nextLevelXp} XP`
      : `${gami.xp} XP (MAX)`;

    const quests = refreshDailyQuests(gami.dailyQuests, toDateKey());
    document.getElementById("dash-quests-title").textContent = quests.claimedBonus
      ? t("questsAllDoneBadge", lang)
      : t("dailyQuestsTitle", lang);
    const questRows = [
      { done: quests.caughtWave, label: t("questCatchWave", lang) },
      { done: quests.clearedBlocks, label: t("questClearBlocks", lang) },
      { done: quests.completedRescue, label: t("questCompleteRescue", lang) },
    ];
    document.getElementById("dash-quests-list").replaceChildren(
      ...questRows.map((q) =>
        el("div", { className: `quest-row${q.done ? " done" : ""}` }, [
          el("span", { textContent: q.done ? "✅" : "○" }),
          el("span", { textContent: q.label }),
        ])
      )
    );
  }

  const vaultGrid = document.getElementById("dash-vault-grid");
  if (!vaultGrid) return;
  const owned = new Set(gami.unlockedRewards);
  document.getElementById("dash-vault-title").textContent = t("vaultTitle", lang);
  document.getElementById("dash-vault-sub").textContent = t("vaultSubtitle", lang);
  document.getElementById("dash-vault-count").textContent = t("vaultUnlockedCount", lang, {
    owned: owned.size,
    total: REWARD_CATALOG.length,
  });

  vaultGrid.replaceChildren();
  for (const item of REWARD_CATALOG) {
    const isUnlocked = owned.has(item.id);
    const cardChildren = [];
    if (isUnlocked) {
      const animalSpec = CUTE_ANIMAL_CARDS.find((a) => a.id === item.id);
      const rareSpec = RARE_SECRET_MEMES.find((r) => r.id === item.id);
      if (animalSpec) {
        cardChildren.push(
          el("div", { className: "vault-item-art" }, [
            createSvgImage(animalSpec.svg, pickLocalized(item.title, lang)),
          ])
        );
      } else if (rareSpec) {
        cardChildren.push(
          el("div", { className: "vault-item-art" }, [
            createSvgImage(rareSpec.svg, pickLocalized(item.title, lang)),
          ])
        );
      } else {
        cardChildren.push(el("div", { className: "vault-item-emoji", textContent: item.emoji }));
      }
    } else {
      cardChildren.push(el("div", { className: "vault-item-emoji", textContent: "🔒" }));
    }

    cardChildren.push(
      el("div", {
        className: "vault-item-title",
        textContent: isUnlocked ? `${item.emoji} ${pickLocalized(item.title, lang)}` : "???",
      })
    );
    cardChildren.push(
      el("div", {
        className: "vault-item-sub",
        textContent: isUnlocked ? pickLocalized(item.subtitle, lang) : t("paletteLocked", lang),
      })
    );

    if (item.kind === "palette" && isUnlocked) {
      const isActive = gami.activePalette === item.paletteId;
      const eqBtn = el("button", {
        type: "button",
        className: `btn btn-sm ${isActive ? "btn-primary" : "btn-secondary"}`,
        textContent: isActive ? `✓ ${t("paletteEquipped", lang)}` : t("paletteEquipBtn", lang),
      });
      eqBtn.disabled = isActive;
      eqBtn.addEventListener("click", async () => {
        appState = await updateState((curr) => setActivePalette(curr, item.paletteId));
        renderSanctuaryAndVault();
        showToast(t("savedToast", activeLang));
      });
      cardChildren.push(eqBtn);
    }

    vaultGrid.appendChild(
      el("div", { className: `vault-item ${isUnlocked ? "unlocked" : "locked"}` }, cardChildren)
    );
  }
}

function renderOverview() {
  renderSanctuaryAndVault();
  const lang = activeLang;
  const summary = computeResilienceSummary(appState);

  document.getElementById("m-redirects").textContent = String(summary.totalRedirects);
  document.getElementById("m-actions").textContent = String(summary.totalActionsDone);
  const gami = normalizeGamification(appState.gamification, toDateKey());
  document.getElementById("m-resets").textContent = String(gami.completedRescues);
  document.getElementById("m-days").textContent = String(summary.activeResilientDays);

  const renderEmpty = (container) => {
    container.replaceChildren(
      el("div", { className: "empty-state-box" }, [
        el("p", {
          className: "muted",
          style: { margin: "0" },
          textContent: t("noDataYet", lang),
        }),
        el("a", {
          className: "btn btn-secondary btn-sm",
          href: "redirect.html?preview=1",
          target: "_blank",
          textContent: t("emptyTryReset", lang),
        }),
      ])
    );
  };

  const renderBarRow = (label, count, pct) =>
    el("div", {}, [
      el("div", { className: "bar-item-head" }, [
        el("span", { textContent: label }),
        el("strong", { textContent: String(count) }),
      ]),
      el("div", { className: "bar-track" }, [
        el("div", { className: "bar-fill", style: { width: `${pct}%` } }),
      ]),
    ]);

  const triggerEl = document.getElementById("trigger-chart");
  triggerEl.replaceChildren();
  const triggerEntries = Object.entries(summary.triggerCounts).sort((a, b) => b[1] - a[1]);
  if (triggerEntries.length === 0) {
    renderEmpty(triggerEl);
  } else {
    const maxVal = Math.max(1, triggerEntries[0][1]);
    for (const [key, count] of triggerEntries) {
      const meta = TRIGGER_TAGS.find((x) => x.key === key);
      const label = meta ? `${meta.emoji} ${pickLocalized(meta.label, lang)}` : key;
      const pct = Math.round((count / maxVal) * 100);
      triggerEl.appendChild(renderBarRow(label, count, pct));
    }
  }

  const todEl = document.getElementById("tod-chart");
  todEl.replaceChildren();
  const b = summary.timeBuckets;
  const totalTod = b.morning + b.afternoon + b.evening + b.night;
  if (totalTod === 0) {
    renderEmpty(todEl);
  } else {
    const rows = [
      { label: t("todMorning", lang), val: b.morning },
      { label: t("todAfternoon", lang), val: b.afternoon },
      { label: t("todEvening", lang), val: b.evening },
      { label: t("todNight", lang), val: b.night },
    ];
    const maxB = Math.max(1, ...rows.map((r) => r.val));
    for (const row of rows) {
      const pct = Math.round((row.val / maxB) * 100);
      todEl.appendChild(renderBarRow(row.label, row.val, pct));
    }
  }
}

function renderHobbies() {
  const lang = activeLang;
  const listEl = document.getElementById("hobby-list");
  listEl.replaceChildren();

  for (const hobby of appState.hobbies) {
    const row = document.createElement("div");
    row.className = "hobby-row";

    const main = el("div", { className: "hobby-row-main" }, [
      el("span", { className: "hobby-row-emoji", textContent: hobby.emoji || "✨" }),
      el("div", {}, [
        el("div", { className: "hobby-row-name" }, [
          `${hobby.name} `,
          el("span", { className: "pill", textContent: `+${hobby.completions || 0}` }),
        ]),
        el("div", { className: "hobby-row-micro", textContent: hobby.microAction }),
      ]),
    ]);

    const rm = document.createElement("button");
    rm.type = "button";
    rm.className = "btn btn-ghost btn-sm";
    rm.textContent = t("remove", lang);
    rm.addEventListener("click", async () => {
      appState = await updateState((curr) => ({
        ...curr,
        hobbies: curr.hobbies.filter((h) => h.id !== hobby.id),
      }));
      renderHobbies();
      showToast(t("savedToast", activeLang));
    });

    row.appendChild(main);
    row.appendChild(rm);
    listEl.appendChild(row);
  }

  // Render multiple If-Then profiles matched by lapse reason
  const profilesListEl = document.getElementById("ifthen-profiles-list");
  const profiles = normalizeIfThenProfiles(
    appState.ifThenProfiles,
    appState.ifThenPlan,
    appState.hobbies
  );
  profilesListEl.replaceChildren();
  for (const profile of profiles) {
    const tagMeta = TRIGGER_TAGS.find((x) => x.key === profile.triggerKey);
    const reasonLabel = tagMeta
      ? `${tagMeta.emoji} ${pickLocalized(tagMeta.label, lang)}`
      : `🌐 ${t("ifThenAnyReason", lang)}`;
    const targetHobby =
      appState.hobbies.find((h) => h.id === profile.hobbyId) || appState.hobbies[0];

    const row = document.createElement("div");
    row.className = "hobby-row";

    const main = el("div", { className: "hobby-row-main" }, [
      el("span", { className: "pill", textContent: reasonLabel }),
      el("div", {}, [
        el("div", {
          className: "hobby-row-name",
          textContent: targetHobby
            ? `${targetHobby.emoji || "✨"} ${targetHobby.microAction}`
            : profile.hobbyId,
        }),
        el("div", {
          className: "hobby-row-micro",
          textContent: profile.triggerContext
            ? `${t("ifPrefix", lang)}: ${profile.triggerContext}`
            : "",
        }),
      ]),
    ]);
    row.appendChild(main);

    if (profiles.length > 1) {
      const rmBtn = document.createElement("button");
      rmBtn.type = "button";
      rmBtn.className = "btn btn-ghost btn-sm";
      rmBtn.textContent = t("remove", lang);
      rmBtn.addEventListener("click", async () => {
        appState = await updateState((curr) => {
          const nextProfiles = normalizeIfThenProfiles(
            curr.ifThenProfiles,
            curr.ifThenPlan,
            curr.hobbies
          ).filter((p) => p.id !== profile.id);
          return {
            ...curr,
            ifThenProfiles: nextProfiles,
            ifThenPlan: syncLegacyIfThenPlan(nextProfiles, curr.ifThenPlan),
          };
        });
        renderHobbies();
        showToast(t("savedToast", activeLang));
      });
      row.appendChild(rmBtn);
    }

    profilesListEl.appendChild(row);
  }

  const reasonSel = document.getElementById("ifthen-trigger-select");
  const prevReason = reasonSel.value || "stressed";
  reasonSel.replaceChildren();
  const anyOpt = document.createElement("option");
  anyOpt.value = "any";
  anyOpt.textContent = `🌐 ${t("ifThenAnyReason", lang)}`;
  reasonSel.appendChild(anyOpt);
  for (const tag of TRIGGER_TAGS) {
    const opt = document.createElement("option");
    opt.value = tag.key;
    opt.textContent = `${tag.emoji} ${pickLocalized(tag.label, lang)}`;
    reasonSel.appendChild(opt);
  }
  reasonSel.value = [...reasonSel.options].some((o) => o.value === prevReason)
    ? prevReason
    : "stressed";

  const thenSel = document.getElementById("dash-then-select");
  thenSel.replaceChildren();
  for (const h of appState.hobbies) {
    const opt = document.createElement("option");
    opt.value = h.id;
    opt.textContent = `${h.emoji || "✨"} ${h.microAction}`;
    thenSel.appendChild(opt);
  }
  if (appState.hobbies.length > 0) {
    thenSel.value = appState.hobbies[0].id;
  }
}

function renderSourceList({ container, sources, statuses, lang, onToggle, onRemove }) {
  container.replaceChildren();
  for (const src of sources) {
    const row = document.createElement("div");
    row.className = "source-row";

    const st = statuses?.[src.id];
    const nameChildren = [src.name];
    if (st) {
      nameChildren.push(" ");
      nameChildren.push(
        st.ok
          ? el("span", { className: "badge-ok", textContent: String(st.count) })
          : el("span", {
              className: "badge-err",
              textContent: `${t("syncError", lang)} (${st.count || 0})`,
            })
      );
    }

    const info = el("div", { className: "source-info" }, [
      el("div", { className: "source-name" }, nameChildren),
      el("div", { className: "source-url", textContent: src.url }),
    ]);

    const actions = document.createElement("div");
    actions.className = "source-actions";

    const switchLbl = document.createElement("label");
    switchLbl.className = "switch";
    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.checked = src.enabled !== false;
    checkbox.addEventListener("change", () => onToggle(src.id, checkbox.checked));
    const slider = document.createElement("span");
    slider.className = "slider";
    switchLbl.appendChild(checkbox);
    switchLbl.appendChild(slider);
    actions.appendChild(switchLbl);

    if (!src.builtIn) {
      const rmBtn = document.createElement("button");
      rmBtn.type = "button";
      rmBtn.className = "btn btn-ghost btn-sm";
      rmBtn.textContent = t("remove", lang);
      rmBtn.addEventListener("click", () => onRemove(src.id));
      actions.appendChild(rmBtn);
    }

    row.appendChild(info);
    row.appendChild(actions);
    container.appendChild(row);
  }
}

function renderMemesTab() {
  const lang = activeLang;
  const memeSync = appState.settings.memeSync;
  document.getElementById("meme-sync-toggle").checked = Boolean(memeSync.enabled);
  document.getElementById("include-builtin-toggle").checked = memeSync.includeBuiltin !== false;
  populateIntervalSelect(
    document.getElementById("meme-interval-select"),
    lang,
    memeSync.autoSyncHours
  );

  const cachedCount = (appCache?.memes?.items || []).length;
  document.getElementById("meme-cached-pill").textContent = t("cachedMemesCount", lang, {
    count: cachedCount,
  });
  document.getElementById("meme-last-synced").textContent = formatSyncTime(
    appCache?.memes?.syncedAt,
    lang
  );

  renderSourceList({
    container: document.getElementById("meme-sources-list"),
    sources: memeSync.sources || [],
    statuses: appCache?.memes?.sourceStatuses || {},
    lang,
    onToggle: async (id, checked) => {
      appState = await updateState((curr) => ({
        ...curr,
        settings: {
          ...curr.settings,
          memeSync: {
            ...curr.settings.memeSync,
            sources: curr.settings.memeSync.sources.map((s) =>
              s.id === id ? { ...s, enabled: checked } : s
            ),
          },
        },
      }));
      renderMemesTab();
      showToast(t("savedToast", activeLang));
    },
    onRemove: async (id) => {
      appState = await updateState((curr) => ({
        ...curr,
        settings: {
          ...curr.settings,
          memeSync: {
            ...curr.settings.memeSync,
            sources: curr.settings.memeSync.sources.filter((s) => s.id !== id),
          },
        },
      }));
      renderMemesTab();
      showToast(t("savedToast", activeLang));
    },
  });

  const customList = document.getElementById("custom-memes-list");
  customList.replaceChildren();
  for (const cm of appState.customMemes || []) {
    const row = document.createElement("div");
    row.className = "hobby-row";
    const visualNode = cm.imageDataUrl
      ? el("img", { className: "custom-meme-thumb", src: cm.imageDataUrl, alt: "" })
      : el("span", { className: "hobby-row-emoji", textContent: "💬" });
    const main = el("div", { className: "hobby-row-main" }, [
      visualNode,
      el("div", {}, [
        el("div", { className: "hobby-row-name", textContent: cm.headline }),
        el("div", { className: "hobby-row-micro", textContent: cm.punchline || "" }),
      ]),
    ]);
    row.appendChild(main);
    const rm = document.createElement("button");
    rm.type = "button";
    rm.className = "btn btn-ghost btn-sm";
    rm.textContent = t("remove", lang);
    rm.addEventListener("click", async () => {
      appState = await updateState((curr) => ({
        ...curr,
        customMemes: curr.customMemes.filter((x) => x.id !== cm.id),
      }));
      renderMemesTab();
      showToast(t("savedToast", activeLang));
    });
    row.appendChild(rm);
    customList.appendChild(row);
  }
}

function renderProtection() {
  const lang = activeLang;
  const blockSync = appState.settings.blocklistSync;
  document.getElementById("blocklist-sync-toggle").checked = Boolean(blockSync.enabled);
  populateIntervalSelect(
    document.getElementById("blocklist-interval-select"),
    lang,
    blockSync.autoSyncHours
  );

  const syncedCount = appCache?.blocklist?.totalCount || 0;
  document.getElementById("blocklist-cached-pill").textContent = t("syncedDomainsCount", lang, {
    count: syncedCount.toLocaleString(),
  });
  document.getElementById("blocklist-last-synced").textContent = formatSyncTime(
    appCache?.blocklist?.syncedAt,
    lang
  );

  renderSourceList({
    container: document.getElementById("blocklist-sources-list"),
    sources: blockSync.sources || [],
    statuses: appCache?.blocklist?.sourceStatuses || {},
    lang,
    onToggle: async (id, checked) => {
      appState = await updateState((curr) => ({
        ...curr,
        settings: {
          ...curr.settings,
          blocklistSync: {
            ...curr.settings.blocklistSync,
            sources: curr.settings.blocklistSync.sources.map((s) =>
              s.id === id ? { ...s, enabled: checked } : s
            ),
          },
        },
      }));
      renderProtection();
      showToast(t("savedToast", activeLang));
    },
    onRemove: async (id) => {
      appState = await updateState((curr) => ({
        ...curr,
        settings: {
          ...curr.settings,
          blocklistSync: {
            ...curr.settings.blocklistSync,
            sources: curr.settings.blocklistSync.sources.filter((s) => s.id !== id),
          },
        },
      }));
      renderProtection();
      showToast(t("savedToast", activeLang));
    },
  });

  document.getElementById("default-list-toggle").checked = Boolean(
    appState.settings.defaultBlocklistEnabled
  );

  const list = document.getElementById("domain-list");
  list.replaceChildren();
  for (const domain of appState.settings.customDomains || []) {
    const chip = document.createElement("span");
    chip.className = "domain-chip";
    const span = document.createElement("span");
    span.textContent = domain;
    const btn = document.createElement("button");
    btn.type = "button";
    btn.textContent = "×";
    btn.setAttribute("aria-label", `Remove ${domain}`);
    btn.addEventListener("click", async () => {
      appState = await updateState((curr) => ({
        ...curr,
        settings: {
          ...curr.settings,
          customDomains: curr.settings.customDomains.filter((d) => d !== domain),
        },
      }));
      await syncBackgroundRules();
      renderProtection();
      showToast(t("savedToast", activeLang));
    });
    chip.appendChild(span);
    chip.appendChild(btn);
    list.appendChild(chip);
  }

  const sw = appState.settings.strictWindow;
  document.getElementById("strict-toggle").checked = Boolean(sw.enabled);
  document.getElementById("strict-start").value = String(sw.startHour);
  document.getElementById("strict-end").value = String(sw.endHour);

  const strictActive = isInStrictWindow(sw, new Date());
  const paused = isPauseActive(appState.protection.pausedUntil, Date.now());

  const warnBox = document.getElementById("pause-strict-warning");
  const activeBox = document.getElementById("pause-active-box");
  const flowBox = document.getElementById("pause-friction-flow");

  if (strictActive) {
    warnBox.textContent = t("strictBlockedMsg", lang);
    warnBox.classList.remove("hidden");
    activeBox.classList.add("hidden");
    flowBox.classList.add("hidden");
  } else if (paused) {
    const mins = Math.max(1, Math.ceil((appState.protection.pausedUntil - Date.now()) / 60_000));
    document.getElementById("pause-active-text").textContent = t("statusPaused", lang, { min: mins });
    warnBox.classList.add("hidden");
    activeBox.classList.remove("hidden");
    flowBox.classList.add("hidden");
  } else {
    warnBox.classList.add("hidden");
    activeBox.classList.add("hidden");
    flowBox.classList.remove("hidden");
  }
}

function renderTexts() {
  const lang = activeLang;
  document.documentElement.lang = lang;
  document.getElementById("theme-toggle-btn").textContent =
    activeTheme === "dark" ? "☀️" : "🌙";

  document.getElementById("dash-title").textContent = t("dashTitle", lang);
  document.getElementById("dash-subtitle").textContent = t("dashSubtitle", lang);
  document.getElementById("test-redirect-btn").textContent = t("testRedirectBtn", lang);

  document.getElementById("tab-overview").textContent = `📊 ${t("tabOverview", lang)}`;
  document.getElementById("tab-hobbies").textContent = `✨ ${t("tabHobbies", lang)}`;
  document.getElementById("tab-memes").textContent = `🎨 ${t("tabMemes", lang)}`;
  document.getElementById("tab-protection").textContent = `🛡️ ${t("tabProtection", lang)}`;
  document.getElementById("tab-data").textContent = `🔒 ${t("tabData", lang)}`;

  document.getElementById("ml-redirects").textContent = t("metricRedirects", lang);
  document.getElementById("ml-actions").textContent = t("metricActions", lang);
  document.getElementById("ml-resets").textContent = t("metricResets", lang);
  document.getElementById("ml-days").textContent = t("metricDays", lang);
  document.getElementById("theme-toggle-btn").setAttribute("aria-label", t("toggleThemeAria", lang));
  document.getElementById("anti-shame-note").textContent = t("antiShameNote", lang);
  document.getElementById("trigger-insights-title").textContent = t("triggerInsightsTitle", lang);
  document.getElementById("tod-title").textContent = t("timeOfDayTitle", lang);

  document.getElementById("new-hobby-name").placeholder = t("customHobbyPlaceholder", lang);
  document.getElementById("new-hobby-action").placeholder = t("customActionPlaceholder", lang);
  document.getElementById("add-hobby-btn").textContent = t("addHobbyBtn", lang);
  document.getElementById("ifthen-card-title").textContent = t("ifThenLabel", lang);
  document.getElementById("ifthen-card-sub").textContent = t("ifThenProfilesSubtitle", lang);
  document.getElementById("dash-if-reason-label").textContent = t("ifThenReasonLabel", lang);
  document.getElementById("dash-if-label").textContent = t("ifContextLabel", lang);
  document.getElementById("dash-if-input").placeholder = t("whenLabel", lang);
  document.getElementById("dash-then-label").textContent = t("thenHobbyLabel", lang);
  document.getElementById("save-ifthen-btn").textContent = t("ifThenAddProfileBtn", lang);

  // Memes tab strings
  document.getElementById("meme-sources-title").textContent = t("memeSourcesTitle", lang);
  document.getElementById("meme-sources-desc").textContent = t("memeSourcesDesc", lang);
  document.getElementById("include-builtin-label").textContent = t("includeBuiltinLabel", lang);
  document.getElementById("sync-memes-btn").textContent = t("syncMemesNow", lang);
  document.getElementById("new-meme-source-name").placeholder = t("sourceNamePlaceholder", lang);
  document.getElementById("new-meme-source-url").placeholder = t("addMemeSourcePlaceholder", lang);
  document.getElementById("add-meme-source-btn").textContent = t("addSourceUrlBtn", lang);

  document.getElementById("custom-memes-title").textContent = t("customMemesTitle", lang);
  document.getElementById("custom-memes-desc").textContent = t("customMemesDesc", lang);
  document.getElementById("custom-meme-headline").placeholder = t("memeHeadlinePlaceholder", lang);
  document.getElementById("custom-meme-punchline").placeholder = t("memePunchlinePlaceholder", lang);
  document.getElementById("custom-meme-file-label").textContent = t("memeImageOptional", lang);
  document.getElementById("add-custom-meme-btn").textContent = t("addCustomMemeBtn", lang);

  // Protection tab strings
  document.getElementById("blocklist-sources-title").textContent = t("blocklistSourcesTitle", lang);
  document.getElementById("blocklist-sources-desc").textContent = t("blocklistSourcesDesc", lang);
  document.getElementById("sync-blocklists-btn").textContent = t("syncListsNow", lang);
  document.getElementById("new-blocklist-name").placeholder = t("sourceNamePlaceholder", lang);
  document.getElementById("new-blocklist-url").placeholder = t("sourceUrlPlaceholder", lang);
  document.getElementById("add-blocklist-btn").textContent = t("addSourceUrlBtn", lang);

  document.getElementById("default-list-label").textContent = t("defaultListLabel", lang);
  document.getElementById("default-list-desc").textContent = t("defaultListDesc", lang);
  document.getElementById("custom-domains-title").textContent = t("customDomainsTitle", lang);
  document.getElementById("custom-domains-desc").textContent = t("customDomainsDesc", lang);
  document.getElementById("domain-input").placeholder = t("domainPlaceholder", lang);
  document.getElementById("add-domain-btn").textContent = t("addDomainBtn", lang);

  document.getElementById("strict-title").textContent = t("strictWindowTitle", lang);
  document.getElementById("strict-desc").textContent = t("strictWindowDesc", lang);
  document.getElementById("strict-start-lbl").textContent = t("strictStart", lang);
  document.getElementById("strict-end-lbl").textContent = t("strictEnd", lang);

  document.getElementById("pause-title").textContent = t("frictionPauseTitle", lang);
  document.getElementById("pause-desc").textContent = t("frictionPauseDesc", lang);
  document.getElementById("pause-reason").placeholder = t("pauseReasonPlaceholder", lang);
  document.getElementById("dash-resume-btn").textContent = t("resumeNow", lang);
  if (!countdownTimer) {
    document.getElementById("start-countdown-btn").textContent = t("startCountdownBtn", lang);
  }
  document.getElementById("confirm-pause-btn").textContent = t("confirmPauseBtn", lang);

  document.getElementById("export-btn").textContent = t("exportBtn", lang);
  document.getElementById("import-btn-text").textContent = t("importBtn", lang);
  document.getElementById("reopen-onboard-btn").textContent = t("reopenOnboarding", lang);
  document.getElementById("reset-btn").textContent = t("resetBtn", lang);

  document.querySelectorAll(".lang-toggle button").forEach((b) => {
    b.classList.toggle("active", b.dataset.lang === lang);
  });

  renderPermissionBanner();
  renderOverview();
  renderHobbies();
  renderMemesTab();
  renderProtection();
}

async function compressImageFile(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onerror = () => reject(new Error("Read error"));
    reader.onload = () => {
      const img = new Image();
      img.onerror = () => reject(new Error("Invalid image"));
      img.onload = () => {
        const maxDim = 600;
        let { width, height } = img;
        if (width > maxDim || height > maxDim) {
          const ratio = Math.min(maxDim / width, maxDim / height);
          width = Math.round(width * ratio);
          height = Math.round(height * ratio);
        }
        const canvas = document.createElement("canvas");
        canvas.width = width;
        canvas.height = height;
        const ctx = canvas.getContext("2d");
        ctx.drawImage(img, 0, 0, width, height);
        resolve(canvas.toDataURL("image/jpeg", 0.82));
      };
      img.src = reader.result;
    };
    reader.readAsDataURL(file);
  });
}

function isValidHttpsUrl(raw) {
  try {
    const u = new URL(raw.trim());
    return u.protocol === "https:";
  } catch {
    return false;
  }
}

async function init() {
  populateHourSelect(document.getElementById("strict-start"));
  populateHourSelect(document.getElementById("strict-end"));

  appState = await getState();
  appCache = await getCache();
  activeLang = getEffectiveLang(appState);
  activeTheme = applyTheme(resolvePageTheme(appState, "light"));
  hasHostPerm = await hasRequiredHostPermissions();
  renderTexts();

  const tabParam = getUrlParam("tab");
  const hashTab = window.location.hash.replace("#", "");
  if (tabParam || hashTab) setActiveTab(tabParam || hashTab);

  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      setActiveTab(btn.dataset.tab);
      window.location.hash = btn.dataset.tab;
    });
  });

  document.getElementById("dash-perm-btn").addEventListener("click", async () => {
    const granted = await requestRequiredHostPermissions();
    if (granted) {
      hasHostPerm = true;
      await syncBackgroundRules();
      await sendRuntimeMessage({ type: "SYNC_BLOCKLISTS_NOW" });
      appCache = await getCache();
      renderPermissionBanner();
      renderProtection();
      showToast(t("permGranted", activeLang));
    }
  });

  document.getElementById("test-redirect-btn").addEventListener("click", () => {
    window.open("redirect.html?preview=1", "_blank");
  });

  // Hobbies
  document.getElementById("add-hobby-btn").addEventListener("click", async () => {
    const nameEl = document.getElementById("new-hobby-name");
    const actionEl = document.getElementById("new-hobby-action");
    const name = nameEl.value.trim();
    const microAction = actionEl.value.trim();
    if (!name || !microAction) return;

    appState = await updateState((curr) => ({
      ...curr,
      hobbies: [
        ...curr.hobbies,
        { id: `custom_${Date.now()}`, emoji: "⭐", name, microAction, completions: 0 },
      ],
    }));
    nameEl.value = "";
    actionEl.value = "";
    renderHobbies();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("save-ifthen-btn").addEventListener("click", async () => {
    const triggerKey = document.getElementById("ifthen-trigger-select").value || "any";
    const inputEl = document.getElementById("dash-if-input");
    const tagMeta = TRIGGER_TAGS.find((x) => x.key === triggerKey);
    const fallbackCtx = tagMeta
      ? pickLocalized(tagMeta.label, activeLang)
      : t("ifThenAnyReason", activeLang);
    const triggerContext = inputEl.value.trim() || fallbackCtx;
    const hobbyId = document.getElementById("dash-then-select").value;
    appState = await updateState((curr) => {
      const existing = normalizeIfThenProfiles(
        curr.ifThenProfiles,
        curr.ifThenPlan,
        curr.hobbies
      ).filter((p) => p.triggerKey !== triggerKey);
      const nextProfiles = [
        ...existing,
        {
          id: `ifthen_${Date.now()}`,
          triggerKey,
          triggerContext,
          hobbyId,
        },
      ];
      return {
        ...curr,
        ifThenProfiles: nextProfiles,
        ifThenPlan: syncLegacyIfThenPlan(nextProfiles, curr.ifThenPlan),
      };
    });
    inputEl.value = "";
    renderHobbies();
    showToast(t("savedToast", activeLang));
  });

  // Meme sync controls
  document.getElementById("meme-sync-toggle").addEventListener("change", async (e) => {
    appState = await updateState((curr) => ({
      ...curr,
      settings: {
        ...curr.settings,
        memeSync: { ...curr.settings.memeSync, enabled: e.target.checked },
      },
    }));
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("include-builtin-toggle").addEventListener("change", async (e) => {
    appState = await updateState((curr) => ({
      ...curr,
      settings: {
        ...curr.settings,
        memeSync: { ...curr.settings.memeSync, includeBuiltin: e.target.checked },
      },
    }));
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("meme-interval-select").addEventListener("change", async (e) => {
    appState = await updateState((curr) => ({
      ...curr,
      settings: {
        ...curr.settings,
        memeSync: { ...curr.settings.memeSync, autoSyncHours: Number(e.target.value) },
      },
    }));
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("sync-memes-btn").addEventListener("click", async () => {
    const btn = document.getElementById("sync-memes-btn");
    btn.disabled = true;
    btn.textContent = t("syncing", activeLang);
    await sendRuntimeMessage({ type: "SYNC_MEMES_NOW" });
    appCache = await getCache();
    btn.disabled = false;
    btn.textContent = t("syncMemesNow", activeLang);
    renderMemesTab();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("add-meme-source-btn").addEventListener("click", async () => {
    const nameEl = document.getElementById("new-meme-source-name");
    const urlEl = document.getElementById("new-meme-source-url");
    const url = urlEl.value.trim();
    if (!isValidHttpsUrl(url)) {
      showToast("Please enter a valid https:// URL.");
      return;
    }
    const name = nameEl.value.trim() || new URL(url).hostname;
    appState = await updateState((curr) => ({
      ...curr,
      settings: {
        ...curr.settings,
        memeSync: {
          ...curr.settings.memeSync,
          sources: [
            ...curr.settings.memeSync.sources,
            {
              id: `custom_meme_src_${Date.now()}`,
              name,
              type: "json-pack",
              url,
              enabled: true,
              builtIn: false,
            },
          ],
        },
      },
    }));
    nameEl.value = "";
    urlEl.value = "";
    renderMemesTab();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("custom-meme-file").addEventListener("change", async (e) => {
    const file = e.target.files?.[0];
    if (!file) {
      pendingCustomImageDataUrl = null;
      document.getElementById("custom-meme-file-name").textContent = "";
      return;
    }
    try {
      pendingCustomImageDataUrl = await compressImageFile(file);
      document.getElementById("custom-meme-file-name").textContent = file.name;
    } catch {
      pendingCustomImageDataUrl = null;
      showToast("Could not load image.");
    }
  });

  document.getElementById("add-custom-meme-btn").addEventListener("click", async () => {
    const headlineEl = document.getElementById("custom-meme-headline");
    const punchEl = document.getElementById("custom-meme-punchline");
    const headline = headlineEl.value.trim();
    if (!headline) return;

    appState = await updateState((curr) => ({
      ...curr,
      customMemes: [
        ...(curr.customMemes || []),
        {
          id: `cm_${Date.now()}`,
          headline,
          punchline: punchEl.value.trim(),
          imageDataUrl: pendingCustomImageDataUrl,
        },
      ],
    }));

    headlineEl.value = "";
    punchEl.value = "";
    pendingCustomImageDataUrl = null;
    document.getElementById("custom-meme-file").value = "";
    document.getElementById("custom-meme-file-name").textContent = "";
    renderMemesTab();
    showToast(t("savedToast", activeLang));
  });

  // Blocklist sync controls
  document.getElementById("blocklist-sync-toggle").addEventListener("change", async (e) => {
    appState = await updateState((curr) => ({
      ...curr,
      settings: {
        ...curr.settings,
        blocklistSync: { ...curr.settings.blocklistSync, enabled: e.target.checked },
      },
    }));
    await syncBackgroundRules();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("blocklist-interval-select").addEventListener("change", async (e) => {
    appState = await updateState((curr) => ({
      ...curr,
      settings: {
        ...curr.settings,
        blocklistSync: {
          ...curr.settings.blocklistSync,
          autoSyncHours: Number(e.target.value),
        },
      },
    }));
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("sync-blocklists-btn").addEventListener("click", async () => {
    const btn = document.getElementById("sync-blocklists-btn");
    btn.disabled = true;
    btn.textContent = t("syncing", activeLang);
    await sendRuntimeMessage({ type: "SYNC_BLOCKLISTS_NOW" });
    appCache = await getCache();
    btn.disabled = false;
    btn.textContent = t("syncListsNow", activeLang);
    renderProtection();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("add-blocklist-btn").addEventListener("click", async () => {
    const nameEl = document.getElementById("new-blocklist-name");
    const urlEl = document.getElementById("new-blocklist-url");
    const url = urlEl.value.trim();
    if (!isValidHttpsUrl(url)) {
      showToast("Please enter a valid https:// URL.");
      return;
    }
    const name = nameEl.value.trim() || new URL(url).hostname;
    appState = await updateState((curr) => ({
      ...curr,
      settings: {
        ...curr.settings,
        blocklistSync: {
          ...curr.settings.blocklistSync,
          sources: [
            ...curr.settings.blocklistSync.sources,
            {
              id: `custom_bl_src_${Date.now()}`,
              name,
              url,
              enabled: true,
              builtIn: false,
            },
          ],
        },
      },
    }));
    nameEl.value = "";
    urlEl.value = "";
    renderProtection();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("default-list-toggle").addEventListener("change", async (e) => {
    appState = await updateState((curr) => ({
      ...curr,
      settings: { ...curr.settings, defaultBlocklistEnabled: e.target.checked },
    }));
    await syncBackgroundRules();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("add-domain-btn").addEventListener("click", async () => {
    const input = document.getElementById("domain-input");
    const errEl = document.getElementById("domain-error");
    const normalized = normalizeDomain(input.value);
    if (!normalized) {
      errEl.textContent = "Please enter a valid domain (e.g., example.com).";
      return;
    }
    errEl.textContent = "";
    if (!appState.settings.customDomains.includes(normalized)) {
      appState = await updateState((curr) => ({
        ...curr,
        settings: {
          ...curr.settings,
          customDomains: [...curr.settings.customDomains, normalized],
        },
      }));
      await syncBackgroundRules();
    }
    input.value = "";
    renderProtection();
    showToast(t("savedToast", activeLang));
  });

  const saveStrict = async () => {
    const enabled = document.getElementById("strict-toggle").checked;
    const startHour = Number(document.getElementById("strict-start").value);
    const endHour = Number(document.getElementById("strict-end").value);
    appState = await updateState((curr) => ({
      ...curr,
      settings: {
        ...curr.settings,
        strictWindow: { enabled, startHour, endHour },
      },
    }));
    await syncBackgroundRules();
    renderProtection();
    showToast(t("savedToast", activeLang));
  };
  document.getElementById("strict-toggle").addEventListener("change", saveStrict);
  document.getElementById("strict-start").addEventListener("change", saveStrict);
  document.getElementById("strict-end").addEventListener("change", saveStrict);

  const startBtn = document.getElementById("start-countdown-btn");
  const confirmBtn = document.getElementById("confirm-pause-btn");
  const reasonEl = document.getElementById("pause-reason");

  startBtn.addEventListener("click", () => {
    if (countdownTimer) return;
    if (reasonEl.value.trim().length < 8) {
      reasonEl.focus();
      showToast("Write a brief reason first (at least 8 chars).");
      return;
    }
    let left = appState.settings.pauseCooldownSeconds || 15;
    countdownReady = false;
    startBtn.disabled = true;
    startBtn.textContent = `${left}s...`;

    countdownTimer = setInterval(() => {
      left -= 1;
      if (left <= 0) {
        clearInterval(countdownTimer);
        countdownTimer = null;
        countdownReady = true;
        startBtn.disabled = false;
        startBtn.textContent = t("startCountdownBtn", activeLang);
        confirmBtn.classList.remove("hidden");
      } else {
        startBtn.textContent = `${left}s...`;
      }
    }, 1000);
  });

  confirmBtn.addEventListener("click", async () => {
    if (!countdownReady) return;
    const reason = reasonEl.value.trim();
    const res = await sendRuntimeMessage({
      type: "PAUSE_PROTECTION",
      durationMinutes: appState.settings.pauseDurationMinutes || 15,
      reason,
    });
    if (res && !res.ok) {
      showToast(res.error || "Could not pause");
      return;
    }
    countdownReady = false;
    confirmBtn.classList.add("hidden");
    reasonEl.value = "";
    appState = await getState();
    renderProtection();
  });

  document.getElementById("dash-resume-btn").addEventListener("click", async () => {
    await sendRuntimeMessage({ type: "RESUME_PROTECTION" });
    appState = await getState();
    renderProtection();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("export-btn").addEventListener("click", () => {
    const blob = new Blob([JSON.stringify(appState, null, 2)], {
      type: "application/json",
    });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `acennn-backup-${toDateKey(new Date())}.json`;
    a.click();
    URL.revokeObjectURL(url);
  });

  document.getElementById("import-input").addEventListener("change", async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const text = await file.text();
      const parsed = JSON.parse(text);
      const check = validateImportPayload(parsed);
      if (!check.valid) {
        showToast(check.error);
        return;
      }
      appState = await saveState(check.data);
      await syncBackgroundRules();
      renderTexts();
      showToast(t("savedToast", activeLang));
    } catch {
      showToast("Invalid JSON file.");
    }
    e.target.value = "";
  });

  document.getElementById("reopen-onboard-btn").addEventListener("click", () => {
    window.location.href = "onboarding.html";
  });

  document.getElementById("reset-btn").addEventListener("click", async () => {
    if (!window.confirm(t("resetConfirm", activeLang))) return;
    appState = await saveState(createDefaultState(activeLang));
    await syncBackgroundRules();
    renderTexts();
    showToast(t("savedToast", activeLang));
  });

  document.getElementById("theme-toggle-btn").addEventListener("click", async () => {
    activeTheme = applyTheme(activeTheme === "dark" ? "light" : "dark");
    appState = await updateState((curr) => ({ ...curr, theme: activeTheme }));
    renderTexts();
  });

  document.querySelectorAll(".lang-toggle button").forEach((btn) => {
    btn.addEventListener("click", async () => {
      activeLang = btn.dataset.lang;
      appState = await updateState((curr) => ({ ...curr, language: activeLang }));
      renderTexts();
    });
  });
}

init();
