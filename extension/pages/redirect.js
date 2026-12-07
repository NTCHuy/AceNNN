import { extApi, sendRuntimeMessage } from "../lib/browser-api.js";
import { el, createSvgImage } from "../lib/dom.js";
import {
  getState,
  getCache,
  updateState,
  recordRedirect,
  recordActionCompleted,
  recordTrigger,
  recordUrgeSurfed,
} from "../lib/storage.js";
import { MEMES, buildMemePool, pickRandomMeme } from "../lib/memes.js";
import { CUTE_ANIMAL_CARDS, RARE_SECRET_MEMES } from "../lib/cute-animals.js";
import { PALETTES, renderSanctuarySvg } from "../lib/sanctuary-art.js";
import {
  XP_RULES,
  getRankForXp,
  getSanctuaryStage,
  isLateNightHour,
  awardRescueXp,
  setSoundEnabled,
} from "../lib/gamification.js";
import {
  BOARD_SIZE,
  createBlockFitRound,
  rotateCells,
  canPlacePiece,
  placePiece,
  hasAnyValidPlacement,
} from "../lib/block-fit.js";
import {
  playBreathCue,
  playBlockSnap,
  playTapChime,
  playVictoryChord,
} from "../lib/sound.js";
import { TRIGGER_TAGS, HOBBY_PRESETS, IF_THEN_CONTEXTS } from "../lib/presets.js";
import { t, pickLocalized } from "../lib/i18n.js";
import { getEffectiveLang, resolvePageTheme, applyTheme } from "../lib/theme.js";

const params = new URLSearchParams(window.location.search);
const isPreview = params.get("preview") === "1";

let appState = null;
let appCache = null;
let activeLang = "en";
let activeTheme = "dark";
let memePool = MEMES;
let currentMeme = pickRandomMeme(null, Math.random, memePool);
let currentHobbyIndex = 0;
let currentStep = 1; // 1: Sigh, 2: Block-Fit, 3: Affect, 4: Action, 5: Victory
let loggedTriggerThisVisit = null;
let lastDropInfo = null;

// Step 1 Physiological Sigh state (18 seconds = 2 x 9s cycles)
let sighInterval = null;
let sighElapsed = 0;
let lastBreathCueKey = "";

// Step 2 Mini Block-Fit state (20 seconds max)
let bfRound = null;
let bfSelectedIndex = 0;
let bfHoverOrigin = null;
let bfTimerInterval = null;
let bfSecondsLeft = 20;

// Step 5 Optional 10-min Deep Surf state
let cooldownInterval = null;
let cooldownSecondsLeft = 600;
let mysteryRevealed = false;

function isSoundOn() {
  return Boolean(appState?.gamification?.soundEnabled);
}

function getPalette() {
  const id = appState?.gamification?.activePalette || "sage_forest";
  return PALETTES[id] || PALETTES.sage_forest;
}

function showWaveToast(message) {
  const bar = document.getElementById("wave-toast");
  if (!bar) return;
  bar.textContent = message;
  bar.classList.remove("hidden");
  clearTimeout(bar._hideTimer);
  bar._hideTimer = setTimeout(() => {
    bar.classList.add("hidden");
  }, 3400);
}

function localizeHobbyIfPreview(hobby) {
  if (!hobby || activeLang === appState?.language) return hobby;
  const preset = HOBBY_PRESETS.find((p) => p.id === hobby.id);
  if (!preset) return hobby;
  return {
    ...hobby,
    name: pickLocalized(preset.name, activeLang),
    microAction: pickLocalized(preset.microAction, activeLang),
  };
}

function getActiveHobby() {
  const list = appState?.hobbies || [];
  if (list.length === 0) {
    return {
      id: null,
      emoji: "💧",
      name: t("noHobbiesFallbackName", activeLang),
      microAction: t("noHobbiesFallbackAction", activeLang),
    };
  }
  return localizeHobbyIfPreview(list[currentHobbyIndex % list.length]);
}

function stopStepTimers() {
  if (sighInterval) {
    clearInterval(sighInterval);
    sighInterval = null;
  }
  if (bfTimerInterval) {
    clearInterval(bfTimerInterval);
    bfTimerInterval = null;
  }
}

