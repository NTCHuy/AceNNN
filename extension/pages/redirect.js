import { extApi, sendRuntimeMessage } from "../lib/browser-api.js";
import { el, createSvgImage } from "../lib/dom.js";
import {
  getState,
  getCache,
  updateState,
  recordRedirect,
  recordActionCompleted,
  recordTrigger,
  normalizeIfThenProfiles,
  resolveIfThenProfile,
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
  setBlockFitTutorialSeen,
} from "../lib/gamification.js";
import {
  BOARD_SIZE,
  createBlockFitRound,
  rotateCells,
  canPlacePiece,
  findNearestValidPlacement,
  computeDragShadowPreview,
  placePiece,
  hasAnyValidPlacement,
} from "../lib/block-fit.js";
import {
  unlockAudio,
  playBreathCue,
  playPickupTick,
  playBlockSnap,
  playTapChime,
  playVictoryChord,
} from "../lib/sound.js";
import { TRIGGER_TAGS, HOBBY_PRESETS, IF_THEN_CONTEXTS } from "../lib/presets.js";
import { t, pickLocalized } from "../lib/i18n.js";
import { getEffectiveLang, resolvePageTheme, applyTheme } from "../lib/theme.js";

const params = new URLSearchParams(window.location.search);
const isPreview = params.get("preview") === "1";

const SIGH_CYCLE_SEC = 12;
const SIGH_TOTAL_SEC = 24; // 2 unhurried 12s cycles (3.5s + 1.5s + 7.0s)
const BLOCK_FIT_INITIAL_SEC = 60;

let appState = null;
let appCache = null;
let activeLang = "en";
let activeTheme = "dark";
let memePool = MEMES;
let currentMeme = pickRandomMeme(null, Math.random, memePool);
let currentHobbyIndex = 0;
let currentStep = 1; // 1: Sigh, 2: Block-Fit, 3: Affect, 4: Action, 5: Victory
let maxReachedStep = 1;
let loggedTriggerThisVisit = null;
let userManuallySwitchedHobby = false;
let lastDropInfo = null;
let mysteryRevealed = false;

// Step 1 Physiological Sigh state (24s unhurried, pauseable)
let sighInterval = null;
let sighElapsed = 0;
let sighPaused = false;
let sighFinishing = false;
let lastBreathCueKey = "";

// Step 2 Mini Block-Fit state (60s relaxed + tutorial overlay + drag & shadow)
let bfRound = null;
let bfSelectedIndex = 0;
let bfHoverOrigin = null;
let bfTimerInterval = null;
let bfSecondsLeft = BLOCK_FIT_INITIAL_SEC;
let bfPaused = false;
let bfTutorialOpen = false;
let bfHintCells = new Set();
let bfTimeExpired = false;
let bfFeedbackKind = ""; // "", "invalid", "hint", "cleared", "done"
let bfJustPlacedCells = new Set();
let bfDragCleanup = null;
let isDraggingPiece = false;

// Step 4 Optional 30s Action Timer state
let actionTimerInterval = null;
let actionTimerSeconds = 30;
let actionTimerState = "idle"; // "idle" | "running" | "done"

function prefersReducedMotion() {
  return Boolean(window.matchMedia?.("(prefers-reduced-motion: reduce)")?.matches);
}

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
  }, 3600);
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
  if (typeof bfDragCleanup === "function") {
    bfDragCleanup();
    bfDragCleanup = null;
  }
  if (sighInterval) {
    clearInterval(sighInterval);
    sighInterval = null;
  }
  if (bfTimerInterval) {
    clearInterval(bfTimerInterval);
    bfTimerInterval = null;
  }
  if (actionTimerInterval) {
    clearInterval(actionTimerInterval);
    actionTimerInterval = null;
  }
}

