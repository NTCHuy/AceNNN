import {
  extApi,
  getDynamicRuleLimit,
  hasRequiredHostPermissions,
} from "./lib/browser-api.js";
import { getState, updateState, getCache, updateCache } from "./lib/storage.js";
import {
  buildCustomBlockRules,
  buildChunkedBlockRules,
  isInStrictWindow,
  isPauseActive,
} from "./lib/rules-helper.js";
import { syncAllBlocklistSources } from "./lib/blocklist-sources.js";
import { syncAllMemeSources } from "./lib/meme-sources.js";

const DEFAULT_RULESET_ID = "default_blocklist";
const RESUME_ALARM = "acennn_resume_protection";
const STRICT_CHECK_ALARM = "acennn_strict_window_check";
const AUTO_SYNC_ALARM = "acennn_auto_sync";

let blocklistSyncPromise = null;
let memeSyncPromise = null;

async function ensureAlarms() {
  if (!extApi?.alarms) return;

  const strictExisting = await extApi.alarms.get(STRICT_CHECK_ALARM);
  if (!strictExisting) {
    extApi.alarms.create(STRICT_CHECK_ALARM, { periodInMinutes: 1 });
  }

  const syncExisting = await extApi.alarms.get(AUTO_SYNC_ALARM);
  if (!syncExisting) {
    extApi.alarms.create(AUTO_SYNC_ALARM, {
      delayInMinutes: 1,
      periodInMinutes: 60,
    });
  }
}

export async function syncBlockingRules() {
  let state = await getState();
  const cache = await getCache();
  const now = new Date();
  const nowMs = now.getTime();
  const strictActive = isInStrictWindow(state.settings.strictWindow, now);
  let paused = isPauseActive(state.protection.pausedUntil, nowMs);

  // If pause expired or strict window started, automatically restore protection.
  if ((state.protection.pausedUntil && !paused) || (paused && strictActive)) {
    state = await updateState((curr) => ({
      ...curr,
      protection: {
        ...curr.protection,
        pausedUntil: null,
      },
    }));
    await extApi.alarms.clear(RESUME_ALARM);
    paused = false;
  }

  const shouldEnableDefault =
    !paused && Boolean(state.settings.defaultBlocklistEnabled);
  await extApi.declarativeNetRequest.updateEnabledRulesets({
    enableRulesetIds: shouldEnableDefault ? [DEFAULT_RULESET_ID] : [],
    disableRulesetIds: shouldEnableDefault ? [] : [DEFAULT_RULESET_ID],
  });

  const existingDynamic = await extApi.declarativeNetRequest.getDynamicRules();
  const removeRuleIds = existingDynamic.map((r) => r.id);

  let customRules = [];
  let syncedRules = [];

  if (!paused) {
    const customDomains = state.settings.customDomains || [];
    customRules = buildCustomBlockRules(customDomains);

    if (state.settings.blocklistSync?.enabled) {
      const maxDynamic = getDynamicRuleLimit();
      // Reserve headroom for custom rules (up to 500) + safety buffer
      const syncedBudget = Math.min(2000, Math.max(100, maxDynamic - 600));
      const customSet = new Set(customDomains);
      syncedRules = buildChunkedBlockRules(cache.blocklist?.domains || [], {
        maxRules: syncedBudget,
        excludeSet: customSet,
      });
    }
  }

  const addRules = [...customRules, ...syncedRules];
  try {
    await extApi.declarativeNetRequest.updateDynamicRules({
      removeRuleIds,
      addRules,
    });
  } catch (err) {
    // Graceful degradation if a browser enforces a tighter dynamic rule cap
    const halfSynced = syncedRules.slice(0, Math.floor(syncedRules.length / 2));
    await extApi.declarativeNetRequest.updateDynamicRules({
      removeRuleIds,
      addRules: [...customRules, ...halfSynced],
    });
    console.warn("AceNNN DNR rule quota fallback applied:", err?.message);
  }

  const hasHostPermission = await hasRequiredHostPermissions();

  // Update toolbar badge
  if (!hasHostPermission) {
    await extApi.action.setBadgeText({ text: "!" });
    await extApi.action.setBadgeBackgroundColor({ color: "#E11D48" });
  } else if (paused) {
    await extApi.action.setBadgeText({ text: "II" });
    await extApi.action.setBadgeBackgroundColor({ color: "#D97706" });
  } else if (strictActive) {
    await extApi.action.setBadgeText({ text: "S" });
    await extApi.action.setBadgeBackgroundColor({ color: "#0D9488" });
  } else {
    await extApi.action.setBadgeText({ text: "" });
  }

  return {
    paused,
    pausedUntil: state.protection.pausedUntil,
    strictActive,
    hasHostPermission,
    defaultBlocklistEnabled: Boolean(state.settings.defaultBlocklistEnabled),
    customDomainCount: (state.settings.customDomains || []).length,
    syncedDomainCount: cache.blocklist?.totalCount || 0,
    syncedRuleCount: syncedRules.length,
    lastBlocklistSync: cache.blocklist?.syncedAt || null,
    cachedMemeCount: (cache.memes?.items || []).length,
    lastMemeSync: cache.memes?.syncedAt || null,
  };
}

export async function runBlocklistSync() {
  if (blocklistSyncPromise) return blocklistSyncPromise;

  blocklistSyncPromise = (async () => {
    const state = await getState();
    if (!state.settings.blocklistSync?.enabled) {
      await syncBlockingRules();
      return { skipped: true };
    }
    const prevCache = await getCache();
    const nextBlocklist = await syncAllBlocklistSources(
      state.settings.blocklistSync.sources || [],
      {
        previousCache: prevCache.blocklist,
        maxTotalDomains: state.settings.blocklistSync.maxDomains || 50000,
      }
    );

    await updateCache((curr) => ({
      ...curr,
      blocklist: nextBlocklist,
    }));

    const status = await syncBlockingRules();
    return { skipped: false, blocklist: nextBlocklist, status };
  })().finally(() => {
    blocklistSyncPromise = null;
  });

  return blocklistSyncPromise;
}

