import { detectDefaultLanguage } from "./i18n.js";
import { extApi } from "./browser-api.js";
import { DEFAULT_BLOCKLIST_SOURCES } from "./blocklist-sources.js";
import { DEFAULT_MEME_SOURCES } from "./meme-sources.js";
import { createDefaultGamification, normalizeGamification } from "./gamification.js";

export const STORAGE_KEY = "acennn_state_v1";
export const CACHE_STORAGE_KEY = "acennn_cache_v1";
const MAX_EVENTS = 1000;

export function toDateKey(date = new Date()) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

function clone(obj) {
  return JSON.parse(JSON.stringify(obj));
}

export function createDefaultState(lang = detectDefaultLanguage()) {
  const defaultContext =
    lang === "vi"
      ? "mình thấy thôi thúc lúc khuya khi ngồi bàn máy tính"
      : "I feel an urge late at night at my desk";
  const boredContext =
    lang === "vi"
      ? "mình lướt mạng trong vô thức vì chán"
      : "I catch myself doomscrolling out of boredom";
  return {
    version: "0.4.4",
    language: lang === "vi" ? "vi" : "en",
    theme: "auto",
    onboardingCompleted: false,
    hobbies: [
      {
        id: "hydration",
        emoji: "💧",
        name: lang === "vi" ? "Uống nước & Giãn cơ" : "Water & Stretch",
        microAction:
          lang === "vi"
            ? "Uống một cốc nước đầy và xoay vai thư giãn 5 vòng"
            : "Drink a full glass of water and roll your shoulders 5 times",
        completions: 0,
      },
      {
        id: "movement",
        emoji: "🏃",
        name: lang === "vi" ? "Vận động nhanh" : "Quick Movement",
        microAction:
          lang === "vi"
            ? "Làm 10 cái bật nhảy hoặc 5 cái chống đẩy ngay lúc này"
            : "Do 10 jumping jacks or 5 pushups right now",
        completions: 0,
      },
    ],
    ifThenPlan: {
      triggerContext: defaultContext,
      hobbyId: "hydration",
    },
    ifThenProfiles: [
      {
        id: "ifthen_default",
        triggerKey: "any",
        triggerContext: defaultContext,
        hobbyId: "hydration",
      },
      {
        id: "ifthen_bored",
        triggerKey: "bored",
        triggerContext: boredContext,
        hobbyId: "movement",
      },
    ],
    settings: {
      defaultBlocklistEnabled: true,
      customDomains: [],
      blocklistSync: {
        enabled: true,
        autoSyncHours: 24,
        maxDomains: 50000,
        sources: clone(DEFAULT_BLOCKLIST_SOURCES),
      },
      memeSync: {
        enabled: true,
        includeBuiltin: true,
        autoSyncHours: 24,
        sources: clone(DEFAULT_MEME_SOURCES),
      },
      strictWindow: {
        enabled: false,
        startHour: 22,
        endHour: 6,
      },
      pauseCooldownSeconds: 15,
      pauseDurationMinutes: 15,
    },
    customMemes: [],
    protection: {
      pausedUntil: null,
      lastPauseReason: "",
    },
    stats: {
      totalRedirects: 0,
      totalActionsDone: 0,
      totalUrgesSurfed: 0,
      activeDays: [],
    },
    gamification: createDefaultGamification(),
    events: [],
  };
}

export function createDefaultCache() {
  return {
    version: "0.1.0",
    blocklist: {
      domains: [],
      perSourceDomains: {},
      sourceStatuses: {},
      totalCount: 0,
      syncedAt: null,
    },
    memes: {
      items: [],
      perSourceItems: {},
      sourceStatuses: {},
      totalCount: 0,
      syncedAt: null,
    },
  };
}

function appendEvent(state, event) {
  const events = Array.isArray(state.events) ? state.events.slice() : [];
  events.push(event);
  if (events.length > MAX_EVENTS) {
    events.splice(0, events.length - MAX_EVENTS);
  }
  state.events = events;
}

