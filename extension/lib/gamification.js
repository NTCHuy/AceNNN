import { CUTE_ANIMAL_CARDS, RARE_SECRET_MEMES } from "./cute-animals.js";
import { PALETTES, SANCTUARY_STAGES } from "./sanctuary-art.js";

function toDateKey(date = new Date()) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

export const RANKS = [
  { level: 1, key: "ember", minXp: 0, name: { en: "Ember", vi: "Tia Lửa" } },
  { level: 2, key: "sprout", minXp: 120, name: { en: "Sprout", vi: "Mầm Xanh" } },
  { level: 3, key: "wave_rider", minXp: 300, name: { en: "Wave Rider", vi: "Người Lướt Sóng" } },
  { level: 4, key: "calm_blade", minXp: 600, name: { en: "Calm Blade", vi: "Tâm Tĩnh" } },
  { level: 5, key: "sanctuary_keeper", minXp: 1000, name: { en: "Sanctuary Keeper", vi: "Người Giữ Vườn" } },
  { level: 6, key: "zen_legend", minXp: 1600, name: { en: "Zen Legend", vi: "Huyền Thoại Tĩnh Tâm" } },
];

export const XP_RULES = {
  WAVE_CAUGHT: 15,
  LATE_NIGHT_CLUTCH: 15,
  BREATHE_DONE: 15,
  BLOCK_FIT_DONE: 25,
  BLOCK_FIT_LINE_BONUS: 10,
  TRIGGER_LABELED: 15,
  MICRO_ACTION_DONE: 60,
  DAILY_QUEST_BONUS: 50,
  DUPLICATE_SPARK_XP: 25,
};

export const REWARD_CATALOG = [
  ...CUTE_ANIMAL_CARDS.map((a) => ({
    id: a.id,
    kind: "animal",
    emoji: a.emoji,
    title: a.name,
    subtitle: a.headline,
  })),
  {
    id: "palette_sage_forest",
    kind: "palette",
    paletteId: "sage_forest",
    emoji: "🌿",
    title: PALETTES.sage_forest.name,
    subtitle: { en: "Calming emerald sanctuary & tiles", vi: "Bảng màu xanh xô thơm dịu mắt" },
  },
  {
    id: "palette_amber_lantern",
    kind: "palette",
    paletteId: "amber_lantern",
    emoji: "🏮",
    title: PALETTES.amber_lantern.name,
    subtitle: { en: "Warm dusk lantern sanctuary & tiles", vi: "Bảng màu đèn lồng hổ phách ấm áp" },
  },
  {
    id: "palette_midnight_aurora",
    kind: "palette",
    paletteId: "midnight_aurora",
    emoji: "🌌",
    title: PALETTES.midnight_aurora.name,
    subtitle: { en: "Cool night aurora sanctuary & tiles", vi: "Bảng màu cực quang đêm sâu lắng" },
  },
  {
    id: "palette_sakura_dusk",
    kind: "palette",
    paletteId: "sakura_dusk",
    emoji: "🌸",
    title: PALETTES.sakura_dusk.name,
    subtitle: { en: "Gentle blossom dusk sanctuary & tiles", vi: "Bảng màu hoàng hôn anh đào" },
  },
  ...RARE_SECRET_MEMES.map((m) => ({
    id: m.id,
    kind: "rare_meme",
    emoji: m.emoji,
    title: m.headline,
    subtitle: m.tag,
  })),
  {
    id: "badge_wave_catcher",
    kind: "badge",
    emoji: "🌊",
    title: { en: "Wave Catcher", vi: "Bắt Sóng Kịp Thời" },
    subtitle: { en: "Interrupted autopilot before reacting.", vi: "Đã ngắt chế độ vô thức kịp lúc." },
  },
  {
    id: "badge_brain_hacker",
    kind: "badge",
    emoji: "🧩",
    title: { en: "Visuospatial Hacker", vi: "Bẻ Khoá Trí Nhớ" },
    subtitle: { en: "Outsmarted craving imagery via Block-Fit.", vi: "Vượt qua cơn thèm bằng Block-Fit." },
  },
  {
    id: "badge_night_owl_shield",
    kind: "badge",
    emoji: "🦉",
    title: { en: "Night Owl Shield", vi: "Khiên Canh Đêm" },
    subtitle: { en: "Stayed grounded during late hours.", vi: "Giữ vững tay lái vào giờ khuya." },
  },
  {
    id: "badge_zen_architect",
    kind: "badge",
    emoji: "🏯",
    title: { en: "Zen Architect", vi: "Kiến Trúc Sư Tĩnh Tâm" },
    subtitle: { en: "Completed a full 4-step science reset.", vi: "Hoàn thành trọn vẹn chu trình 4 bước." },
  },
];