function goToStep(nextStep) {
  stopStepTimers();
  currentStep = nextStep;
  for (let s = 1; s <= 5; s += 1) {
    document.getElementById(`step-${s}-view`)?.classList.toggle("hidden", s !== currentStep);
  }
  renderWaveProgress();
  if (currentStep === 1) startPhysiologicalSigh();
  if (currentStep === 2) startBlockFitRound();
  if (currentStep === 3) renderAffectGrid();
  if (currentStep === 4) renderHobby();
  if (currentStep === 5) renderVictoryScreen();
}

function renderWaveProgress() {
  const strip = document.getElementById("wave-progress-strip");
  if (!strip) return;
  const steps = [
    { num: 1, icon: "🌬️", key: "step1Name" },
    { num: 2, icon: "🧩", key: "step2Name" },
    { num: 3, icon: "💭", key: "step3Name" },
    { num: 4, icon: "⚡", key: "step4Name" },
  ];
  strip.replaceChildren(
    ...steps.map((s) => {
      const done = currentStep > s.num;
      const active = currentStep === s.num;
      return el(
        "div",
        { className: `wave-step-pill${done ? " done" : active ? " active" : ""}` },
        [
          el("span", { textContent: done ? "✓" : s.icon }),
          el("span", { className: "step-label", textContent: `${s.num}. ${t(s.key, activeLang)}` }),
        ]
      );
    })
  );
}

function renderMeme() {
  document.getElementById("meme-tag").textContent = pickLocalized(currentMeme.tag, activeLang);
  const artEl = document.getElementById("meme-svg");
  artEl.replaceChildren();

  if (currentMeme.kind === "image" && currentMeme.imageUrl) {
    const img = document.createElement("img");
    img.className = "meme-img";
    img.referrerPolicy = "no-referrer";
    img.alt = pickLocalized(currentMeme.headline, activeLang) || "AceNNN Meme";
    img.src = currentMeme.imageUrl;
    img.addEventListener("error", () => {
      currentMeme = pickRandomMeme(null, Math.random, MEMES);
      renderMeme();
    });
    artEl.appendChild(img);
  } else if (currentMeme.kind === "text") {
    const box = document.createElement("div");
    box.className = "meme-text-card";
    box.textContent = `✨ ${pickLocalized(currentMeme.headline, activeLang)}`;
    artEl.appendChild(box);
  } else {
    const alt = pickLocalized(currentMeme.headline, activeLang) || "AceNNN Meme";
    artEl.appendChild(createSvgImage(currentMeme.svg || MEMES[0].svg, alt, "meme-img"));
  }

  document.getElementById("meme-headline").textContent = pickLocalized(
    currentMeme.headline,
    activeLang
  );
  document.getElementById("meme-punchline").textContent = pickLocalized(
    currentMeme.punchline,
    activeLang
  );
}

/* STEP 1: Auto-Start 2x Physiological Sigh (18s) */
function updateSighVisual() {
  const secLeft = Math.max(0, 18 - sighElapsed);
  const cycle = Math.min(2, Math.floor(sighElapsed / 9) + 1);
  const cyclePos = sighElapsed % 9;
  const halo = document.getElementById("sigh-halo");
  const cueEl = document.getElementById("sigh-cue");
  const timerEl = document.getElementById("sigh-timer-text");
  const metaEl = document.getElementById("sigh-meta");

  timerEl.textContent = `${secLeft}s`;
  metaEl.textContent = t("sighCycleLabel", activeLang, {
    current: cycle,
    total: 2,
    sec: secLeft,
  });

  halo.classList.remove("inhale1", "inhale2", "exhale");
  let phase = "exhale";
  if (cyclePos < 3.0) {
    phase = "inhale1";
    halo.classList.add("inhale1");
    cueEl.textContent = t("sighInhale1", activeLang);
  } else if (cyclePos < 4.5) {
    phase = "inhale2";
    halo.classList.add("inhale2");
    cueEl.textContent = t("sighInhale2", activeLang);
  } else {
    phase = "exhale";
    halo.classList.add("exhale");
    cueEl.textContent = t("sighExhale", activeLang);
  }

  const cueKey = `${cycle}_${phase}`;
  if (cueKey !== lastBreathCueKey) {
    lastBreathCueKey = cueKey;
    playBreathCue(isSoundOn(), phase);
  }
}