function markActiveDay(state, date) {
  const key = toDateKey(date);
  if (!state.stats.activeDays.includes(key)) {
    state.stats.activeDays.push(key);
  }
}

export function recordRedirect(state, now = new Date()) {
  const next = clone(state);
  next.stats.totalRedirects += 1;
  markActiveDay(next, now);
  appendEvent(next, {
    id: `ev_${now.getTime()}_${Math.random().toString(36).slice(2, 7)}`,
    timestamp: now.getTime(),
    dateKey: toDateKey(now),
    hour: now.getHours(),
    type: "redirect",
  });
  return next;
}

export function recordActionCompleted(state, hobbyId, now = new Date()) {
  const next = clone(state);
  next.stats.totalActionsDone += 1;
  markActiveDay(next, now);
  const hobby = next.hobbies.find((h) => h.id === hobbyId);
  if (hobby) {
    hobby.completions = (hobby.completions || 0) + 1;
  }
  appendEvent(next, {
    id: `ev_${now.getTime()}_${Math.random().toString(36).slice(2, 7)}`,
    timestamp: now.getTime(),
    dateKey: toDateKey(now),
    hour: now.getHours(),
    type: "action_done",
    hobbyId: hobbyId || null,
  });
  return next;
}

export function recordUrgeSurfed(state, now = new Date()) {
  const next = clone(state);
  next.stats.totalUrgesSurfed += 1;
  markActiveDay(next, now);
  appendEvent(next, {
    id: `ev_${now.getTime()}_${Math.random().toString(36).slice(2, 7)}`,
    timestamp: now.getTime(),
    dateKey: toDateKey(now),
    hour: now.getHours(),
    type: "urge_surfed",
  });
  return next;
}

export function recordTrigger(state, triggerKey, now = new Date()) {
  const next = clone(state);
  appendEvent(next, {
    id: `ev_${now.getTime()}_${Math.random().toString(36).slice(2, 7)}`,
    timestamp: now.getTime(),
    dateKey: toDateKey(now),
    hour: now.getHours(),
    type: "trigger_logged",
    trigger: triggerKey,
  });
  return next;
}

export function computeResilienceSummary(state, now = new Date()) {
  const todayKey = toDateKey(now);
  const events = Array.isArray(state.events) ? state.events : [];

  let todayWins = 0;
  const triggerCounts = {};
  const timeBuckets = { morning: 0, afternoon: 0, evening: 0, night: 0 };

  for (const ev of events) {
    if (ev.dateKey === todayKey && (ev.type === "action_done" || ev.type === "urge_surfed")) {
      todayWins += 1;
    }
    if (ev.type === "trigger_logged" && ev.trigger) {
      triggerCounts[ev.trigger] = (triggerCounts[ev.trigger] || 0) + 1;
    }
    if (ev.type === "redirect" || ev.type === "trigger_logged") {
      const h = Number(ev.hour);
      if (h >= 6 && h < 12) timeBuckets.morning += 1;
      else if (h >= 12 && h < 18) timeBuckets.afternoon += 1;
      else if (h >= 18 && h < 22) timeBuckets.evening += 1;
      else timeBuckets.night += 1;
    }
  }

  return {
    totalRedirects: state.stats?.totalRedirects || 0,
    totalActionsDone: state.stats?.totalActionsDone || 0,
    totalUrgesSurfed: state.stats?.totalUrgesSurfed || 0,
    activeResilientDays: Array.isArray(state.stats?.activeDays)
      ? state.stats.activeDays.length
      : 0,
    todayWins,
    triggerCounts,
    timeBuckets,
  };
}

