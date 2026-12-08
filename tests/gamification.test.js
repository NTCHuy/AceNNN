import { describe, it } from "node:test";
import assert from "node:assert/strict";
import {
  REWARD_CATALOG,
  XP_RULES,
  createDefaultGamification,
  getRankForXp,
  getSanctuaryStage,
  isLateNightHour,
  rollMysteryDrop,
  awardRescueXp,
  setActivePalette,
  setBlockFitTutorialSeen,
} from "../extension/lib/gamification.js";
import { buildMemePool } from "../extension/lib/memes.js";
import { createDefaultState, validateImportPayload } from "../extension/lib/storage.js";

describe("gamification, anti-shame ranks & cute rewards", () => {
  it("never resets ranks or sanctuary stage and progresses monotonically", () => {
    assert.equal(getRankForXp(0).level, 1);
    assert.equal(getRankForXp(150).level, 2);
    assert.equal(getRankForXp(620).level, 4);
    assert.equal(getRankForXp(1800).level, 6);

    assert.equal(getSanctuaryStage(0).stage, 0);
    assert.equal(getSanctuaryStage(60).stage, 1);
    assert.equal(getSanctuaryStage(1400).stage, 6);
  });

  it("detects late-night clutch hours and awards daily quest bonus once per day", () => {
    assert.equal(isLateNightHour(23), true);
    assert.equal(isLateNightHour(3), true);
    assert.equal(isLateNightHour(14), false);

    let state = createDefaultState("en");
    const day = new Date("2026-12-07T23:15:00");

    state = awardRescueXp(state, { amount: XP_RULES.WAVE_CAUGHT, questFlag: "caughtWave", now: day }).nextState;
    state = awardRescueXp(state, { amount: XP_RULES.BLOCK_FIT_DONE, questFlag: "clearedBlocks", now: day }).nextState;
    const finalRes = awardRescueXp(state, {
      amount: XP_RULES.MICRO_ACTION_DONE,
      questFlag: "completedRescue",
      isRescueComplete: true,
      now: day,
      rng: () => 0,
    });

    assert.equal(finalRes.dailyBonusAwarded, true);
    assert.equal(
      finalRes.nextState.gamification.xp,
      XP_RULES.WAVE_CAUGHT + XP_RULES.BLOCK_FIT_DONE + XP_RULES.MICRO_ACTION_DONE + XP_RULES.DAILY_QUEST_BONUS
    );
    assert.equal(finalRes.drop.isNew, true);
    assert.equal(finalRes.drop.reward.kind, "animal");

    // Repeating same quests same day should not double-award daily bonus
    const second = awardRescueXp(finalRes.nextState, {
      amount: XP_RULES.WAVE_CAUGHT,
      questFlag: "caughtWave",
      now: day,
    });
    assert.equal(second.dailyBonusAwarded, false);
  });

  it("unlocks all 18 catalog items cleanly and adds unlocked rare memes & animals to meme pool", () => {
    assert.equal(REWARD_CATALOG.length, 18);
    let owned = createDefaultGamification().unlockedRewards;
    while (owned.length < REWARD_CATALOG.length) {
      const res = rollMysteryDrop(owned, () => 0);
      assert.equal(res.isNew, true);
      owned.push(res.reward.id);
    }
    const overflow = rollMysteryDrop(owned, () => 0);
    assert.equal(overflow.isNew, false);
    assert.equal(overflow.bonusXp, XP_RULES.DUPLICATE_SPARK_XP);

    const state = createDefaultState("en");
    state.gamification.unlockedRewards = ["palette_sage_forest", "animal_shiba", "rare_meme_monk_frog"];
    const pool = buildMemePool(state, null);
    assert.ok(pool.some((m) => m.id === "animal_shiba"));
    assert.ok(pool.some((m) => m.id === "rare_meme_monk_frog"));
  });

  it("keeps backward-compatible backup import with older v0.2 JSON without gamification", () => {
    const legacy = createDefaultState("vi");
    delete legacy.gamification;
    const res = validateImportPayload(legacy);
    assert.equal(res.valid, true);
    assert.equal(res.data.gamification.xp, 0);
    assert.equal(res.data.gamification.activePalette, "sage_forest");
    assert.equal(res.data.gamification.soundEnabled, true);

    const muted = createDefaultState("en");
    muted.gamification.soundEnabled = false;
    const preserved = validateImportPayload(muted);
    assert.equal(preserved.data.gamification.soundEnabled, false);

    const equipped = setActivePalette(res.data, "amber_lantern");
    assert.equal(equipped.gamification.activePalette, "sage_forest");

    assert.equal(res.data.gamification.blockFitTutorialSeen, false);
    assert.equal(XP_RULES.DEEP_SURF_DONE, undefined);
    const seen = setBlockFitTutorialSeen(res.data, true);
    assert.equal(seen.gamification.blockFitTutorialSeen, true);
  });
});
