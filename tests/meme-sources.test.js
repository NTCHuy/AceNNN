import { describe, it } from "node:test";
import assert from "node:assert/strict";
import {
  DEFAULT_MEME_SOURCES,
  cleanMemeTitle,
  isSafeImageUrl,
  parseMemeFeedPayload,
  syncAllMemeSources,
} from "../extension/lib/meme-sources.js";
import { MEMES, buildMemePool } from "../extension/lib/memes.js";
import { createDefaultState, createDefaultCache } from "../extension/lib/storage.js";

describe("isSafeImageUrl", () => {
  it("allows https image URLs and rejects http/html/javascript URLs", () => {
    assert.equal(isSafeImageUrl("https://i.redd.it/abc123.jpg"), true);
    assert.equal(isSafeImageUrl("https://cdn.test/meme.webp?w=600"), true);
    assert.equal(isSafeImageUrl("http://insecure.test/a.png"), false);
    assert.equal(isSafeImageUrl("https://site.test/page.html"), false);
    assert.equal(isSafeImageUrl("javascript:alert(1)"), false);
    assert.equal(isSafeImageUrl("data:image/png;base64,AAAA", false), false);
    assert.equal(isSafeImageUrl("data:image/png;base64,AAAA", true), true);
  });
});

describe("parseMemeFeedPayload", () => {
  it("parses meme-api payloads and strictly strips NSFW and spoiler items", () => {
    const payload = {
      memes: [
        {
          title: "Good cat",
          url: "https://i.redd.it/cat.png",
          nsfw: false,
          spoiler: false,
          subreddit: "wholesomememes",
          author: "alice",
          postLink: "https://redd.it/123",
        },
        {
          title: "Bad NSFW",
          url: "https://i.redd.it/bad.jpg",
          nsfw: true,
          spoiler: false,
        },
        {
          title: "Spoiler item",
          url: "https://i.redd.it/spoil.jpg",
          nsfw: false,
          spoiler: true,
        },
        {
          title: "Unsafe link",
          url: "http://example.com/pic.jpg",
          nsfw: false,
        },
      ],
    };

    const items = parseMemeFeedPayload(payload, "src1");
    assert.equal(items.length, 1);
    assert.equal(items[0].kind, "image");
    assert.equal(items[0].headline, "Good cat");
    assert.equal(items[0].tag, "r/wholesomememes");
  });

  it("supports open text-only JSON meme packs and cleans Reddit bracket tags", () => {
    assert.equal(cleanMemeTitle("[Image] [OC] Keep going!"), "Keep going!");
    const pack = [
      { id: "p1", headline: "[Text] Breathe and reset", punchline: "You got this", tag: "PACK" },
    ];
    const items = parseMemeFeedPayload(pack, "pack1");
    assert.equal(items.length, 1);
    assert.equal(items[0].kind, "text");
    assert.equal(items[0].headline, "Breathe and reset");
  });
});

describe("syncAllMemeSources & buildMemePool", () => {
  it("interleaves sources, preserves cache on failure, and merges into meme pool", async () => {
    assert.ok(DEFAULT_MEME_SOURCES.length >= 2);
    const sources = [
      { id: "m1", url: "https://ok.test/memes.json", enabled: true },
      { id: "m2", url: "https://down.test/memes.json", enabled: true },
    ];

    const mockFetch = async (url) => {
      if (url.includes("ok.test")) {
        return {
          ok: true,
          status: 200,
          json: async () => ({
            memes: [{ title: "Fresh win", url: "https://img.test/win.png", nsfw: false }],
          }),
        };
      }
      throw new Error("Offline");
    };

    const synced = await syncAllMemeSources(sources, {
      previousCache: {
        perSourceItems: {
          m2: [{ id: "old2", sourceId: "m2", kind: "text", headline: "Cached quote", tag: "OLD" }],
        },
      },
      fetchImpl: mockFetch,
    });

    assert.equal(synced.items.length, 2);
    assert.equal(synced.sourceStatuses.m1.ok, true);
    assert.equal(synced.sourceStatuses.m2.ok, false);

    const state = createDefaultState("en");
    state.customMemes.push({ id: "c1", headline: "My own reminder", punchline: "Drink water" });
    const cache = createDefaultCache();
    cache.memes = synced;

    const pool = buildMemePool(state, cache);
    assert.equal(pool.length, MEMES.length + 1 + 2);
  });
});