export function normalizeIfThenProfiles(rawProfiles, fallbackPlan, hobbies = []) {
  const defaultHobbyId =
    fallbackPlan?.hobbyId ||
    (Array.isArray(hobbies) && hobbies[0]?.id) ||
    "hydration";

  if (Array.isArray(rawProfiles) && rawProfiles.length > 0) {
    const cleaned = rawProfiles
      .filter((p) => p && typeof p === "object")
      .map((p, idx) => ({
        id: typeof p.id === "string" && p.id ? p.id : `ifthen_${idx + 1}`,
        triggerKey:
          typeof p.triggerKey === "string" && p.triggerKey.trim()
            ? p.triggerKey.trim().toLowerCase()
            : "any",
        triggerContext: typeof p.triggerContext === "string" ? p.triggerContext : "",
        hobbyId:
          typeof p.hobbyId === "string" && p.hobbyId
            ? p.hobbyId
            : defaultHobbyId,
      }));
    if (cleaned.length > 0) return cleaned;
  }

  return [
    {
      id: "ifthen_default",
      triggerKey: "any",
      triggerContext:
        typeof fallbackPlan?.triggerContext === "string" ? fallbackPlan.triggerContext : "",
      hobbyId: defaultHobbyId,
    },
  ];
}

export function syncLegacyIfThenPlan(profiles, fallbackPlan) {
  const list = Array.isArray(profiles) ? profiles : [];
  const primary = list.find((p) => (p.triggerKey || "any") === "any") || list[0];
  if (!primary) {
    return {
      triggerContext: fallbackPlan?.triggerContext || "",
      hobbyId: fallbackPlan?.hobbyId || "hydration",
    };
  }
  return {
    triggerContext: primary.triggerContext || "",
    hobbyId: primary.hobbyId || fallbackPlan?.hobbyId || "hydration",
  };
}

export function resolveIfThenProfile(state, triggerKey = null) {
  const profiles = normalizeIfThenProfiles(
    state?.ifThenProfiles,
    state?.ifThenPlan,
    state?.hobbies
  );
  const key = String(triggerKey || "").trim().toLowerCase();
  if (key && key !== "any") {
    const matched = profiles.find((p) => (p.triggerKey || "any").toLowerCase() === key);
    if (matched) {
      return { profile: matched, matchedByReason: true };
    }
  }
  const fallbackAny =
    profiles.find((p) => !p.triggerKey || p.triggerKey.toLowerCase() === "any") ||
    profiles[0];
  return { profile: fallbackAny, matchedByReason: false };
}

export function mergeWithDefaults(partial) {
  const defaults = createDefaultState(partial?.language);
  if (!partial || typeof partial !== "object") return defaults;

  const hobbies = Array.isArray(partial.hobbies) ? partial.hobbies : defaults.hobbies;
  const hasExplicitProfiles = Array.isArray(partial.ifThenProfiles);
  const mergedPlan = {
    ...defaults.ifThenPlan,
    ...(partial.ifThenPlan || {}),
  };
  const ifThenProfiles = hasExplicitProfiles
    ? normalizeIfThenProfiles(partial.ifThenProfiles, mergedPlan, hobbies)
    : normalizeIfThenProfiles(null, mergedPlan, hobbies);
  const syncedPlan = syncLegacyIfThenPlan(ifThenProfiles, mergedPlan);

  return {
    ...defaults,
    ...partial,
    version: "0.4.4",
    theme:
      partial.theme === "light" || partial.theme === "dark" || partial.theme === "auto"
        ? partial.theme
        : defaults.theme,
    ifThenPlan: syncedPlan,
    ifThenProfiles,
    settings: {
      ...defaults.settings,
      ...(partial.settings || {}),
      blocklistSync: {
        ...defaults.settings.blocklistSync,
        ...(partial.settings?.blocklistSync || {}),
        sources: Array.isArray(partial.settings?.blocklistSync?.sources)
          ? partial.settings.blocklistSync.sources
          : defaults.settings.blocklistSync.sources,
      },
      memeSync: {
        ...defaults.settings.memeSync,
        ...(partial.settings?.memeSync || {}),
        sources: Array.isArray(partial.settings?.memeSync?.sources)
          ? partial.settings.memeSync.sources
          : defaults.settings.memeSync.sources,
      },
      strictWindow: {
        ...defaults.settings.strictWindow,
        ...(partial.settings?.strictWindow || {}),
      },
    },
    customMemes: Array.isArray(partial.customMemes) ? partial.customMemes : [],
    protection: {
      ...defaults.protection,
      ...(partial.protection || {}),
    },
    stats: {
      ...defaults.stats,
      ...(partial.stats || {}),
      activeDays: Array.isArray(partial.stats?.activeDays)
        ? partial.stats.activeDays
        : [],
    },
    gamification: normalizeGamification(partial.gamification),
    hobbies,
    events: Array.isArray(partial.events) ? partial.events.slice(-MAX_EVENTS) : [],
  };
}