function startPhysiologicalSigh() {
  stopStepTimers();
  sighElapsed = 0;
  lastBreathCueKey = "";
  const skipBtn = document.getElementById("skip-step-1-btn");
  skipBtn.classList.add("hidden");
  updateSighVisual();

  sighInterval = setInterval(async () => {
    sighElapsed += 0.5;
    if (sighElapsed >= 3.0) {
      skipBtn.classList.remove("hidden");
    }
    if (sighElapsed >= 18.0) {
      stopStepTimers();
      await finishSighStep(true);
      return;
    }
    updateSighVisual();
  }, 500);
}

async function finishSighStep(awardXp) {
  stopStepTimers();
  if (awardXp && !isPreview) {
    appState = await updateState((curr) => awardRescueXp(curr, { amount: XP_RULES.BREATHE_DONE }).nextState);
    showWaveToast(t("sighDoneBonus", activeLang));
    renderHud();
  }
  goToStep(2);
}

/* STEP 2: Visuospatial Mini Block-Fit (5x5) */
function startBlockFitRound() {
  stopStepTimers();
  bfRound = createBlockFitRound();
  bfSelectedIndex = 0;
  bfHoverOrigin = null;
  bfSecondsLeft = 20;
  renderBlockFit();

  bfTimerInterval = setInterval(async () => {
    bfSecondsLeft -= 1;
    renderBlockFitHeader();
    if (bfSecondsLeft <= 0) {
      await finishBlockFit(false);
    }
  }, 1000);
}

function renderBlockFitHeader() {
  if (!bfRound) return;
  const remaining = bfRound.pieces.filter((p) => !p.placed).length;
  document.getElementById("blockfit-timer-pill").textContent = t("blockFitPiecesLeft", activeLang, {
    count: remaining,
    sec: Math.max(0, bfSecondsLeft),
  });
  const pct = Math.max(0, Math.min(100, (bfSecondsLeft / 20) * 100));
  document.getElementById("blockfit-timer-fill").style.width = `${pct}%`;
  document.getElementById("blockfit-score-bar").textContent = t("blockFitScoreLabel", activeLang, {
    lines: bfRound.linesCleared,
    score: bfRound.score,
  });
}

function renderBlockFit() {
  if (!bfRound) return;
  const palette = getPalette();
  renderBlockFitHeader();

  const activePiece = bfRound.pieces[bfSelectedIndex];
  const previewCells = new Set();
  let previewValid = false;
  if (bfHoverOrigin && activePiece && !activePiece.placed) {
    previewValid = canPlacePiece(bfRound.board, activePiece.cells, bfHoverOrigin[0], bfHoverOrigin[1]);
    for (const [dr, dc] of activePiece.cells) {
      const r = bfHoverOrigin[0] + dr;
      const c = bfHoverOrigin[1] + dc;
      if (r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE) {
        previewCells.add(`${r},${c}`);
      }
    }
  }

  const gridEl = document.getElementById("blockfit-grid");
  gridEl.replaceChildren();
  for (let r = 0; r < BOARD_SIZE; r += 1) {
    for (let c = 0; c < BOARD_SIZE; c += 1) {
      const val = bfRound.board[r][c];
      const key = `${r},${c}`;
      const isPreviewCell = previewCells.has(key);
      const cellBtn = el("button", {
        type: "button",
        className:
          "bf-cell" +
          (val !== -1 ? " filled" : "") +
          (isPreviewCell ? (previewValid ? " preview-valid" : " preview-invalid") : ""),
        style: val !== -1 ? { background: palette.tiles[val % palette.tiles.length] } : {},
      });
      cellBtn.addEventListener("mouseenter", () => {
        bfHoverOrigin = [r, c];
        renderBlockFit();
      });
      cellBtn.addEventListener("click", () => handlePlaceAt(r, c));
      gridEl.appendChild(cellBtn);
    }
  }

  const trayEl = document.getElementById("blockfit-tray");
  trayEl.replaceChildren();
  bfRound.pieces.forEach((piece, idx) => {
    const maxR = Math.max(...piece.cells.map(([r]) => r));
    const maxC = Math.max(...piece.cells.map(([, c]) => c));
    const filledSet = new Set(piece.cells.map(([r, c]) => `${r},${c}`));
    const miniCells = [];
    for (let mr = 0; mr <= maxR; mr += 1) {
      for (let mc = 0; mc <= maxC; mc += 1) {
        const has = filledSet.has(`${mr},${mc}`);
        miniCells.push(
          el("div", {
            className: "bf-mini-cell",
            style: {
              background: has ? palette.tiles[piece.colorIdx % palette.tiles.length] : "transparent",
            },
          })
        );
      }
    }
    const pieceBtn = el(
      "button",
      {
        type: "button",
        className:
          "bf-piece-btn" +
          (idx === bfSelectedIndex ? " selected" : "") +
          (piece.placed ? " used" : ""),
      },
      [
        el(
          "div",
          {
            className: "bf-mini-grid",
            style: { gridTemplateColumns: `repeat(${maxC + 1}, 13px)` },
          },
          miniCells
        ),
      ]
    );
    pieceBtn.disabled = piece.placed;
    pieceBtn.addEventListener("click", () => {
      bfSelectedIndex = idx;
      renderBlockFit();
    });
    trayEl.appendChild(pieceBtn);
  });
}