function goToStep(nextStep) {
  stopStepTimers();
  currentStep = nextStep;
  maxReachedStep = Math.max(maxReachedStep, nextStep);
  for (let s = 1; s <= 5; s += 1) {
    document.getElementById(`step-${s}-view`)?.classList.toggle("hidden", s !== currentStep);
  }
  renderWaveProgress();
  if (currentStep === 1) startPhysiologicalSigh();
  if (currentStep === 2) startBlockFitRound();
  if (currentStep === 3) renderAffectGrid();
  if (currentStep === 4) {
    resetActionTimer();
    if (!userManuallySwitchedHobby && appState?.hobbies?.length > 0) {
      const resolved = resolveIfThenProfile(appState, loggedTriggerThisVisit);
      const matchedIdx = appState.hobbies.findIndex((h) => h.id === resolved.profile?.hobbyId);
      if (matchedIdx >= 0) currentHobbyIndex = matchedIdx;
    }
    renderHobby();
  }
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
      const canRevisit = currentStep < 5 && s.num <= maxReachedStep && s.num !== currentStep;
      const btn = el(
        "button",
        {
          type: "button",
          className: `wave-step-pill${done ? " done" : active ? " active" : ""}${
            canRevisit ? " clickable" : ""
          }`,
        },
        [
          el("span", { textContent: done ? "✓" : s.icon, "aria-hidden": "true" }),
          el("span", { className: "step-label", textContent: `${s.num}. ${t(s.key, activeLang)}` }),
        ]
      );
      if (active) btn.setAttribute("aria-current", "step");
      btn.disabled = !canRevisit;
      if (canRevisit) {
        btn.addEventListener("click", () => goToStep(s.num));
      }
      return btn;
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

/* STEP 1: Unhurried 2x Double-Inhale Sigh (24s total, pauseable) */
function updateSighVisual() {
  const secLeft = Math.max(0, Math.ceil(SIGH_TOTAL_SEC - sighElapsed));
  const cycle = Math.min(2, Math.floor(sighElapsed / SIGH_CYCLE_SEC) + 1);
  const cyclePos = sighElapsed % SIGH_CYCLE_SEC;
  const halo = document.getElementById("sigh-halo");
  const cueEl = document.getElementById("sigh-cue");
  const timerEl = document.getElementById("sigh-timer-text");
  const metaEl = document.getElementById("sigh-meta");
  const pauseBtn = document.getElementById("pause-step-1-btn");

  timerEl.textContent = `${secLeft}s`;
  pauseBtn.textContent = sighPaused ? t("resumeTimerBtn", activeLang) : t("pauseTimerBtn", activeLang);
  pauseBtn.setAttribute("aria-pressed", sighPaused ? "true" : "false");

  if (sighFinishing) {
    cueEl.textContent = t("sighDoneCue", activeLang);
    metaEl.textContent = t("sighDoneBonus", activeLang);
    return;
  }

  metaEl.textContent = sighPaused
    ? t("timerPausedLabel", activeLang)
    : t("sighCycleLabel", activeLang, {
        current: cycle,
        total: 2,
        sec: secLeft,
      });

  halo.classList.remove("inhale1", "inhale2", "exhale");
  let phase = "exhale";
  if (cyclePos < 3.5) {
    phase = "inhale1";
    halo.classList.add("inhale1");
    cueEl.textContent = t("sighInhale1", activeLang);
  } else if (cyclePos < 5.0) {
    phase = "inhale2";
    halo.classList.add("inhale2");
    cueEl.textContent = t("sighInhale2", activeLang);
  } else {
    phase = "exhale";
    halo.classList.add("exhale");
    cueEl.textContent = t("sighExhale", activeLang);
  }

  const cueKey = `${cycle}_${phase}`;
  if (!sighPaused && cueKey !== lastBreathCueKey) {
    lastBreathCueKey = cueKey;
    playBreathCue(isSoundOn(), phase);
  }
}

function startPhysiologicalSigh() {
  stopStepTimers();
  sighElapsed = 0;
  sighPaused = false;
  sighFinishing = false;
  lastBreathCueKey = "";
  const skipBtn = document.getElementById("skip-step-1-btn");
  skipBtn.classList.remove("hidden");
  updateSighVisual();

  sighInterval = setInterval(async () => {
    if (sighPaused || sighFinishing) return;
    sighElapsed += 0.5;
    if (sighElapsed >= SIGH_TOTAL_SEC) {
      sighFinishing = true;
      updateSighVisual();
      clearInterval(sighInterval);
      sighInterval = null;
      setTimeout(() => finishSighStep(true), prefersReducedMotion() ? 300 : 1200);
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

/* STEP 2: Calm Brain Game — Mini Block-Fit 5x5 + Tutorial Overlay + Smart Snap */
function shouldShowTutorialOnEntry() {
  if (isPreview) {
    const forced = params.get("tutorial");
    if (forced === "1") return true;
    if (forced === "0") return false;
  }
  return !appState?.gamification?.blockFitTutorialSeen;
}

function startBlockFitRound() {
  stopStepTimers();
  bfRound = createBlockFitRound();
  bfSelectedIndex = 0;
  bfHoverOrigin = null;
  bfSecondsLeft = BLOCK_FIT_INITIAL_SEC;
  bfPaused = false;
  bfTimeExpired = false;
  bfHintCells = new Set();
  bfFeedbackKind = "";
  bfTutorialOpen = shouldShowTutorialOnEntry();
  renderBlockFit();

  bfTimerInterval = setInterval(() => {
    if (bfPaused || bfTutorialOpen || bfTimeExpired) return;
    bfSecondsLeft -= 1;
    if (bfSecondsLeft <= 0) {
      bfSecondsLeft = 0;
      bfTimeExpired = true;
    }
    renderBlockFitHeader();
    renderBlockFitFeedback();
  }, 1000);
}

async function dismissTutorialOverlay() {
  bfTutorialOpen = false;
  if (!isPreview && !appState?.gamification?.blockFitTutorialSeen) {
    appState = await updateState((curr) => setBlockFitTutorialSeen(curr, true));
  }
  renderBlockFit();
}

function openTutorialOverlay() {
  bfTutorialOpen = true;
  renderBlockFit();
}

function showValidHint() {
  if (!bfRound) return;
  const activePiece = bfRound.pieces[bfSelectedIndex];
  if (!activePiece || activePiece.placed) return;

  for (let r = 0; r < BOARD_SIZE; r += 1) {
    for (let c = 0; c < BOARD_SIZE; c += 1) {
      if (canPlacePiece(bfRound.board, activePiece.cells, r, c)) {
        bfHintCells = new Set(activePiece.cells.map(([dr, dc]) => `${r + dr},${c + dc}`));
        bfFeedbackKind = "hint";
        renderBlockFit();
        return;
      }
    }
  }
  // If piece only fits after rotation, suggest rotating
  bfFeedbackKind = "invalid";
  renderBlockFitFeedback();
}

function renderBlockFitHeader() {
  if (!bfRound) return;
  const remaining = bfRound.pieces.filter((p) => !p.placed).length;
  const isPausedState = bfPaused || bfTutorialOpen;
  document.getElementById("blockfit-timer-pill").textContent = isPausedState
    ? t("blockFitTimerPaused", activeLang, { count: remaining })
    : t("blockFitPiecesLeft", activeLang, {
        count: remaining,
        sec: Math.max(0, bfSecondsLeft),
      });

  const pausedPill = document.getElementById("blockfit-paused-pill");
  pausedPill.textContent = t("pauseTimerBtn", activeLang);
  pausedPill.classList.toggle("hidden", !bfPaused || bfTutorialOpen);

  const pauseBtn = document.getElementById("blockfit-pause-btn");
  pauseBtn.textContent = bfPaused ? t("resumeTimerBtn", activeLang) : t("pauseTimerBtn", activeLang);
  pauseBtn.setAttribute("aria-pressed", bfPaused ? "true" : "false");
  pauseBtn.disabled = bfTutorialOpen;

  const pct = Math.max(0, Math.min(100, (bfSecondsLeft / BLOCK_FIT_INITIAL_SEC) * 100));
  document.getElementById("blockfit-timer-fill").style.width = `${pct}%`;
  document.getElementById("blockfit-score-bar").textContent = t("blockFitScoreLabel", activeLang, {
    lines: bfRound.linesCleared,
    score: bfRound.score,
  });
}

function renderBlockFitFeedback() {
  const fbBar = document.getElementById("blockfit-feedback-bar");
  const fbText = document.getElementById("blockfit-feedback-text");
  const hintBtn = document.getElementById("blockfit-hint-btn");

  if (!bfFeedbackKind) {
    fbBar.classList.add("hidden");
    hintBtn.classList.add("hidden");
  } else {
    fbBar.classList.remove("hidden");
    if (bfFeedbackKind === "invalid") {
      fbText.textContent = t("blockFitInvalidHint", activeLang);
      hintBtn.classList.remove("hidden");
      hintBtn.textContent = t("blockFitHintBtn", activeLang);
    } else if (bfFeedbackKind === "hint") {
      fbText.textContent = t("blockFitHintStatus", activeLang);
      hintBtn.classList.add("hidden");
    } else if (bfFeedbackKind === "cleared") {
      fbText.textContent = t("blockFitRowColCleared", activeLang);
      hintBtn.classList.add("hidden");
    } else if (bfFeedbackKind === "done") {
      fbText.textContent = t("blockFitAutoPass", activeLang);
      hintBtn.classList.add("hidden");
    }
  }

  const timeoutBar = document.getElementById("blockfit-timeout-bar");
  timeoutBar.classList.toggle("hidden", !bfTimeExpired);
}

function clearGridShadow() {
  const gridEl = document.getElementById("blockfit-grid");
  if (!gridEl) return;
  gridEl.querySelectorAll(".bf-cell").forEach((cell) => {
    cell.classList.remove(
      "shadow-valid",
      "shadow-invalid",
      "shadow-clear-line",
      "preview-valid",
      "preview-invalid"
    );
    cell.style.removeProperty("--shadow-color");
  });
}

function updateHoverPreviewInPlace(row, col) {
  if (isDraggingPiece || !bfRound || bfTutorialOpen) return;
  const activePiece = bfRound.pieces[bfSelectedIndex];
  if (!activePiece || activePiece.placed) return;
  bfHoverOrigin = [row, col];

  const previewCells = new Set();
  const snap = findNearestValidPlacement(bfRound.board, activePiece.cells, row, col);
  const previewValid = Boolean(snap);
  if (snap) {
    for (const [dr, dc] of activePiece.cells) {
      previewCells.add(`${snap.originRow + dr},${snap.originCol + dc}`);
    }
  } else {
    for (const [dr, dc] of activePiece.cells) {
      const rr = row + dr;
      const cc = col + dc;
      if (rr >= 0 && rr < BOARD_SIZE && cc >= 0 && cc < BOARD_SIZE) {
        previewCells.add(`${rr},${cc}`);
      }
    }
  }

  const gridEl = document.getElementById("blockfit-grid");
  if (!gridEl) return;
  gridEl.querySelectorAll(".bf-cell").forEach((cell) => {
    const k = `${cell.dataset.row},${cell.dataset.col}`;
    const hit = previewCells.has(k);
    cell.classList.toggle("preview-valid", hit && previewValid);
    cell.classList.toggle("preview-invalid", hit && !previewValid);
  });
}

function applyShadowToGrid(shadow, pieceColor) {
  const gridEl = document.getElementById("blockfit-grid");
  if (!gridEl) return;
  clearGridShadow();
  if (!shadow) return;

  const shadowSet = new Set(shadow.cells.map(([r, c]) => `${r},${c}`));
  const clearRows = new Set(shadow.willClearRows || []);
  const clearCols = new Set(shadow.willClearCols || []);

  gridEl.querySelectorAll(".bf-cell").forEach((cell) => {
    const r = Number(cell.dataset.row);
    const c = Number(cell.dataset.col);
    const inShadow = shadowSet.has(`${r},${c}`);
    if (inShadow) {
      cell.style.setProperty("--shadow-color", pieceColor);
      cell.classList.add(shadow.isValid ? "shadow-valid" : "shadow-invalid");
    }
    if (shadow.isValid && (clearRows.has(r) || clearCols.has(c))) {
      cell.classList.add("shadow-clear-line");
    }
  });
}

function showBoardScorePop(text) {
  const popEl = document.getElementById("bf-score-pop");
  if (!popEl) return;
  popEl.textContent = text;
  popEl.classList.remove("hidden");
  clearTimeout(popEl._timer);
  popEl._timer = setTimeout(() => {
    popEl.classList.add("hidden");
  }, 950);
}

function createDragGhost(piece, cellSizePx, pieceColor) {
  const maxR = Math.max(...piece.cells.map(([r]) => r));
  const maxC = Math.max(...piece.cells.map(([, c]) => c));
  const filledSet = new Set(piece.cells.map(([r, c]) => `${r},${c}`));
  const cells = [];
  for (let r = 0; r <= maxR; r += 1) {
    for (let c = 0; c <= maxC; c += 1) {
      const filled = filledSet.has(`${r},${c}`);
      cells.push(
        el("div", {
          className: `bf-drag-ghost-cell${filled ? " filled" : ""}`,
          style: {
            width: `${cellSizePx}px`,
            height: `${cellSizePx}px`,
            background: filled ? pieceColor : "transparent",
          },
        })
      );
    }
  }
  return el(
    "div",
    {
      id: "bf-drag-ghost",
      className: "bf-drag-ghost",
      style: {
        gridTemplateColumns: `repeat(${maxC + 1}, ${cellSizePx}px)`,
      },
    },
    cells
  );
}

function renderBlockFit() {
  if (!bfRound || isDraggingPiece) return;
  const palette = getPalette();
  renderBlockFitHeader();
  renderBlockFitFeedback();

  // Tutorial overlay state
  const overlayEl = document.getElementById("blockfit-tutorial-overlay");
  overlayEl.classList.toggle("hidden", !bfTutorialOpen);

  const activePiece = bfRound.pieces[bfSelectedIndex];
  const previewCells = new Set();
  let previewValid = false;
  if (bfHoverOrigin && activePiece && !activePiece.placed) {
    const snap = findNearestValidPlacement(
      bfRound.board,
      activePiece.cells,
      bfHoverOrigin[0],
      bfHoverOrigin[1]
    );
    if (snap) {
      previewValid = true;
      for (const [dr, dc] of activePiece.cells) {
        previewCells.add(`${snap.originRow + dr},${snap.originCol + dc}`);
      }
    } else {
      previewValid = false;
      for (const [dr, dc] of activePiece.cells) {
        const r = bfHoverOrigin[0] + dr;
        const c = bfHoverOrigin[1] + dc;
        if (r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE) {
          previewCells.add(`${r},${c}`);
        }
      }
    }
  }

  const gridEl = document.getElementById("blockfit-grid");
  gridEl.replaceChildren();
  gridEl.onmouseleave = () => {
    if (!isDraggingPiece) {
      bfHoverOrigin = null;
      clearGridShadow();
    }
  };
  for (let r = 0; r < BOARD_SIZE; r += 1) {
    for (let c = 0; c < BOARD_SIZE; c += 1) {
      const val = bfRound.board[r][c];
      const key = `${r},${c}`;
      const isPreviewCell = previewCells.has(key);
      const isHint = bfHintCells.has(key);
      const isJustPlaced = bfJustPlacedCells.has(key);
      const cellBtn = el("button", {
        type: "button",
        role: "gridcell",
        "data-row": String(r),
        "data-col": String(c),
        "aria-label": `Row ${r + 1}, Column ${c + 1}, ${val !== -1 ? "filled" : "empty"}`,
        className:
          "bf-cell" +
          (val !== -1 ? " filled" : "") +
          (isJustPlaced ? " just-placed" : "") +
          (isPreviewCell ? (previewValid ? " preview-valid" : " preview-invalid") : "") +
          (isHint ? " hint-pulse" : ""),
        style: val !== -1 ? { background: palette.tiles[val % palette.tiles.length] } : {},
      });
      cellBtn.addEventListener("mouseenter", () => updateHoverPreviewInPlace(r, c));
      cellBtn.addEventListener("focus", () => updateHoverPreviewInPlace(r, c));
      cellBtn.addEventListener("keydown", (e) => handleGridKeyDown(e, r, c));
      cellBtn.addEventListener("click", () => handlePlaceAt(r, c));
      gridEl.appendChild(cellBtn);
    }
  }

  const trayEl = document.getElementById("blockfit-tray");
  trayEl.replaceChildren();
  bfRound.pieces.forEach((piece, idx) => {
    const pieceColor = palette.tiles[piece.colorIdx % palette.tiles.length];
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
              background: has ? pieceColor : "transparent",
            },
          })
        );
      }
    }
    const pieceBtn = el(
      "button",
      {
        type: "button",
        "data-piece-idx": String(idx),
        "aria-label": `Shape ${idx + 1}${piece.placed ? " (placed)" : ""}`,
        "aria-pressed": idx === bfSelectedIndex && !piece.placed ? "true" : "false",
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
            style: { gridTemplateColumns: `repeat(${maxC + 1}, 14px)` },
          },
          miniCells
        ),
      ]
    );
    pieceBtn.disabled = piece.placed;

    pieceBtn.addEventListener("pointerdown", (startEvt) => {
      if (piece.placed || bfTutorialOpen) return;
      if (startEvt.button && startEvt.button !== 0) return;
      if (typeof bfDragCleanup === "function") bfDragCleanup();

      const startX = startEvt.clientX;
      const startY = startEvt.clientY;
      const pointerId = startEvt.pointerId;
      const liftPx = startEvt.pointerType === "touch" ? 68 : 0;
      let dragging = false;
      let ghostEl = null;
      let lastShadow = null;

      const gridNode = document.getElementById("blockfit-grid");
      const gridRect = gridNode.getBoundingClientRect();
      const pad = 9;
      const gap = 6;
      const innerWidth = Math.max(150, gridRect.width - pad * 2);
      const cellPitch = (innerWidth + gap) / BOARD_SIZE;
      const cellVisualSize = Math.max(24, cellPitch - gap);
      const pieceCols = maxC + 1;
      const pieceRows = maxR + 1;
      const ghostWidth = pieceCols * cellVisualSize + maxC * gap;
      const ghostHeight = pieceRows * cellVisualSize + maxR * gap;

      const computeCurrentCoords = (clientX, clientY) => {
        const gRect = gridNode.getBoundingClientRect();
        const innerLeft = gRect.left + pad;
        const innerTop = gRect.top + pad;
        const pitch = (gRect.width - pad * 2 + gap) / BOARD_SIZE;
        const tlX = clientX - ghostWidth / 2;
        const tlY = clientY - liftPx - ghostHeight / 2;
        return {
          tlX,
          tlY,
          rowFloat: (tlY - innerTop) / pitch,
          colFloat: (tlX - innerLeft) / pitch,
        };
      };

      const cleanupDrag = () => {
        window.removeEventListener("pointermove", onMove);
        window.removeEventListener("pointerup", onUp);
        window.removeEventListener("pointercancel", onCancel);
        window.removeEventListener("blur", onCancel);
        isDraggingPiece = false;
        if (ghostEl) {
          ghostEl.remove();
          ghostEl = null;
        }
        document.querySelectorAll(".bf-drag-ghost").forEach((n) => n.remove());
        pieceBtn.classList.remove("dragging-origin");
        clearGridShadow();
        bfDragCleanup = null;
      };

      const onMove = (moveEvt) => {
        if (moveEvt.pointerId !== pointerId) return;
        const dist = Math.hypot(moveEvt.clientX - startX, moveEvt.clientY - startY);
        if (!dragging && dist > 6) {
          dragging = true;
          isDraggingPiece = true;
          bfSelectedIndex = idx;
          bfHintCells = new Set();
          bfFeedbackKind = "";
          pieceBtn.classList.add("dragging-origin");
          trayEl.querySelectorAll(".bf-piece-btn").forEach((b, bIdx) => {
            b.classList.toggle("selected", bIdx === idx);
          });
          ghostEl = createDragGhost(piece, cellVisualSize, pieceColor);
          document.body.appendChild(ghostEl);
          playPickupTick(isSoundOn());
        }
        if (dragging && ghostEl) {
          moveEvt.preventDefault();
          const coords = computeCurrentCoords(moveEvt.clientX, moveEvt.clientY);
          ghostEl.style.transform = `translate3d(${coords.tlX}px, ${coords.tlY}px, 0) scale(1.06)`;
          lastShadow = computeDragShadowPreview(
            bfRound.board,
            piece.cells,
            coords.rowFloat,
            coords.colFloat
          );
          applyShadowToGrid(lastShadow, pieceColor);
        }
      };

      const onUp = (upEvt) => {
        if (upEvt.pointerId !== pointerId) return;
        const wasDragging = dragging;
        let finalShadow = lastShadow;
        if (wasDragging) {
          const coords = computeCurrentCoords(upEvt.clientX, upEvt.clientY);
          finalShadow = computeDragShadowPreview(
            bfRound.board,
            piece.cells,
            coords.rowFloat,
            coords.colFloat
          );
        }
        cleanupDrag();
        if (wasDragging) {
          if (finalShadow?.isValid) {
            finalizePiecePlacement(idx, finalShadow.originRow, finalShadow.originCol);
          } else if (finalShadow) {
            bfFeedbackKind = "invalid";
            renderBlockFitFeedback();
          }
        } else {
          bfSelectedIndex = idx;
          bfHintCells = new Set();
          bfFeedbackKind = "";
          playPickupTick(isSoundOn());
          renderBlockFit();
        }
      };

      const onCancel = (cancelEvt) => {
        if (cancelEvt?.pointerId !== undefined && cancelEvt.pointerId !== pointerId) return;
        cleanupDrag();
      };

      bfDragCleanup = cleanupDrag;
      window.addEventListener("pointermove", onMove, { passive: false });
      window.addEventListener("pointerup", onUp);
      window.addEventListener("pointercancel", onCancel);
      window.addEventListener("blur", onCancel);
    });

    trayEl.appendChild(pieceBtn);
  });
}

