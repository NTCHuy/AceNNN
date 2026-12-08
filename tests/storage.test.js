import { describe, it } from "node:test";
import assert from "node:assert/strict";
import {
  createDefaultState,
  recordRedirect,
  recordActionCompleted,
  recordUrgeSurfed,
  recordTrigger,
  computeResilienceSummary,
  validateImportPayload,
  normalizeIfThenProfiles,
  resolveIfThenProfile,
} from "../extension/lib/storage.js";
import { MEMES, pickRandomMeme } from "../extension/lib/memes.js";

describe("storage & resilience metrics", () => {
  it("tracks cumulative wins without resetting across days", () => {
    let state = createDefaultState("en");
    const day1Late = new Date("2026-12-05T23:15:00");
    const day2Morning = new Date("2026-12-06T08:30:00");

    state = recordRedirect(state, day1Late);
    state = recordTrigger(state, "bored", day1Late);
    state = recordActionCompleted(state, "hydration", day1Late);

    state = recordRedirect(state, day2Morning);
    state = recordUrgeSurfed(state, day2Morning);
    state = recordTrigger(state, "stressed", day2Morning);
    state = recordTrigger(state, "bored", day2Morning);

    const summary = computeResilienceSummary(state, day2Morning);
    assert.equal(summary.totalRedirects, 2);
    assert.equal(summary.totalActionsDone, 1);
    assert.equal(summary.totalUrgesSurfed, 1);
    assert.equal(summary.activeResilientDays, 2);
    assert.equal(summary.todayWins, 1);
    assert.equal(summary.triggerCounts.bored, 2);
    assert.equal(summary.triggerCounts.stressed, 1);
    assert.equal(summary.timeBuckets.night, 2);
    assert.equal(summary.timeBuckets.morning, 3);

    const hydration = state.hobbies.find((h) => h.id === "hydration");
    assert.equal(hydration.completions, 1);
  });

  it("validates backup import payloads safely", () => {
    const bad = validateImportPayload({ foo: "bar" });
    assert.equal(bad.valid, false);

    const good = validateImportPayload(createDefaultState("vi"));
    assert.equal(good.valid, true);
    assert.equal(good.data.language, "vi");
    assert.equal(good.data.theme, "auto");
    assert.ok(Array.isArray(good.data.ifThenProfiles) && good.data.ifThenProfiles.length >= 2);
  });

  it("resolves reason-matched If-Then profiles and migrates legacy single-plan backups", () => {
    const state = createDefaultState("en");
    const bored = resolveIfThenProfile(state, "bored");
    assert.equal(bored.matchedByReason, true);
    assert.equal(bored.profile.hobbyId, "movement");

    const stressed = resolveIfThenProfile(state, "stressed");
    assert.equal(stressed.matchedByReason, false);
    assert.equal(stressed.profile.triggerKey, "any");
    assert.equal(stressed.profile.hobbyId, "hydration");

    const legacy = createDefaultState("en");
    delete legacy.ifThenProfiles;
    const migrated = validateImportPayload(legacy);
    assert.equal(migrated.valid, true);
    assert.equal(normalizeIfThenProfiles(migrated.data.ifThenProfiles, migrated.data.ifThenPlan).length, 1);
    assert.equal(migrated.data.ifThenProfiles[0].triggerKey, "any");
  });
});

describe("meme deck", () => {
  it("has curated SVG memes and avoids immediate repeats when shuffling", () => {
    assert.ok(MEMES.length >= 6);
    for (const m of MEMES) {
      assert.ok(m.svg.includes("<svg"));
      assert.ok(m.headline.en && m.headline.vi);
    }
    const first = MEMES[0];
    const next = pickRandomMeme(first.id, () => 0);
    assert.notEqual(next.id, first.id);
  });
});