async function handlePlaceAt(row, col) {
  if (!bfRound) return;
  const piece = bfRound.pieces[bfSelectedIndex];
  if (!piece || piece.placed) return;
  const res = placePiece(bfRound.board, piece.cells, row, col, piece.colorIdx);
  if (!res) return;

  bfRound.board = res.board;
  bfRound.score += res.points;
  bfRound.linesCleared += res.linesCleared;
  piece.placed = true;
  bfHoverOrigin = null;
  playBlockSnap(isSoundOn(), res.linesCleared);

  const nextUnplaced = bfRound.pieces.findIndex((p) => !p.placed);
  if (nextUnplaced === -1) {
    renderBlockFit();
    setTimeout(() => finishBlockFit(true), 320);
    return;
  }

  bfSelectedIndex = nextUnplaced;
  if (!hasAnyValidPlacement(bfRound.board, bfRound.pieces[bfSelectedIndex].cells)) {
    const anyFits = bfRound.pieces.some((p) => !p.placed && hasAnyValidPlacement(bfRound.board, p.cells));
    if (!anyFits) {
      renderBlockFit();
      setTimeout(() => finishBlockFit(true), 350);
      return;
    }
  }
  renderBlockFit();
}

function rotateSelectedPiece() {
  if (!bfRound) return;
  const piece = bfRound.pieces[bfSelectedIndex];
  if (!piece || piece.placed) return;
  piece.cells = rotateCells(piece.cells);
  renderBlockFit();
}

async function finishBlockFit(completedShapes) {
  stopStepTimers();
  const lines = bfRound?.linesCleared || 0;
  const score = bfRound?.score || 0;
  if ((completedShapes || lines > 0 || score > 0) && !isPreview) {
    const earned = XP_RULES.BLOCK_FIT_DONE + (lines > 0 ? XP_RULES.BLOCK_FIT_LINE_BONUS : 0);
    appState = await updateState(
      (curr) =>
        awardRescueXp(curr, {
          amount: earned,
          questFlag: "clearedBlocks",
          blockFitScore: score,
          blockFitCleared: lines > 0,
        }).nextState
    );
    showWaveToast(t("blockFitDoneBonus", activeLang, { xp: earned }));
    renderHud();
  }
  goToStep(3);
}

/* STEP 3: 1-Tap Affect Labeling */
function renderAffectGrid() {
  const grid = document.getElementById("affect-grid");
  grid.replaceChildren();
  for (const tag of TRIGGER_TAGS) {
    const btn = el(
      "button",
      {
        type: "button",
        className: `affect-tile${loggedTriggerThisVisit === tag.key ? " selected" : ""}`,
      },
      [
        el("span", { className: "affect-emoji", textContent: tag.emoji }),
        el("span", { textContent: pickLocalized(tag.label, activeLang) }),
      ]
    );
    btn.addEventListener("click", async () => {
      loggedTriggerThisVisit = tag.key;
      playTapChime(isSoundOn());
      if (!isPreview) {
        appState = await updateState((curr) => {
          const withTrigger = recordTrigger(curr, tag.key);
          return awardRescueXp(withTrigger, { amount: XP_RULES.TRIGGER_LABELED }).nextState;
        });
        renderHud();
      }
      renderAffectGrid();
      setTimeout(() => goToStep(4), 320);
    });
    grid.appendChild(btn);
  }
}