export function mergeCacheWithDefaults(partial) {
  const defaults = createDefaultCache();
  if (!partial || typeof partial !== "object") return defaults;

  return {
    ...defaults,
    ...partial,
    blocklist: {
      ...defaults.blocklist,
      ...(partial.blocklist || {}),
      domains: Array.isArray(partial.blocklist?.domains)
        ? partial.blocklist.domains
        : [],
      perSourceDomains: partial.blocklist?.perSourceDomains || {},
      sourceStatuses: partial.blocklist?.sourceStatuses || {},
    },
    memes: {
      ...defaults.memes,
      ...(partial.memes || {}),
      items: Array.isArray(partial.memes?.items) ? partial.memes.items : [],
      perSourceItems: partial.memes?.perSourceItems || {},
      sourceStatuses: partial.memes?.sourceStatuses || {},
    },
  };
}

export function validateImportPayload(payload) {
  if (!payload || typeof payload !== "object") {
    return { valid: false, error: "Invalid JSON object." };
  }
  if (!Array.isArray(payload.hobbies)) {
    return { valid: false, error: "Backup is missing hobbies array." };
  }
  if (!payload.stats || typeof payload.stats !== "object") {
    return { valid: false, error: "Backup is missing stats object." };
  }
  return { valid: true, data: mergeWithDefaults(payload) };
}

export async function getState() {
  if (extApi?.storage?.local) {
    const result = await extApi.storage.local.get(STORAGE_KEY);
    if (!result[STORAGE_KEY]) {
      const fresh = createDefaultState();
      await extApi.storage.local.set({ [STORAGE_KEY]: fresh });
      return fresh;
    }
    return mergeWithDefaults(result[STORAGE_KEY]);
  }
  return createDefaultState();
}

export async function saveState(nextState) {
  const sanitized = mergeWithDefaults(nextState);
  if (extApi?.storage?.local) {
    await extApi.storage.local.set({ [STORAGE_KEY]: sanitized });
  }
  return sanitized;
}

export async function updateState(updater) {
  const current = await getState();
  const next = await updater(current);
  return saveState(next);
}

export async function getCache() {
  if (extApi?.storage?.local) {
    const result = await extApi.storage.local.get(CACHE_STORAGE_KEY);
    if (!result[CACHE_STORAGE_KEY]) {
      const fresh = createDefaultCache();
      await extApi.storage.local.set({ [CACHE_STORAGE_KEY]: fresh });
      return fresh;
    }
    return mergeCacheWithDefaults(result[CACHE_STORAGE_KEY]);
  }
  return createDefaultCache();
}

export async function saveCache(nextCache) {
  const sanitized = mergeCacheWithDefaults(nextCache);
  if (extApi?.storage?.local) {
    await extApi.storage.local.set({ [CACHE_STORAGE_KEY]: sanitized });
  }
  return sanitized;
}

export async function updateCache(updater) {
  const current = await getCache();
  const next = await updater(current);
  return saveCache(next);
}