function handleGridKeyDown(e, r, c) {
  let nr = r;
  let nc = c;
  if (e.key === "ArrowUp") nr = Math.max(0, r - 1);
  else if (e.key === "ArrowDown") nr = Math.min(BOARD_SIZE - 1, r + 1);
  else if (e.key === "ArrowLeft") nc = Math.max(0, c - 1);
  else if (e.key === "ArrowRight") nc = Math.min(BOARD_SIZE - 1, c + 1);
  else return;

  e.preventDefault();
  bfHoverOrigin = [nr, nc];
  renderBlockFit();
  const nextCell = document.querySelector(`#blockfit-grid [data-row="${nr}"][data-col="${nc}"]`);
  nextCell?.focus();
}

async function finalizePiecePlacement(pieceIndex, originRow, originCol) {
  if (!bfRound || bfTutorialOpen) return;
  const piece = bfRound.pieces[pieceIndex];
  if (!piece || piece.placed) return;

  const res = placePiece(bfRound.board, piece.cells, originRow, originCol, piece.colorIdx);
  if (!res) return;

  bfRound.board = res.board;
  bfRound.score += res.points;
  bfRound.linesCleared += res.linesCleared;
  piece.placed = true;
  bfHoverOrigin = null;
  bfHintCells = new Set();
  bfJustPlacedCells = new Set(piece.cells.map(([dr, dc]) => `${originRow + dr},${originCol + dc}`));
  setTimeout(() => {
    bfJustPlacedCells = new Set();
  }, 320);
  bfFeedbackKind = res.linesCleared > 0 ? "cleared" : "";
  showBoardScorePop(res.linesCleared > 0 ? `+${res.points} ✨` : `+${res.points}`);
  playBlockSnap(isSoundOn(), res.linesCleared);

  const nextUnplaced = bfRound.pieces.findIndex((p) => !p.placed);
  if (nextUnplaced === -1) {
    bfFeedbackKind = "done";
    renderBlockFit();
    setTimeout(() => finishBlockFit(true), prefersReducedMotion() ? 250 : 900);
    return;
  }

  bfSelectedIndex = nextUnplaced;
  if (!hasAnyValidPlacement(bfRound.board, bfRound.pieces[bfSelectedIndex].cells)) {
    const anyFits = bfRound.pieces.some((p) => !p.placed && hasAnyValidPlacement(bfRound.board, p.cells));
    if (!anyFits) {
      bfFeedbackKind = "done";
      renderBlockFit();
      setTimeout(() => finishBlockFit(true), prefersReducedMotion() ? 250 : 900);
      return;
    }
  }
  renderBlockFit();
}