/* STEP 4: Implementation Intention Micro-Action */
function renderHobby() {
  const hobby = getActiveHobby();
  document.getElementById("hobby-emoji").textContent = hobby.emoji || "✨";
  document.getElementById("hobby-name").textContent = hobby.name;
  document.getElementById("hobby-micro").textContent = hobby.microAction;

  const ifBox = document.getElementById("if-then-box");
  const plan = appState.ifThenPlan;
  if (plan?.triggerContext) {
    const rawPlanHobby = appState.hobbies.find((h) => h.id === plan.hobbyId) || hobby;
    const planHobby = localizeHobbyIfPreview(rawPlanHobby);
    let ctxText = plan.triggerContext;
    if (activeLang !== appState.language) {
      const matchedCtx = IF_THEN_CONTEXTS.find(
        (c) => c.label.en === ctxText || c.label.vi === ctxText
      );
      if (matchedCtx) ctxText = pickLocalized(matchedCtx.label, activeLang);
    }
    ifBox.classList.remove("hidden");
    ifBox.replaceChildren(
      `${t("ifPrefix", activeLang)} `,
      el("em", { textContent: ctxText }),
      " → ",
      el("strong", { textContent: planHobby.microAction })
    );
  } else {
    ifBox.classList.add("hidden");
  }

  const switchBtn = document.getElementById("switch-hobby-btn");
  switchBtn.style.display = appState.hobbies.length > 1 ? "inline-flex" : "none";
}

/* STEP 5: Victory Screen & Mystery Drop */
async function completeRescueAndRevealVictory() {
  const hobby = getActiveHobby();
  let dropResult = null;
  if (!isPreview) {
    appState = await updateState((curr) => {
      const withAction = recordActionCompleted(curr, hobby.id);
      const awarded = awardRescueXp(withAction, {
        amount: XP_RULES.MICRO_ACTION_DONE,
        questFlag: "completedRescue",
        isRescueComplete: true,
      });
      dropResult = awarded.drop;
      return awarded.nextState;
    });
  } else {
    // Show an exciting sample drop in preview mode without mutating persisted stats
    const sampleAnimal = CUTE_ANIMAL_CARDS[Math.floor(Math.random() * CUTE_ANIMAL_CARDS.length)];
    dropResult = {
      isNew: true,
      bonusXp: 0,
      reward: {
        id: sampleAnimal.id,
        kind: "animal",
        emoji: sampleAnimal.emoji,
        title: sampleAnimal.name,
        subtitle: sampleAnimal.headline,
      },
    };
  }
  lastDropInfo = dropResult;
  mysteryRevealed = false;
  playVictoryChord(isSoundOn());
  launchConfetti();
  renderHud();
  goToStep(5);
  setTimeout(() => {
    if (currentStep === 5 && !mysteryRevealed) {
      mysteryRevealed = true;
      renderMysteryDropCard();
    }
  }, 750);
}

function renderVictoryScreen() {
  const xp = appState?.gamification?.xp || 0;
  const rank = getRankForXp(xp);
  const stage = getSanctuaryStage(xp);
  const paletteId = appState?.gamification?.activePalette || "sage_forest";

  document.getElementById("victory-rank-pill").textContent = t("xpBadgeText", activeLang, {
    level: rank.level,
    rank: pickLocalized(rank.name, activeLang),
    xp,
  });
  document.getElementById("victory-headline").textContent = t("victoryHeadline", activeLang);
  document.getElementById("victory-sub").textContent = t("victorySub", activeLang);

  const sancEl = document.getElementById("victory-sanctuary-art");
  sancEl.replaceChildren(
    createSvgImage(renderSanctuarySvg(stage.stage, paletteId), pickLocalized(stage.name, activeLang), "sanctuary-img")
  );
  document.getElementById("victory-sanctuary-stage").textContent = t("sanctuaryStageLabel", activeLang, {
    stage: stage.stage + 1,
    total: stage.totalStages,
    name: pickLocalized(stage.name, activeLang),
  });
  document.getElementById("victory-xp-fill").style.width = `${rank.progressPct}%`;
  document.getElementById("victory-xp-label").textContent = rank.nextLevelXp
    ? `${xp} / ${rank.nextLevelXp} XP`
    : `${xp} XP (MAX)`;

  renderMysteryDropCard();
}