export async function runMemeSync() {
  if (memeSyncPromise) return memeSyncPromise;

  memeSyncPromise = (async () => {
    const state = await getState();
    if (!state.settings.memeSync?.enabled) {
      return { skipped: true };
    }
    const prevCache = await getCache();
    const nextMemes = await syncAllMemeSources(
      state.settings.memeSync.sources || [],
      {
        previousCache: prevCache.memes,
        maxItems: 60,
      }
    );

    await updateCache((curr) => ({
      ...curr,
      memes: nextMemes,
    }));

    return { skipped: false, memes: nextMemes };
  })().finally(() => {
    memeSyncPromise = null;
  });

  return memeSyncPromise;
}

async function runDueAutoSyncs() {
  const state = await getState();
  const cache = await getCache();
  const nowMs = Date.now();

  const blockIntervalMs =
    Math.max(1, Number(state.settings.blocklistSync?.autoSyncHours || 24)) * 3600_000;
  const lastBlockMs = cache.blocklist?.syncedAt
    ? Date.parse(cache.blocklist.syncedAt)
    : 0;

  if (state.settings.blocklistSync?.enabled && nowMs - lastBlockMs >= blockIntervalMs) {
    await runBlocklistSync();
  }

  const memeIntervalMs =
    Math.max(1, Number(state.settings.memeSync?.autoSyncHours || 24)) * 3600_000;
  const lastMemeMs = cache.memes?.syncedAt ? Date.parse(cache.memes.syncedAt) : 0;

  if (state.settings.memeSync?.enabled && nowMs - lastMemeMs >= memeIntervalMs) {
    await runMemeSync();
  }
}

extApi.runtime.onInstalled.addListener(async (details) => {
  await getState();
  await getCache();
  await ensureAlarms();
  await syncBlockingRules();

  // Trigger initial background syncs without blocking onboarding tab opening
  runBlocklistSync().catch(() => {});
  runMemeSync().catch(() => {});

  if (details.reason === "install") {
    extApi.tabs.create({ url: extApi.runtime.getURL("pages/onboarding.html") });
  }
});

extApi.runtime.onStartup.addListener(async () => {
  await ensureAlarms();
  await syncBlockingRules();
  runDueAutoSyncs().catch(() => {});
});

if (extApi.permissions?.onAdded) {
  extApi.permissions.onAdded.addListener(async () => {
    await syncBlockingRules();
    runDueAutoSyncs().catch(() => {});
  });
}

extApi.alarms.onAlarm.addListener(async (alarm) => {
  if (alarm.name === RESUME_ALARM) {
    await updateState((curr) => ({
      ...curr,
      protection: {
        ...curr.protection,
        pausedUntil: null,
      },
    }));
    await syncBlockingRules();
  } else if (alarm.name === STRICT_CHECK_ALARM) {
    await syncBlockingRules();
  } else if (alarm.name === AUTO_SYNC_ALARM) {
    await runDueAutoSyncs();
  }
});

extApi.runtime.onMessage.addListener((message, _sender, sendResponse) => {
  (async () => {
    if (!message || !message.type) {
      sendResponse({ ok: false, error: "Unknown message" });
      return;
    }

    if (message.type === "SYNC_RULES" || message.type === "GET_PROTECTION_STATUS") {
      const status = await syncBlockingRules();
      sendResponse({ ok: true, status });
      return;
    }

    if (message.type === "SYNC_BLOCKLISTS_NOW") {
      const result = await runBlocklistSync();
      sendResponse({ ok: true, ...result });
      return;
    }

    if (message.type === "SYNC_MEMES_NOW") {
      const result = await runMemeSync();
      sendResponse({ ok: true, ...result });
      return;
    }

    if (message.type === "CLOSE_CURRENT_TAB") {
      const tabId = _sender?.tab?.id;
      if (tabId != null && extApi?.tabs?.remove) {
        await extApi.tabs.remove(tabId);
        sendResponse({ ok: true });
        return;
      }
      sendResponse({ ok: false, error: "NO_SENDER_TAB" });
      return;
    }

    if (message.type === "PAUSE_PROTECTION") {
      const state = await getState();
      if (isInStrictWindow(state.settings.strictWindow, new Date())) {
        sendResponse({ ok: false, error: "STRICT_WINDOW_ACTIVE" });
        return;
      }
      const durationMin = Math.max(
        1,
        Math.min(
          60,
          Number(message.durationMinutes || state.settings.pauseDurationMinutes || 15)
        )
      );
      const pausedUntil = Date.now() + durationMin * 60_000;
      await updateState((curr) => ({
        ...curr,
        protection: {
          pausedUntil,
          lastPauseReason: String(message.reason || "").slice(0, 200),
        },
      }));
      await extApi.alarms.create(RESUME_ALARM, { when: pausedUntil });
      const status = await syncBlockingRules();
      sendResponse({ ok: true, status });
      return;
    }

    if (message.type === "RESUME_PROTECTION") {
      await updateState((curr) => ({
        ...curr,
        protection: {
          ...curr.protection,
          pausedUntil: null,
        },
      }));
      await extApi.alarms.clear(RESUME_ALARM);
      const status = await syncBlockingRules();
      sendResponse({ ok: true, status });
      return;
    }

    sendResponse({ ok: false, error: "Unhandled message type" });
  })().catch((err) => {
    sendResponse({ ok: false, error: err?.message || "Unexpected error" });
  });

  return true;
});