async function handlePlaceAt(row, col) {
  if (!bfRound || bfTutorialOpen) return;
  const piece = bfRound.pieces[bfSelectedIndex];
  if (!piece || piece.placed) return;

  const snap = findNearestValidPlacement(bfRound.board, piece.cells, row, col);
  if (!snap) {
    bfFeedbackKind = "invalid";
    renderBlockFitFeedback();
    return;
  }
  await finalizePiecePlacement(bfSelectedIndex, snap.originRow, snap.originCol);
}

function rotateSelectedPiece() {
  if (!bfRound || bfTutorialOpen) return;
  const piece = bfRound.pieces[bfSelectedIndex];
  if (!piece || piece.placed) return;
  piece.cells = rotateCells(piece.cells);
  bfHintCells = new Set();
  bfFeedbackKind = "";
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

/* STEP 3: 1-Tap Check-In */
function renderAffectGrid() {
  const grid = document.getElementById("affect-grid");
  grid.replaceChildren();
  const profiles = normalizeIfThenProfiles(
    appState?.ifThenProfiles,
    appState?.ifThenPlan,
    appState?.hobbies
  );
  const configuredKeys = new Set(profiles.map((p) => (p.triggerKey || "any").toLowerCase()));

  TRIGGER_TAGS.forEach((tag, idx) => {
    const hasCustomPlan = configuredKeys.has(tag.key.toLowerCase());
    const children = [
      el("span", { className: "affect-emoji", textContent: tag.emoji, "aria-hidden": "true" }),
      el("span", { textContent: pickLocalized(tag.label, activeLang) }),
    ];
    if (hasCustomPlan) {
      children.push(
        el("span", { className: "affect-plan-tag", textContent: t("ifThenHasPlanMark", activeLang) })
      );
    }
    const btn = el(
      "button",
      {
        type: "button",
        "aria-pressed": loggedTriggerThisVisit === tag.key ? "true" : "false",
        className: `affect-tile${loggedTriggerThisVisit === tag.key ? " selected" : ""}`,
        style: { animationDelay: `${idx * 35}ms` },
      },
      children
    );
    btn.addEventListener("click", async () => {
      loggedTriggerThisVisit = tag.key;
      userManuallySwitchedHobby = false;
      playTapChime(isSoundOn());
      if (!isPreview) {
        appState = await updateState((curr) => {
          const withTrigger = recordTrigger(curr, tag.key);
          return awardRescueXp(withTrigger, { amount: XP_RULES.TRIGGER_LABELED }).nextState;
        });
        renderHud();
      }
      renderAffectGrid();
      setTimeout(() => goToStep(4), 380);
    });
    grid.appendChild(btn);
  });
}

/* STEP 4: Real-Life 30s Reset + Optional Timer */
function resetActionTimer() {
  if (actionTimerInterval) {
    clearInterval(actionTimerInterval);
    actionTimerInterval = null;
  }
  actionTimerSeconds = 30;
  actionTimerState = "idle";
  renderActionTimerBtn();
}

function renderActionTimerBtn() {
  const btn = document.getElementById("action-timer-btn");
  if (!btn) return;
  btn.setAttribute("aria-pressed", actionTimerState === "running" ? "true" : "false");
  if (actionTimerState === "idle") {
    btn.textContent = t("actionTimerStart", activeLang);
  } else if (actionTimerState === "running") {
    btn.textContent = t("actionTimerRunning", activeLang, { sec: actionTimerSeconds });
  } else {
    btn.textContent = t("actionTimerDone", activeLang);
  }
}

function toggleActionTimer() {
  if (actionTimerState === "running") {
    resetActionTimer();
    return;
  }
  actionTimerSeconds = 30;
  actionTimerState = "running";
  renderActionTimerBtn();
  actionTimerInterval = setInterval(() => {
    actionTimerSeconds -= 1;
    if (actionTimerSeconds <= 0) {
      clearInterval(actionTimerInterval);
      actionTimerInterval = null;
      actionTimerState = "done";
      playTapChime(isSoundOn());
    }
    renderActionTimerBtn();
  }, 1000);
}

function renderHobby() {
  const hobby = getActiveHobby();
  document.getElementById("hobby-emoji").textContent = hobby.emoji || "✨";
  document.getElementById("hobby-name").textContent = hobby.name;
  document.getElementById("hobby-micro").textContent = hobby.microAction;

  const resolved = resolveIfThenProfile(appState, loggedTriggerThisVisit);
  const plan = resolved.profile || appState.ifThenPlan;
  const badgeEl = document.getElementById("if-then-reason-badge");
  if (badgeEl) {
    const matchedTag = TRIGGER_TAGS.find((x) => x.key === plan?.triggerKey);
    badgeEl.classList.remove("hidden");
    badgeEl.textContent =
      resolved.matchedByReason && matchedTag
        ? t("ifThenMatchedBadge", activeLang, {
            reason: `${matchedTag.emoji} ${pickLocalized(matchedTag.label, activeLang)}`,
          })
        : t("ifThenDefaultBadge", activeLang);
  }

  const ifBox = document.getElementById("if-then-box");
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

/* STEP 5: Victory Screen & Mystery Gift */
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
  if (!prefersReducedMotion()) {
    launchConfetti();
  }
  renderHud();
  goToStep(5);
  setTimeout(() => {
    if (currentStep === 5 && !mysteryRevealed) {
      mysteryRevealed = true;
      renderMysteryDropCard();
    }
  }, 650);
}

function renderVictoryScreen() {
  if (isPreview && !lastDropInfo) {
    const sampleAnimal = CUTE_ANIMAL_CARDS[0];
    lastDropInfo = {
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
    mysteryRevealed = true;
  }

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

  const cardEl = document.getElementById("mystery-drop-card");
  artEl.replaceChildren();
  if (!mysteryRevealed) {
    cardEl?.classList.remove("revealed");
    titleEl.textContent = t("mysteryDropTitle", activeLang);
    artEl.appendChild(el("div", { className: "mystery-emoji-hero", textContent: "🎁" }));
    nameEl.textContent = t("mysteryTapReveal", activeLang);
    descEl.textContent = "";
    kindEl.textContent = "";
    return;
  }
  cardEl?.classList.add("revealed");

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
  const label = isSoundOn() ? t("soundOnLabel", activeLang) : t("soundOffLabel", activeLang);
  soundBtn.textContent = isSoundOn() ? "🔊" : "🔇";
  soundBtn.title = label;
  soundBtn.setAttribute("aria-label", label);
  soundBtn.setAttribute("aria-pressed", isSoundOn() ? "true" : "false");
}

function renderTexts() {
  document.documentElement.lang = activeLang;

  const previewChip = document.getElementById("preview-chip");
  if (isPreview) {
    previewChip.textContent = t("previewChip", activeLang);
    previewChip.classList.remove("hidden");
  }

  const themeBtn = document.getElementById("theme-toggle-btn");
  themeBtn.textContent = activeTheme === "dark" ? "☀️" : "🌙";
  themeBtn.setAttribute("aria-label", t("toggleThemeAria", activeLang));

  const dashBtn = document.getElementById("open-dashboard-btn");
  dashBtn.replaceChildren(
    el("span", { textContent: "📊", "aria-hidden": "true" }),
    el("span", { className: "btn-label-full", textContent: t("dashboardShort", activeLang) })
  );
  dashBtn.setAttribute("aria-label", t("openDashAria", activeLang));

  document.getElementById("corner-close-btn").setAttribute("aria-label", t("closeTabAria", activeLang));
  document.getElementById("shuffle-meme-btn").textContent = `🎲 ${t("shuffleMeme", activeLang)}`;

  document.getElementById("sigh-title").textContent = t("sighTitle", activeLang);
  document.getElementById("skip-step-1-btn").textContent = t("skipStepBtn", activeLang);
  document.getElementById("skip-step-2-btn").textContent = t("skipStepBtn", activeLang);
  document.getElementById("skip-step-3-btn").textContent = t("skipStepBtn", activeLang);

  document.getElementById("blockfit-title").textContent = t("blockFitTitle", activeLang);
  document.getElementById("blockfit-subtitle").textContent = t("blockFitSubtitle", activeLang);
  const helpBtn = document.getElementById("blockfit-help-btn");
  helpBtn.textContent = t("blockFitHelpBtn", activeLang);
  helpBtn.setAttribute("aria-label", t("blockFitHelpAria", activeLang));
  document.getElementById("blockfit-rotate-btn").textContent = t("rotatePieceBtn", activeLang);
  document.getElementById("blockfit-inline-hint-btn").textContent = t("blockFitHintBtn", activeLang);

  // Block-Fit Tutorial Overlay strings
  document.getElementById("bf-tut-title").textContent = t("blockFitTutorialTitle", activeLang);
  document.getElementById("bf-tut-step-1").textContent = t("blockFitTutStep1", activeLang);
  document.getElementById("bf-tut-step-2").textContent = t("blockFitTutStep2", activeLang);
  document.getElementById("bf-tut-step-3").textContent = t("blockFitTutStep3", activeLang);
  document.getElementById("bf-tut-leg-empty").textContent = t("blockFitTutLegendEmpty", activeLang);
  document.getElementById("bf-tut-leg-fit").textContent = t("blockFitTutLegendFit", activeLang);
  document.getElementById("bf-tut-leg-filled").textContent = t("blockFitTutLegendFilled", activeLang);
  document.getElementById("bf-tut-gotit-btn").textContent = t("blockFitGotItBtn", activeLang);

  // Calm time's up strings
  document.getElementById("blockfit-timeout-title").textContent = t("blockFitTimesUpTitle", activeLang);
  document.getElementById("blockfit-more-time-btn").textContent = t("blockFitMoreTimeBtn", activeLang);
  document.getElementById("blockfit-continue-btn").textContent = t("blockFitContinueBtn", activeLang);

  document.getElementById("affect-title").textContent = t("affectTitle", activeLang);
  document.getElementById("affect-subtitle").textContent = t("affectSubtitle", activeLang);

  document.getElementById("action-kicker").textContent = t("yourMicroAction", activeLang);
  document.getElementById("action-title").textContent = t("actionTitle", activeLang);
  document.getElementById("action-subtitle").textContent = t("actionSubtitle", activeLang);
  document.getElementById("switch-hobby-btn").textContent = `🔀 ${t("switchHobby", activeLang)}`;
  document.getElementById("claim-reward-btn").textContent = t("claimRewardBtn", activeLang);
  renderActionTimerBtn();

  document.getElementById("victory-dash-btn").textContent = t("victoryOpenDashBtn", activeLang);
  document.getElementById("close-tab-btn").textContent = t("closeReturnBtn", activeLang);

  document.querySelectorAll(".lang-toggle button").forEach((b) => {
    b.classList.toggle("active", b.dataset.lang === activeLang);
  });

  renderHud();
  renderWaveProgress();
  renderMeme();
  renderHobby();
  if (currentStep === 1) updateSighVisual();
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

  let initialStep = 1;
  if (isPreview) {
    const requestedStep = Number(params.get("step"));
    if (requestedStep >= 1 && requestedStep <= 5) {
      initialStep = requestedStep;
    }
    const reqTrigger = params.get("trigger");
    if (reqTrigger) {
      loggedTriggerThisVisit = reqTrigger;
    }
  }

  const unlockOnce = () => unlockAudio();
  document.addEventListener("pointerdown", unlockOnce, { once: true, passive: true });
  document.addEventListener("keydown", unlockOnce, { once: true, passive: true });

  renderTexts();
  goToStep(initialStep);

  document.getElementById("shuffle-meme-btn").addEventListener("click", () => {
    currentMeme = pickRandomMeme(currentMeme.id, Math.random, memePool);
    renderMeme();
  });

  document.getElementById("pause-step-1-btn").addEventListener("click", () => {
    sighPaused = !sighPaused;
    updateSighVisual();
  });
  document.getElementById("skip-step-1-btn").addEventListener("click", () => finishSighStep(false));
  document.getElementById("skip-step-2-btn").addEventListener("click", () => finishBlockFit(false));
  document.getElementById("skip-step-3-btn").addEventListener("click", () => goToStep(4));

  document.getElementById("blockfit-help-btn").addEventListener("click", openTutorialOverlay);
  document.getElementById("blockfit-pause-btn").addEventListener("click", () => {
    bfPaused = !bfPaused;
    renderBlockFitHeader();
  });
  document.getElementById("bf-tut-gotit-btn").addEventListener("click", dismissTutorialOverlay);
  document.getElementById("blockfit-hint-btn").addEventListener("click", showValidHint);
  document.getElementById("blockfit-inline-hint-btn").addEventListener("click", showValidHint);
  document.getElementById("blockfit-more-time-btn").addEventListener("click", () => {
    bfSecondsLeft = 30;
    bfTimeExpired = false;
    renderBlockFitHeader();
    renderBlockFitFeedback();
  });
  document.getElementById("blockfit-continue-btn").addEventListener("click", () => finishBlockFit(false));

  document.getElementById("blockfit-rotate-btn").addEventListener("click", rotateSelectedPiece);
  document.getElementById("switch-hobby-btn").addEventListener("click", () => {
    if (appState.hobbies.length > 1) {
      userManuallySwitchedHobby = true;
      currentHobbyIndex = (currentHobbyIndex + 1) % appState.hobbies.length;
      renderHobby();
    }
  });
  document.getElementById("action-timer-btn").addEventListener("click", toggleActionTimer);

  document.getElementById("claim-reward-btn").addEventListener("click", completeRescueAndRevealVictory);
  document.getElementById("mystery-drop-card").addEventListener("click", () => {
    if (!mysteryRevealed) {
      mysteryRevealed = true;
      renderMysteryDropCard();
    }
  });

  document.getElementById("victory-dash-btn").addEventListener("click", () => {
    window.location.href = "dashboard.html";
  });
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
    if (currentStep !== 2) return;
    if (e.key === "Escape" && bfTutorialOpen) {
      dismissTutorialOverlay();
      return;
    }
    if (e.key === "?") {
      if (bfTutorialOpen) dismissTutorialOverlay();
      else openTutorialOverlay();
      return;
    }
    if (e.key === "r" || e.key === "R") {
      rotateSelectedPiece();
    } else if (e.key === "1" || e.key === "2" || e.key === "3") {
      const idx = Number(e.key) - 1;
      if (bfRound?.pieces[idx] && !bfRound.pieces[idx].placed) {
        bfSelectedIndex = idx;
        bfHintCells = new Set();
        bfFeedbackKind = "";
        renderBlockFit();
      }
    }
  });
}

init();