function renderMysteryDropCard() {
  const drop = lastDropInfo;
  const titleEl = document.getElementById("mystery-drop-title");
  const artEl = document.getElementById("mystery-drop-art");
  const nameEl = document.getElementById("mystery-drop-name");
  const descEl = document.getElementById("mystery-drop-desc");
  const kindEl = document.getElementById("mystery-drop-kind");

  artEl.replaceChildren();
  if (!mysteryRevealed) {
    titleEl.textContent = t("mysteryDropTitle", activeLang);
    artEl.appendChild(el("div", { className: "mystery-emoji-hero", textContent: "🎁" }));
    nameEl.textContent = t("mysteryTapReveal", activeLang);
    descEl.textContent = "";
    kindEl.textContent = "";
    return;
  }

  if (!drop?.reward) return;
  const reward = drop.reward;
  titleEl.textContent = drop.isNew
    ? t("mysteryDropTitle", activeLang)
    : t("mysteryAlreadyOwned", activeLang, { xp: drop.bonusXp || XP_RULES.DUPLICATE_SPARK_XP });

  const animalSpec = CUTE_ANIMAL_CARDS.find((a) => a.id === reward.id);
  const rareSpec = RARE_SECRET_MEMES.find((r) => r.id === reward.id);
  if (animalSpec) {
    artEl.appendChild(createSvgImage(animalSpec.svg, pickLocalized(animalSpec.name, activeLang)));
  } else if (rareSpec) {
    artEl.appendChild(createSvgImage(rareSpec.svg, pickLocalized(rareSpec.headline, activeLang)));
  } else {
    artEl.appendChild(el("div", { className: "mystery-emoji-hero", textContent: reward.emoji || "🏅" }));
  }

  nameEl.textContent = `${reward.emoji || ""} ${pickLocalized(reward.title, activeLang)}`;
  descEl.textContent = animalSpec
    ? pickLocalized(animalSpec.punchline, activeLang)
    : pickLocalized(reward.subtitle, activeLang);

  const kindKey =
    reward.kind === "animal"
      ? "rewardKindAnimal"
      : reward.kind === "rare_meme"
      ? "rewardKindRare"
      : reward.kind === "palette"
      ? "rewardKindPalette"
      : "rewardKindBadge";
  kindEl.textContent = t(kindKey, activeLang);
}

function launchConfetti() {
  const canvas = document.getElementById("confetti-canvas");
  const ctx = canvas.getContext("2d");
  canvas.width = window.innerWidth;
  canvas.height = window.innerHeight;

  const colors = ["#5CC995", "#2A855E", "#F2B872", "#D97757", "#E9B44C", "#74D9A8"];
  const pieces = Array.from({ length: 84 }, () => ({
    x: canvas.width * (0.3 + Math.random() * 0.4),
    y: canvas.height * 0.52,
    vx: (Math.random() - 0.5) * 11,
    vy: -6 - Math.random() * 8,
    size: 5 + Math.random() * 6,
    color: colors[Math.floor(Math.random() * colors.length)],
    rot: Math.random() * Math.PI * 2,
    vrot: (Math.random() - 0.5) * 0.24,
    life: 1,
  }));

  let frame = 0;
  function tick() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    let alive = false;
    for (const p of pieces) {
      p.x += p.vx;
      p.y += p.vy;
      p.vy += 0.24;
      p.rot += p.vrot;
      p.life -= 0.012;
      if (p.life > 0) {
        alive = true;
        ctx.save();
        ctx.globalAlpha = Math.max(0, p.life);
        ctx.translate(p.x, p.y);
        ctx.rotate(p.rot);
        ctx.fillStyle = p.color;
        ctx.fillRect(-p.size / 2, -p.size / 2, p.size, p.size * 0.6);
        ctx.restore();
      }
    }
    frame += 1;
    if (alive && frame < 140) {
      requestAnimationFrame(tick);
    } else {
      ctx.clearRect(0, 0, canvas.width, canvas.height);
    }
  }
  requestAnimationFrame(tick);
}

function formatClock(totalSeconds) {
  const m = String(Math.floor(totalSeconds / 60)).padStart(2, "0");
  const s = String(totalSeconds % 60).padStart(2, "0");
  return `${m}:${s}`;
}

function resetCooldown(completed = false) {
  if (cooldownInterval) {
    clearInterval(cooldownInterval);
    cooldownInterval = null;
  }
  cooldownSecondsLeft = 600;
  document.getElementById("cooldown-clock").textContent = "10:00";
  document.getElementById("cooldown-fill").style.width = completed ? "100%" : "0%";
  document.getElementById("cooldown-toggle-btn").textContent = t("startCooldown", activeLang);
}