export function createDefaultGamification(dateKey = toDateKey()) {
  return {
    xp: 0,
    completedRescues: 0,
    blockFitClears: 0,
    blockFitBestScore: 0,
    unlockedRewards: ["palette_sage_forest"],
    activePalette: "sage_forest",
    soundEnabled: true,
    blockFitTutorialSeen: false,
    dailyQuests: {
      dateKey,
      caughtWave: false,
      clearedBlocks: false,
      completedRescue: false,
      claimedBonus: false,
    },
  };
}

export function normalizeGamification(raw, fallbackDateKey = toDateKey()) {
  const def = createDefaultGamification(fallbackDateKey);
  if (!raw || typeof raw !== "object") return def;
  const unlocked = Array.isArray(raw.unlockedRewards) ? [...new Set(raw.unlockedRewards)] : [];
  if (!unlocked.includes("palette_sage_forest")) unlocked.unshift("palette_sage_forest");
  const dq = raw.dailyQuests && typeof raw.dailyQuests === "object" ? raw.dailyQuests : {};
  const paletteId = PALETTES[raw.activePalette] ? raw.activePalette : "sage_forest";
  return {
    xp: Math.max(0, Number(raw.xp) || 0),
    completedRescues: Math.max(0, Number(raw.completedRescues) || 0),
    blockFitClears: Math.max(0, Number(raw.blockFitClears) || 0),
    blockFitBestScore: Math.max(0, Number(raw.blockFitBestScore) || 0),
    unlockedRewards: unlocked,
    activePalette: paletteId,
    soundEnabled: raw.soundEnabled === undefined ? true : Boolean(raw.soundEnabled),
    blockFitTutorialSeen: Boolean(raw.blockFitTutorialSeen),
    dailyQuests: {
      dateKey: typeof dq.dateKey === "string" && dq.dateKey ? dq.dateKey : fallbackDateKey,
      caughtWave: Boolean(dq.caughtWave),
      clearedBlocks: Boolean(dq.clearedBlocks),
      completedRescue: Boolean(dq.completedRescue),
      claimedBonus: Boolean(dq.claimedBonus),
    },
  };
}

export function getRankForXp(xp = 0) {
  const safeXp = Math.max(0, Number(xp) || 0);
  let current = RANKS[0];
  let next = RANKS[1];
  for (let i = 0; i < RANKS.length; i += 1) {
    if (safeXp >= RANKS[i].minXp) {
      current = RANKS[i];
      next = RANKS[i + 1] || null;
    }
  }
  const span = next ? Math.max(1, next.minXp - current.minXp) : 1;
  const progressPct = next
    ? Math.min(100, Math.round(((safeXp - current.minXp) / span) * 100))
    : 100;
  return {
    ...current,
    xp: safeXp,
    nextLevelXp: next ? next.minXp : null,
    progressPct,
  };
}

export function getSanctuaryStage(xp = 0) {
  const safeXp = Math.max(0, Number(xp) || 0);
  let current = SANCTUARY_STAGES[0];
  let next = SANCTUARY_STAGES[1];
  for (let i = 0; i < SANCTUARY_STAGES.length; i += 1) {
    if (safeXp >= SANCTUARY_STAGES[i].minXp) {
      current = SANCTUARY_STAGES[i];
      next = SANCTUARY_STAGES[i + 1] || null;
    }
  }
  return {
    stage: current.stage,
    totalStages: SANCTUARY_STAGES.length,
    name: current.name,
    nextStageXp: next ? next.minXp : null,
  };
}

export function isLateNightHour(hour) {
  const h = Number(hour);
  return h >= 22 || h < 6;
}

