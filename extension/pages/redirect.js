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
let completedThisVisit = false;
let loggedTriggerThisVisit = null;

// Breathing state
let breathingInterval = null;
let breathingSecondsLeft = 60;

// 10-min Urge Surf timer state
let cooldownInterval = null;
let cooldownSecondsLeft = 600;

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

function renderHobby() {
  const hobby = getActiveHobby();
  document.getElementById("hobby-emoji").textContent = hobby.emoji || "✨";
  document.getElementById("hobby-name").textContent = `· ${hobby.name}`;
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

function renderTriggers() {
  const container = document.getElementById("trigger-chips");
  container.replaceChildren();

  for (const tag of TRIGGER_TAGS) {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "trigger-chip" + (loggedTriggerThisVisit === tag.key ? " selected" : "");
    btn.textContent = `${tag.emoji} ${pickLocalized(tag.label, activeLang)}`;
    btn.addEventListener("click", async () => {
      if (loggedTriggerThisVisit === tag.key) return;
      loggedTriggerThisVisit = tag.key;
      appState = await updateState((curr) => recordTrigger(curr, tag.key));
      document.getElementById("trigger-status").textContent = t("triggerSaved", activeLang);
      renderTriggers();
      renderTexts();
    });
    container.appendChild(btn);
  }
}

function renderTexts() {
  document.documentElement.lang = activeLang;

  const previewChip = document.getElementById("preview-chip");
  if (isPreview) {
    previewChip.textContent = t("previewChip", activeLang);
    previewChip.classList.remove("hidden");
  }

  document.getElementById("theme-toggle-btn").textContent =
    activeTheme === "dark" ? "☀️" : "🌙";
  document.getElementById("open-dashboard-btn").textContent = `📊 ${t("openDashboard", activeLang)}`;
  document.getElementById("shuffle-meme-btn").textContent = `🎲 ${t("shuffleMeme", activeLang)}`;
  document.getElementById("action-kicker").textContent = t("yourMicroAction", activeLang);

  const completeBtn = document.getElementById("complete-btn");
  completeBtn.textContent = completedThisVisit
    ? `✓ ${t("didItShort", activeLang)}`
    : t("iDidIt", activeLang);
  completeBtn.disabled = completedThisVisit;

  document.getElementById("celebrate-title").textContent = t("alreadyCelebrated", activeLang);
  document.getElementById("celebrate-sub").textContent = t("celebrateSub", activeLang);

  document.getElementById("switch-hobby-btn").textContent = `🔀 ${t("switchHobby", activeLang)}`;
  document.getElementById("open-breath-btn").textContent = `🌬️ ${t("breatheShort", activeLang)}`;
  document.getElementById("open-surf-btn").textContent = `🌊 ${t("surfShort", activeLang)}`;

  const triggerBtn = document.getElementById("open-trigger-btn");
  if (loggedTriggerThisVisit) {
    const tagMeta = TRIGGER_TAGS.find((x) => x.key === loggedTriggerThisVisit);
    const label = tagMeta ? pickLocalized(tagMeta.label, activeLang) : loggedTriggerThisVisit;
    triggerBtn.textContent = `✓ ${t("triggerLoggedBadge", activeLang, { label })}`;
    triggerBtn.classList.add("active");
  } else {
    triggerBtn.textContent = `💭 ${t("logTriggerShort", activeLang)}`;
    triggerBtn.classList.remove("active");
  }

  document.getElementById("close-tab-btn").textContent = `✕ ${t("closeTab", activeLang)}`;

  document.getElementById("surf-title").textContent = t("urgeSurfTitle", activeLang);
  document.getElementById("surf-desc").textContent = t("urgeSurfDesc", activeLang);
  document.getElementById("trigger-prompt").textContent = t("triggerPrompt", activeLang);
  document.getElementById("trigger-done-btn").textContent = t("sheetClose", activeLang);

  document.getElementById("breath-toggle-btn").textContent = breathingInterval
    ? t("stopBreathing", activeLang)
    : t("startBreathing", activeLang);
  document.getElementById("cooldown-toggle-btn").textContent = cooldownInterval
    ? t("stopCooldown", activeLang)
    : t("startCooldown", activeLang);

  document.querySelectorAll(".lang-toggle button").forEach((b) => {
    b.classList.toggle("active", b.dataset.lang === activeLang);
  });

  renderMeme();
  renderHobby();
  renderTriggers();
}

function openModal(id) {
  document.getElementById(id)?.classList.remove("hidden");
}

function closeAllModals() {
  document.querySelectorAll(".modal-backdrop").forEach((el) => el.classList.add("hidden"));
}

function openSurfModal(mode) {
  const breathPanel = document.getElementById("breathing-panel");
  const coolPanel = document.getElementById("cooldown-panel");
  if (mode === "breath") {
    breathPanel.classList.remove("hidden");
    coolPanel.classList.add("hidden");
  } else {
    breathPanel.classList.add("hidden");
    coolPanel.classList.remove("hidden");
  }
  openModal("surf-modal");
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

function stopBreathing(completed = false) {
  if (breathingInterval) {
    clearInterval(breathingInterval);
    breathingInterval = null;
  }
  const ring = document.getElementById("breath-ring");
  ring.classList.remove("inhale", "exhale");
  breathingSecondsLeft = 60;
  document.getElementById("breath-time").textContent = "60s";
  document.getElementById("breath-cue").textContent = completed
    ? t("breathDone", activeLang)
    : "4s · 4s · 4s · 4s";
  document.getElementById("breath-toggle-btn").textContent = t("startBreathing", activeLang);
}

function updateBreathPhase(elapsed) {
  const phase = Math.floor((elapsed % 16) / 4);
  const ring = document.getElementById("breath-ring");
  const cue = document.getElementById("breath-cue");
  if (phase === 0) {
    ring.classList.add("inhale");
    ring.classList.remove("exhale");
    cue.textContent = t("breathInhale", activeLang);
  } else if (phase === 1) {
    cue.textContent = t("breathHold1", activeLang);
  } else if (phase === 2) {
    ring.classList.remove("inhale");
    ring.classList.add("exhale");
    cue.textContent = t("breathExhale", activeLang);
  } else {
    cue.textContent = t("breathHold2", activeLang);
  }
}

function toggleBreathing() {
  if (breathingInterval) {
    stopBreathing(false);
    return;
  }
  breathingSecondsLeft = 60;
  let elapsed = 0;
  document.getElementById("breath-toggle-btn").textContent = t("stopBreathing", activeLang);
  updateBreathPhase(0);
  document.getElementById("breath-time").textContent = "60s";

  breathingInterval = setInterval(async () => {
    elapsed += 1;
    breathingSecondsLeft -= 1;
    document.getElementById("breath-time").textContent = `${Math.max(0, breathingSecondsLeft)}s`;
    if (breathingSecondsLeft <= 0) {
      appState = await updateState((curr) => recordUrgeSurfed(curr));
      stopBreathing(true);
      launchConfetti();
      return;
    }
    updateBreathPhase(elapsed);
  }, 1000);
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
  document.getElementById("cooldown-status").textContent = completed
    ? t("cooldownDone", activeLang)
    : "";
  document.getElementById("cooldown-toggle-btn").textContent = t("startCooldown", activeLang);
}

function toggleCooldown() {
  if (cooldownInterval) {
    resetCooldown(false);
    return;
  }
  cooldownSecondsLeft = 600;
  document.getElementById("cooldown-status").textContent = "";
  document.getElementById("cooldown-toggle-btn").textContent = t("stopCooldown", activeLang);

  cooldownInterval = setInterval(async () => {
    cooldownSecondsLeft -= 1;
    document.getElementById("cooldown-clock").textContent = formatClock(
      Math.max(0, cooldownSecondsLeft)
    );
    const pct = ((600 - cooldownSecondsLeft) / 600) * 100;
    document.getElementById("cooldown-fill").style.width = `${Math.min(100, pct)}%`;

    if (cooldownSecondsLeft <= 0) {
      appState = await updateState((curr) => recordUrgeSurfed(curr));
      resetCooldown(true);
      launchConfetti();
    }
  }, 1000);
}

async function init() {
  appState = await getState();
  appCache = await getCache();
  activeLang = getEffectiveLang(appState);
  activeTheme = applyTheme(resolvePageTheme(appState, "dark"));

  memePool = buildMemePool(appState, appCache);
  if (params.get("demoTallImg") === "1") {
    // Offline tall 1000x1200 raster data-URI used only by visual verification scripts
    const c = document.createElement("canvas");
    c.width = 1000;
    c.height = 1200;
    const ctx = c.getContext("2d");
    ctx.fillStyle = "#1E2D42";
    ctx.fillRect(0, 0, 1000, 1200);
    ctx.strokeStyle = "#5CC995";
    ctx.lineWidth = 18;
    ctx.strokeRect(40, 40, 920, 1120);
    ctx.fillStyle = "#F6F1E9";
    ctx.font = "bold 56px Georgia, serif";
    ctx.textAlign = "center";
    ctx.fillText("TOP EDGE SAFE", 500, 140);
    ctx.fillText("It always seems", 500, 560);
    ctx.fillText("impossible until", 500, 640);
    ctx.fillText("it's done.", 500, 720);
    ctx.fillStyle = "#F2B872";
    ctx.fillText("BOTTOM EDGE SAFE", 500, 1090);
    currentMeme = {
      id: "demo-tall-img",
      sourceId: "preview",
      kind: "image",
      tag: "r/GetMotivated",
      headline: "It always seems impossible until it's done.",
      punchline: "u/CommunityMember",
      imageUrl: c.toDataURL("image/png"),
    };
  } else {
    currentMeme = pickRandomMeme(null, Math.random, memePool);
  }

  if (!isPreview) {
    appState = await updateState((curr) => recordRedirect(curr));
  }

  if (appState.hobbies.length > 0) {
    currentHobbyIndex = Math.floor(Math.random() * appState.hobbies.length);
  }

  renderTexts();

  document.getElementById("shuffle-meme-btn").addEventListener("click", () => {
    currentMeme = pickRandomMeme(currentMeme.id, Math.random, memePool);
    renderMeme();
  });

  document.getElementById("switch-hobby-btn").addEventListener("click", () => {
    if (appState.hobbies.length > 1) {
      currentHobbyIndex = (currentHobbyIndex + 1) % appState.hobbies.length;
      renderHobby();
    }
  });

  document.getElementById("complete-btn").addEventListener("click", async () => {
    if (completedThisVisit) return;
    completedThisVisit = true;
    const hobby = getActiveHobby();
    appState = await updateState((curr) => recordActionCompleted(curr, hobby.id));
    document.getElementById("celebrate-box").classList.remove("hidden");
    renderTexts();
    launchConfetti();
  });

  document.getElementById("close-tab-btn").addEventListener("click", async () => {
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
      // fall through to window.close
    }

    window.close();
    if (window.history.length > 1) {
      window.history.back();
    }
  });

  document.getElementById("open-dashboard-btn").addEventListener("click", () => {
    window.location.href = "dashboard.html";
  });

  document.getElementById("open-breath-btn").addEventListener("click", () => {
    openSurfModal("breath");
  });

  document.getElementById("open-surf-btn").addEventListener("click", () => {
    openSurfModal("surf");
  });

  document.getElementById("open-trigger-btn").addEventListener("click", () => {
    openModal("trigger-modal");
  });

  document.querySelectorAll("[data-close-modal]").forEach((btn) => {
    btn.addEventListener("click", closeAllModals);
  });

  document.querySelectorAll(".modal-backdrop").forEach((backdrop) => {
    backdrop.addEventListener("click", (e) => {
      if (e.target === backdrop) closeAllModals();
    });
  });

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      closeAllModals();
    } else if (
      e.key === " " &&
      !["INPUT", "TEXTAREA", "SELECT", "BUTTON"].includes(document.activeElement?.tagName)
    ) {
      e.preventDefault();
      currentMeme = pickRandomMeme(currentMeme.id, Math.random, memePool);
      renderMeme();
    }
  });

  document.getElementById("breath-toggle-btn").addEventListener("click", toggleBreathing);
  document.getElementById("cooldown-toggle-btn").addEventListener("click", toggleCooldown);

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