function toggleCooldown() {
  if (cooldownInterval) {
    resetCooldown(false);
    return;
  }
  cooldownSecondsLeft = 600;
  document.getElementById("cooldown-toggle-btn").textContent = t("stopCooldown", activeLang);
  cooldownInterval = setInterval(async () => {
    cooldownSecondsLeft -= 1;
    document.getElementById("cooldown-clock").textContent = formatClock(Math.max(0, cooldownSecondsLeft));
    const pct = ((600 - cooldownSecondsLeft) / 600) * 100;
    document.getElementById("cooldown-fill").style.width = `${Math.min(100, pct)}%`;
    if (cooldownSecondsLeft <= 0) {
      await claimDeepSurfWin();
      resetCooldown(true);
    }
  }, 1000);
}

async function claimDeepSurfWin() {
  if (!isPreview) {
    appState = await updateState((curr) => {
      const surfed = recordUrgeSurfed(curr);
      return awardRescueXp(surfed, { amount: XP_RULES.DEEP_SURF_DONE }).nextState;
    });
    renderHud();
  }
  launchConfetti();
  showWaveToast(`🌊 +${XP_RULES.DEEP_SURF_DONE} XP!`);
}

async function handleCloseTab() {
  stopStepTimers();
  const res = await sendRuntimeMessage({ type: "CLOSE_CURRENT_TAB" });
  if (res?.ok) return;
  try {
    if (extApi?.tabs?.getCurrent && extApi?.tabs?.remove) {
      const currentTab = await extApi.tabs.getCurrent();
      if (currentTab?.id != null) {
        await extApi.tabs.remove(currentTab.id);
        return;
      }
    }
  } catch {
    // fall through
  }
  window.close();
  if (window.history.length > 1) {
    window.history.back();
  }
}

function renderHud() {
  const xp = appState?.gamification?.xp || 0;
  const rank = getRankForXp(xp);
  document.getElementById("xp-hud-pill").textContent = t("xpBadgeText", activeLang, {
    level: rank.level,
    rank: pickLocalized(rank.name, activeLang),
    xp,
  });
  const soundBtn = document.getElementById("sound-toggle-btn");
  soundBtn.textContent = isSoundOn() ? "🔊" : "🔇";
  soundBtn.title = isSoundOn() ? t("soundOnLabel", activeLang) : t("soundOffLabel", activeLang);
}

function renderTexts() {
  document.documentElement.lang = activeLang;

  const previewChip = document.getElementById("preview-chip");
  if (isPreview) {
    previewChip.textContent = t("previewChip", activeLang);
    previewChip.classList.remove("hidden");
  }

  document.getElementById("theme-toggle-btn").textContent = activeTheme === "dark" ? "☀️" : "🌙";
  document.getElementById("open-dashboard-btn").textContent = `📊 ${t("dashboardShort", activeLang)}`;
  document.getElementById("shuffle-meme-btn").textContent = `🎲 ${t("shuffleMeme", activeLang)}`;

  document.getElementById("sigh-title").textContent = t("sighTitle", activeLang);
  document.getElementById("skip-step-1-btn").textContent = t("skipStepBtn", activeLang);
  document.getElementById("skip-step-2-btn").textContent = t("skipStepBtn", activeLang);
  document.getElementById("skip-step-3-btn").textContent = t("skipStepBtn", activeLang);

  document.getElementById("blockfit-title").textContent = t("blockFitTitle", activeLang);
  document.getElementById("blockfit-subtitle").textContent = t("blockFitSubtitle", activeLang);
  document.getElementById("blockfit-rotate-btn").textContent = t("rotatePieceBtn", activeLang);

  document.getElementById("affect-title").textContent = t("affectTitle", activeLang);
  document.getElementById("affect-subtitle").textContent = t("affectSubtitle", activeLang);

  document.getElementById("action-kicker").textContent = t("yourMicroAction", activeLang);
  document.getElementById("action-title").textContent = t("actionTitle", activeLang);
  document.getElementById("action-subtitle").textContent = t("actionSubtitle", activeLang);
  document.getElementById("switch-hobby-btn").textContent = `🔀 ${t("switchHobby", activeLang)}`;
  document.getElementById("claim-reward-btn").textContent = t("claimRewardBtn", activeLang);

  const surfOpen = !document.getElementById("deep-surf-box").classList.contains("hidden");
  document.getElementById("toggle-deep-surf-btn").textContent = surfOpen
    ? t("deepSurfCollapseBtn", activeLang)
    : t("deepSurfExpandBtn", activeLang);
  document.getElementById("cooldown-toggle-btn").textContent = cooldownInterval
    ? t("stopCooldown", activeLang)
    : t("startCooldown", activeLang);
  document.getElementById("claim-deep-surf-btn").textContent = t("claimDeepSurfBtn", activeLang);
  document.getElementById("close-tab-btn").textContent = t("closeReturnBtn", activeLang);

  document.querySelectorAll(".lang-toggle button").forEach((b) => {
    b.classList.toggle("active", b.dataset.lang === activeLang);
  });

  renderHud();
  renderWaveProgress();
  renderMeme();
  renderHobby();
  if (currentStep === 2) renderBlockFit();
  if (currentStep === 3) renderAffectGrid();
  if (currentStep === 5) renderVictoryScreen();
}

