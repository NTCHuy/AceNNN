export const DEFAULT_MEME_SOURCES = [
  {
    id: "meme-api-wholesome",
    name: "Wholesome Memes (Community)",
    type: "meme-api",
    url: "https://meme-api.com/gimme/wholesomememes/15",
    enabled: true,
    builtIn: true,
  },
  {
    id: "meme-api-motivated",
    name: "GetMotivated (Community)",
    type: "meme-api",
    url: "https://meme-api.com/gimme/GetMotivated/10",
    enabled: true,
    builtIn: true,
  },
  {
    id: "meme-api-cats",
    name: "Cats With Jobs (Community)",
    type: "meme-api",
    url: "https://meme-api.com/gimme/Catswithjobs/10",
    enabled: false,
    builtIn: true,
  },
];

const IMAGE_EXT_REGEX = /\.(?:jpe?g|png|webp|gif)$/i;
const SAFE_DATA_IMAGE_REGEX = /^data:image\/(?:png|jpeg|webp|gif);base64,[A-Za-z0-9+/=]+$/i;

export function isSafeImageUrl(url, allowDataUrl = false) {
  if (typeof url !== "string" || !url.trim()) return false;
  const trimmed = url.trim();

  if (allowDataUrl && SAFE_DATA_IMAGE_REGEX.test(trimmed)) {
    return true;
  }

  try {
    const parsed = new URL(trimmed);
    if (parsed.protocol !== "https:") return false;
    return IMAGE_EXT_REGEX.test(parsed.pathname);
  } catch {
    return false;
  }
}

export function cleanMemeTitle(raw) {
  if (typeof raw !== "string") return raw;
  return raw
    .replace(/^(?:\[(?:image|text|oc|meme|pic|photo|quote|video|gif)\]\s*)+/i, "")
    .trim();
}

export function parseMemeFeedPayload(payload, sourceId = "community") {
  if (!payload) return [];

  let rawItems = [];
  if (Array.isArray(payload)) {
    rawItems = payload;
  } else if (Array.isArray(payload.memes)) {
    rawItems = payload.memes;
  } else if (typeof payload === "object" && (payload.title || payload.headline)) {
    rawItems = [payload];
  }

  const normalized = [];
  const seenIds = new Set();

  for (let i = 0; i < rawItems.length; i += 1) {
    const item = rawItems[i];
    if (!item || typeof item !== "object") continue;

    // Strict SFW filter
    if (item.nsfw === true || item.spoiler === true) continue;

    const rawUrl = item.imageUrl || item.url || "";
    const hasImage = Boolean(rawUrl);
    if (hasImage && !isSafeImageUrl(rawUrl, false)) {
      continue;
    }

    const rawHeadline = item.headline || item.title || "";
    const headline =
      typeof rawHeadline === "string" ? cleanMemeTitle(rawHeadline) : rawHeadline;
    const hasHeadline =
      typeof headline === "string"
        ? headline.length > 0
        : Boolean(headline && (headline.en || headline.vi));

    if (!hasImage && !hasHeadline) continue;
    if (!hasHeadline) continue;

    const id = String(
      item.id || `${sourceId}_${i}_${String(rawUrl || headline).slice(-12)}`
    );
    if (seenIds.has(id)) continue;
    seenIds.add(id);

    const tag =
      item.tag ||
      (item.subreddit ? `r/${item.subreddit}` : "COMMUNITY");

    normalized.push({
      id,
      sourceId,
      kind: hasImage ? "image" : "text",
      tag,
      headline,
      punchline: item.punchline || (item.author ? `u/${item.author}` : ""),
      imageUrl: hasImage ? rawUrl.trim() : null,
      creditUrl:
        typeof item.postLink === "string" && item.postLink.startsWith("https://")
          ? item.postLink
          : null,
    });
  }

  return normalized;
}

async function fetchJsonWithTimeout(url, fetchImpl, timeoutMs = 15000) {
  const controller =
    typeof AbortController !== "undefined" ? new AbortController() : null;
  const timer =
    controller && typeof setTimeout === "function"
      ? setTimeout(() => controller.abort(), timeoutMs)
      : null;

  try {
    const res = await fetchImpl(
      url,
      controller ? { signal: controller.signal, cache: "no-store" } : { cache: "no-store" }
    );
    if (!res || !res.ok) {
      throw new Error(`HTTP ${res?.status ?? "error"}`);
    }
    return await res.json();
  } finally {
    if (timer) clearTimeout(timer);
  }
}

export async function fetchMemeSource(source, fetchImpl = globalThis.fetch) {
  if (!source?.url) {
    return { ok: false, items: [], count: 0, error: "Missing URL" };
  }
  if (typeof fetchImpl !== "function") {
    return { ok: false, items: [], count: 0, error: "Fetch unavailable" };
  }

  try {
    const payload = await fetchJsonWithTimeout(source.url, fetchImpl);
    const items = parseMemeFeedPayload(payload, source.id);
    if (items.length === 0) {
      throw new Error("No safe meme items found");
    }
    return {
      ok: true,
      items,
      count: items.length,
      error: null,
    };
  } catch (err) {
    return {
      ok: false,
      items: [],
      count: 0,
      error: err?.message || "Fetch failed",
    };
  }
}

export async function syncAllMemeSources(sources = [], options = {}) {
  const {
    previousCache = {},
    maxItems = 60,
    fetchImpl = globalThis.fetch,
  } = options;

  const prevPerSource = previousCache?.perSourceItems || {};
  const enabledSources = (sources || []).filter((s) => s && s.enabled !== false);

  const settled = await Promise.allSettled(
    enabledSources.map((src) => fetchMemeSource(src, fetchImpl))
  );

  const perSourceItems = {};
  const sourceStatuses = {};
  const nowIso = new Date().toISOString();

  for (let i = 0; i < enabledSources.length; i += 1) {
    const src = enabledSources[i];
    const outcome = settled[i];
    const res =
      outcome.status === "fulfilled"
        ? outcome.value
        : { ok: false, items: [], error: outcome.reason?.message || "Sync error" };

    if (res.ok) {
      perSourceItems[src.id] = res.items;
      sourceStatuses[src.id] = {
        ok: true,
        count: res.items.length,
        syncedAt: nowIso,
        error: null,
      };
    } else {
      const fallbackItems = Array.isArray(prevPerSource[src.id])
        ? prevPerSource[src.id]
        : [];
      perSourceItems[src.id] = fallbackItems;
      sourceStatuses[src.id] = {
        ok: false,
        count: fallbackItems.length,
        syncedAt: previousCache?.sourceStatuses?.[src.id]?.syncedAt || null,
        error: res.error || "Sync failed",
      };
    }
  }

  // Round-robin interleave across enabled sources up to maxItems
  const combined = [];
  const seen = new Set();
  const queues = enabledSources.map((s) => perSourceItems[s.id] || []);
  let idx = 0;
  let added = true;

  while (combined.length < maxItems && added) {
    added = false;
    for (const q of queues) {
      if (idx < q.length) {
        const item = q[idx];
        if (item && !seen.has(item.id)) {
          seen.add(item.id);
          combined.push(item);
          if (combined.length >= maxItems) break;
        }
        added = true;
      }
    }
    idx += 1;
  }

  return {
    items: combined,
    perSourceItems,
    sourceStatuses,
    totalCount: combined.length,
    syncedAt: nowIso,
  };
}