export function refreshDailyQuests(dailyQuests, todayKey = toDateKey()) {
  if (!dailyQuests || dailyQuests.dateKey !== todayKey) {
    return {
      dateKey: todayKey,
      caughtWave: false,
      clearedBlocks: false,
      completedRescue: false,
      claimedBonus: false,
    };
  }
  return { ...dailyQuests };
}

export function rollMysteryDrop(unlockedIds = [], rng = Math.random) {
  const owned = new Set(unlockedIds);
  const locked = REWARD_CATALOG.filter((item) => !owned.has(item.id));
  if (locked.length === 0) {
    const animals = REWARD_CATALOG.filter((item) => item.kind === "animal");
    const chosen = animals[Math.floor(rng() * animals.length) % animals.length];
    return { reward: chosen, isNew: false, bonusXp: XP_RULES.DUPLICATE_SPARK_XP };
  }
  // Ensure users see cute animals early by weighting animal/rare drops slightly higher if available
  const lockedAnimals = locked.filter((item) => item.kind === "animal");
  const pool = lockedAnimals.length > 0 && owned.size < 4 ? lockedAnimals : locked;
  const idx = Math.floor(rng() * pool.length) % pool.length;
  return { reward: pool[idx], isNew: true, bonusXp: 0 };
}

export function awardRescueXp(
  state,
  {
    amount = 0,
    questFlag = null,
    blockFitScore = 0,
    blockFitCleared = false,
    isRescueComplete = false,
    now = new Date(),
    rng = Math.random,
  } = {}
) {
  const todayKey = toDateKey(now);
  const prevGami = normalizeGamification(state.gamification, todayKey);
  const prevRank = getRankForXp(prevGami.xp);

  const quests = refreshDailyQuests(prevGami.dailyQuests, todayKey);
  if (questFlag === "caughtWave") quests.caughtWave = true;
  if (questFlag === "clearedBlocks") quests.clearedBlocks = true;
  if (questFlag === "completedRescue") quests.completedRescue = true;

  let xpGained = Math.max(0, Number(amount) || 0);
  let dailyBonusAwarded = false;
  if (
    quests.caughtWave &&
    quests.clearedBlocks &&
    quests.completedRescue &&
    !quests.claimedBonus
  ) {
    quests.claimedBonus = true;
    xpGained += XP_RULES.DAILY_QUEST_BONUS;
    dailyBonusAwarded = true;
  }

  let unlockedRewards = [...prevGami.unlockedRewards];
  let drop = null;
  if (isRescueComplete) {
    drop = rollMysteryDrop(unlockedRewards, rng);
    if (drop.isNew) {
      unlockedRewards.push(drop.reward.id);
    } else {
      xpGained += drop.bonusXp;
    }
  }

  const nextXp = prevGami.xp + xpGained;
  const newRank = getRankForXp(nextXp);

  const nextGami = {
    ...prevGami,
    xp: nextXp,
    completedRescues: prevGami.completedRescues + (isRescueComplete ? 1 : 0),
    blockFitClears: prevGami.blockFitClears + (blockFitCleared ? 1 : 0),
    blockFitBestScore: Math.max(prevGami.blockFitBestScore, Number(blockFitScore) || 0),
    unlockedRewards,
    dailyQuests: quests,
  };

  return {
    nextState: { ...state, gamification: nextGami },
    xpGained,
    dailyBonusAwarded,
    drop,
    rankedUp: newRank.level > prevRank.level,
    newRank,
  };
}

export function setActivePalette(state, paletteId) {
  const gami = normalizeGamification(state.gamification);
  const rewardId = `palette_${paletteId}`;
  if (!PALETTES[paletteId] || !gami.unlockedRewards.includes(rewardId)) {
    return state;
  }
  return {
    ...state,
    gamification: { ...gami, activePalette: paletteId },
  };
}

export function setSoundEnabled(state, enabled) {
  const gami = normalizeGamification(state.gamification);
  return {
    ...state,
    gamification: { ...gami, soundEnabled: Boolean(enabled) },
  };
}

export function setBlockFitTutorialSeen(state, seen = true) {
  const gami = normalizeGamification(state.gamification);
  return {
    ...state,
    gamification: { ...gami, blockFitTutorialSeen: Boolean(seen) },
  };
}