async function init() {
  appState = await getState();
  appCache = await getCache();
  activeLang = getEffectiveLang(appState);
  activeTheme = applyTheme(resolvePageTheme(appState, "dark"));

  memePool = buildMemePool(appState, appCache);
  currentMeme = pickRandomMeme(null, Math.random, memePool);

  if (!isPreview) {
    const now = new Date();
    const isClutch = isLateNightHour(now.getHours());
    const waveXp = XP_RULES.WAVE_CAUGHT + (isClutch ? XP_RULES.LATE_NIGHT_CLUTCH : 0);
    appState = await updateState((curr) => {
      const redirected = recordRedirect(curr, now);
      return awardRescueXp(redirected, {
        amount: waveXp,
        questFlag: "caughtWave",
        now,
      }).nextState;
    });
    showWaveToast(
      isClutch
        ? t("lateNightClutchToast", activeLang, { xp: waveXp })
        : t("waveCaughtToast", activeLang, { xp: XP_RULES.WAVE_CAUGHT })
    );
  } else {
    showWaveToast(t("waveCaughtToast", activeLang, { xp: XP_RULES.WAVE_CAUGHT }));
  }

  if (appState.hobbies.length > 0) {
    currentHobbyIndex = Math.floor(Math.random() * appState.hobbies.length);
  }

  renderTexts();
  goToStep(1);

  document.getElementById("shuffle-meme-btn").addEventListener("click", () => {
    currentMeme = pickRandomMeme(currentMeme.id, Math.random, memePool);
    renderMeme();
  });

  document.getElementById("skip-step-1-btn").addEventListener("click", () => finishSighStep(false));
  document.getElementById("skip-step-2-btn").addEventListener("click", () => finishBlockFit(false));
  document.getElementById("skip-step-3-btn").addEventListener("click", () => goToStep(4));

  document.getElementById("blockfit-rotate-btn").addEventListener("click", rotateSelectedPiece);
  document.getElementById("switch-hobby-btn").addEventListener("click", () => {
    if (appState.hobbies.length > 1) {
      currentHobbyIndex = (currentHobbyIndex + 1) % appState.hobbies.length;
      renderHobby();
    }
  });

  document.getElementById("claim-reward-btn").addEventListener("click", completeRescueAndRevealVictory);
  document.getElementById("mystery-drop-card").addEventListener("click", () => {
    if (!mysteryRevealed) {
      mysteryRevealed = true;
      renderMysteryDropCard();
    }
  });

  document.getElementById("toggle-deep-surf-btn").addEventListener("click", () => {
    document.getElementById("deep-surf-box").classList.toggle("hidden");
    renderTexts();
  });
  document.getElementById("cooldown-toggle-btn").addEventListener("click", toggleCooldown);
  document.getElementById("claim-deep-surf-btn").addEventListener("click", claimDeepSurfWin);

  document.getElementById("close-tab-btn").addEventListener("click", handleCloseTab);
  document.getElementById("corner-close-btn").addEventListener("click", handleCloseTab);
  document.getElementById("open-dashboard-btn").addEventListener("click", () => {
    window.location.href = "dashboard.html";
  });

  document.getElementById("sound-toggle-btn").addEventListener("click", async () => {
    const nextSound = !isSoundOn();
    appState = await updateState((curr) => setSoundEnabled(curr, nextSound));
    renderHud();
    if (nextSound) playTapChime(true);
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

  document.addEventListener("keydown", (e) => {
    if (currentStep === 2 && (e.key === "r" || e.key === "R")) {
      rotateSelectedPiece();
    }
  });
}

init();
