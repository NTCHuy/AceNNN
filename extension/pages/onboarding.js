import {
  hasRequiredHostPermissions,
  requestRequiredHostPermissions,
  sendRuntimeMessage,
} from "../lib/browser-api.js";
import { el, createSvgImage } from "../lib/dom.js";
import {
  getState,
  updateState,
  normalizeIfThenProfiles,
  syncLegacyIfThenPlan,
} from "../lib/storage.js";
import { HOBBY_PRESETS, IF_THEN_CONTEXTS } from "../lib/presets.js";
import { MEMES } from "../lib/memes.js";
import { t, pickLocalized } from "../lib/i18n.js";
import {
  getUrlParam,
  getEffectiveLang,
  resolvePageTheme,
  applyTheme,
} from "../lib/theme.js";

let appState = null;
let activeLang = "en";
let activeTheme = "light";
let currentStep = 1;
let selectedHobbies = [];
let selectedContext = "";
let selectedHobbyId = "";
let hasHostPerm = true;
let customDrawerOpen = false;

function setStep(step) {
  currentStep = Math.max(1, Math.min(4, Number(step) || 1));

  for (let i = 1; i <= 4; i += 1) {
    document.getElementById(`step-${i}`).classList.toggle("hidden", i !== currentStep);
  }

  const dots = document.querySelectorAll("#progress-dots .p-dot");
  dots.forEach((dot, idx) => {
    const n = idx + 1;
    dot.classList.toggle("active", n === currentStep);
    dot.classList.toggle("done", n < currentStep);
  });

  document.getElementById("progress-label").textContent = t("stepCounter", activeLang, {
    current: currentStep,
    total: 4,
  });

  if (currentStep === 3) renderStep3();
  if (currentStep === 4) renderStep4();
}

function renderStep2() {
  const grid = document.getElementById("preset-grid");
  grid.replaceChildren();

  for (const preset of HOBBY_PRESETS) {
    const isSelected = selectedHobbies.some((h) => h.id === preset.id);
    const btn = el(
      "button",
      {
        type: "button",
        className: "preset-btn" + (isSelected ? " selected" : ""),
      },
      [
        el("div", { className: "preset-top" }, [
          el("span", { className: "preset-emoji", textContent: preset.emoji }),
          el("span", { className: "preset-check", textContent: isSelected ? "✓" : "" }),
        ]),
        el("span", {
          className: "preset-head",
          textContent: pickLocalized(preset.name, activeLang),
        }),
        el("span", {
          className: "preset-action",
          textContent: pickLocalized(preset.microAction, activeLang),
        }),
      ]
    );
    btn.addEventListener("click", () => {
      const idx = selectedHobbies.findIndex((h) => h.id === preset.id);
      if (idx >= 0) {
        selectedHobbies.splice(idx, 1);
      } else {
        selectedHobbies.push({
          id: preset.id,
          emoji: preset.emoji,
          name: pickLocalized(preset.name, activeLang),
          microAction: pickLocalized(preset.microAction, activeLang),
          completions: 0,
        });
      }
      document.getElementById("step2-error").textContent = "";
      renderStep2();
    });
    grid.appendChild(btn);
  }

  document.getElementById("selected-count-pill").textContent = t(
    "selectedCountBadge",
    activeLang,
    { count: selectedHobbies.length }
  );

  const selList = document.getElementById("selected-list");
  selList.replaceChildren();
  for (const h of selectedHobbies) {
    const pill = document.createElement("span");
    pill.className = "selected-pill";
    const text = document.createElement("span");
    text.textContent = `${h.emoji || "✨"} ${h.name}`;
    const remove = document.createElement("button");
    remove.type = "button";
    remove.textContent = "×";
    remove.setAttribute("aria-label", "Remove");
    remove.addEventListener("click", () => {
      selectedHobbies = selectedHobbies.filter((x) => x.id !== h.id);
      renderStep2();
    });
    pill.appendChild(text);
    pill.appendChild(remove);
    selList.appendChild(pill);
  }
}

function renderStep3() {
  if (!selectedContext) {
    selectedContext = pickLocalized(IF_THEN_CONTEXTS[0].label, activeLang);
  }
  if (
    selectedHobbies.length > 0 &&
    !selectedHobbies.some((h) => h.id === selectedHobbyId)
  ) {
    selectedHobbyId = selectedHobbies[0].id;
  }

  const ctxWrap = document.getElementById("context-cards");
  ctxWrap.replaceChildren();
  for (const ctx of IF_THEN_CONTEXTS) {
    const label = pickLocalized(ctx.label, activeLang);
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "choice-card" + (selectedContext === label ? " selected" : "");
    btn.textContent = label;
    btn.addEventListener("click", () => {
      selectedContext = label;
      renderStep3();
    });
    ctxWrap.appendChild(btn);
  }

  const thenWrap = document.getElementById("then-cards");
  thenWrap.replaceChildren();
  for (const h of selectedHobbies) {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "choice-card" + (selectedHobbyId === h.id ? " selected" : "");
    btn.textContent = `${h.emoji || "✨"} ${h.microAction}`;
    btn.addEventListener("click", () => {
      selectedHobbyId = h.id;
      renderStep3();
    });
    thenWrap.appendChild(btn);
  }

  const activeHobby =
    selectedHobbies.find((h) => h.id === selectedHobbyId) || selectedHobbies[0];
  const preview = document.getElementById("ifthen-sentence-preview");
  if (activeHobby) {
    preview.replaceChildren(
      el("strong", { textContent: t("ifPrefix", activeLang) }),
      " ",
      el("em", { textContent: selectedContext }),
      ", ",
      el("strong", { textContent: t("thenPrefix", activeLang) }),
      ` ${activeHobby.microAction}.`
    );
  } else {
    preview.replaceChildren();
  }
}

function renderStep4() {
  const sampleMeme = MEMES[0];
  document
    .getElementById("mini-meme-svg")
    .replaceChildren(
      createSvgImage(
        sampleMeme.svg,
        pickLocalized(sampleMeme.headline, activeLang),
        "mini-meme-img"
      )
    );
  document.getElementById("mini-meme-title").textContent = pickLocalized(
    sampleMeme.headline,
    activeLang
  );

  const hobby =
    selectedHobbies.find((h) => h.id === selectedHobbyId) ||
    selectedHobbies[0] || {
      emoji: "💧",
      name: t("noHobbiesFallbackName", activeLang),
      microAction: t("noHobbiesFallbackAction", activeLang),
    };

  document.getElementById("mini-action-emoji").textContent = hobby.emoji || "✨";
  document.getElementById("mini-action-name").textContent = hobby.name;
  document.getElementById("mini-action-micro").textContent = hobby.microAction;
  document.getElementById("mini-done-chip").textContent = t("didItShort", activeLang);

  const permRow = document.getElementById("onboard-perm-row");
  if (hasHostPerm) {
    permRow.classList.add("hidden");
  } else {
    permRow.classList.remove("hidden");
    document.getElementById("onboard-perm-desc").textContent = t("grantPermDesc", activeLang);
    document.getElementById("onboard-perm-btn").textContent = t("grantPermBtn", activeLang);
  }
}

function renderTexts() {
  document.documentElement.lang = activeLang;
  document.getElementById("theme-toggle-btn").textContent =
    activeTheme === "dark" ? "☀️" : "🌙";

  // Step 1
  document.getElementById("welcome-headline").textContent = t("welcomeHeadline", activeLang);
  document.getElementById("welcome-sub").textContent = t("welcomeSub", activeLang);
  document.getElementById("promise-1").textContent = t("promiseAntiShame", activeLang);
  document.getElementById("promise-2").textContent = t("promiseTinyHabit", activeLang);
  document.getElementById("promise-3").textContent = t("promiseLocal", activeLang);
  document.getElementById("start-wizard-btn").textContent = t("startWizardBtn", activeLang);

  // Step 2
  document.getElementById("step2-heading").textContent = t("step2Heading", activeLang);
  document.getElementById("step2-sub").textContent = t("step2Sub", activeLang);
  document.getElementById("toggle-custom-btn").textContent = t("toggleCustomHobbyBtn", activeLang);
  document.getElementById("custom-name").placeholder = t("customHobbyPlaceholder", activeLang);
  document.getElementById("custom-action").placeholder = t("customActionPlaceholder", activeLang);
  document.getElementById("add-custom-btn").textContent = t("addHobbyBtn", activeLang);
  document.getElementById("step2-back-btn").textContent = t("backBtn", activeLang);
  document.getElementById("step2-next-btn").textContent = t("nextStep3Btn", activeLang);

  // Step 3
  document.getElementById("step3-heading").textContent = t("step3Heading", activeLang);
  document.getElementById("step3-sub").textContent = t("step3Sub", activeLang);
  document.getElementById("when-label").textContent = t("whenLabel", activeLang);
  document.getElementById("then-label").textContent = t("thenLabel", activeLang);
  document.getElementById("step3-back-btn").textContent = t("backBtn", activeLang);
  document.getElementById("step3-next-btn").textContent = t("nextStep4Btn", activeLang);

  // Step 4
  document.getElementById("live-preview-badge").textContent = t("livePreviewLabel", activeLang);
  document.getElementById("step4-heading").textContent = t("step4Heading", activeLang);
  document.getElementById("step4-sub").textContent = t("step4Sub", activeLang);
  document.getElementById("incognito-tip-title").textContent = t("incognitoTipTitle", activeLang);
  document.getElementById("incognito-tip-body").textContent = t("incognitoTipBody", activeLang);
  document.getElementById("step4-back-btn").textContent = t("backBtn", activeLang);
  document.getElementById("finish-btn").textContent = t("finishOnboarding", activeLang);

  document.querySelectorAll(".lang-toggle button").forEach((b) => {
    b.classList.toggle("active", b.dataset.lang === activeLang);
  });

  renderStep2();
  renderStep3();
  renderStep4();
  setStep(currentStep);
}

async function init() {
  appState = await getState();
  activeLang = getEffectiveLang(appState);
  activeTheme = applyTheme(resolvePageTheme(appState, "light"));
  hasHostPerm = await hasRequiredHostPermissions();

  selectedHobbies = (appState.hobbies || []).map((h) => {
    const preset = HOBBY_PRESETS.find((p) => p.id === h.id);
    if (!preset || activeLang === appState.language) return { ...h };
    return {
      ...h,
      name: pickLocalized(preset.name, activeLang),
      microAction: pickLocalized(preset.microAction, activeLang),
    };
  });
  selectedContext =
    appState.ifThenPlan?.triggerContext ||
    pickLocalized(IF_THEN_CONTEXTS[0].label, activeLang);
  if (activeLang !== appState.language) {
    const matchedCtx = IF_THEN_CONTEXTS.find(
      (c) => c.label.en === selectedContext || c.label.vi === selectedContext
    );
    if (matchedCtx) {
      selectedContext = pickLocalized(matchedCtx.label, activeLang);
    }
  }
  selectedHobbyId = appState.ifThenPlan?.hobbyId || selectedHobbies[0]?.id || "";

  const stepParam = Number(getUrlParam("step"));
  if (stepParam >= 1 && stepParam <= 4) {
    currentStep = stepParam;
  }

  renderTexts();

  document.getElementById("start-wizard-btn").addEventListener("click", () => setStep(2));
  document.getElementById("step2-back-btn").addEventListener("click", () => setStep(1));
  document.getElementById("step2-next-btn").addEventListener("click", () => {
    if (selectedHobbies.length === 0) {
      document.getElementById("step2-error").textContent = t(
        "selectAtLeastOne",
        activeLang
      );
      return;
    }
    setStep(3);
  });
  document.getElementById("step3-back-btn").addEventListener("click", () => setStep(2));
  document.getElementById("step3-next-btn").addEventListener("click", () => setStep(4));
  document.getElementById("step4-back-btn").addEventListener("click", () => setStep(3));

  document.getElementById("toggle-custom-btn").addEventListener("click", () => {
    customDrawerOpen = !customDrawerOpen;
    document.getElementById("custom-drawer").classList.toggle("hidden", !customDrawerOpen);
    if (customDrawerOpen) {
      document.getElementById("custom-name").focus();
    }
  });

  document.getElementById("add-custom-btn").addEventListener("click", () => {
    const nameEl = document.getElementById("custom-name");
    const actionEl = document.getElementById("custom-action");
    const name = nameEl.value.trim();
    const microAction = actionEl.value.trim();
    if (!name || !microAction) return;

    selectedHobbies.push({
      id: `custom_${Date.now()}`,
      emoji: "⭐",
      name,
      microAction,
      completions: 0,
    });
    nameEl.value = "";
    actionEl.value = "";
    customDrawerOpen = false;
    document.getElementById("custom-drawer").classList.add("hidden");
    document.getElementById("step2-error").textContent = "";
    renderStep2();
  });

  document.getElementById("onboard-perm-btn").addEventListener("click", async () => {
    const granted = await requestRequiredHostPermissions();
    if (granted) {
      hasHostPerm = true;
      await sendRuntimeMessage({ type: "SYNC_RULES" });
      sendRuntimeMessage({ type: "SYNC_BLOCKLISTS_NOW" }).catch(() => {});
      renderStep4();
    }
  });

  document.getElementById("finish-btn").addEventListener("click", async () => {
    if (selectedHobbies.length === 0) {
      setStep(2);
      document.getElementById("step2-error").textContent = t(
        "selectAtLeastOne",
        activeLang
      );
      return;
    }

    await updateState((curr) => {
      const targetHobbyId = selectedHobbyId || selectedHobbies[0].id;
      const existingProfiles = normalizeIfThenProfiles(
        curr.ifThenProfiles,
        curr.ifThenPlan,
        selectedHobbies
      );
      const hasAny = existingProfiles.some((p) => p.triggerKey === "any");
      const updatedProfiles = hasAny
        ? existingProfiles.map((p) =>
            p.triggerKey === "any"
              ? { ...p, triggerContext: selectedContext, hobbyId: targetHobbyId }
              : p
          )
        : [
            {
              id: "ifthen_default",
              triggerKey: "any",
              triggerContext: selectedContext,
              hobbyId: targetHobbyId,
            },
            ...existingProfiles,
          ];
      return {
        ...curr,
        onboardingCompleted: true,
        hobbies: selectedHobbies,
        ifThenProfiles: updatedProfiles,
        ifThenPlan: syncLegacyIfThenPlan(updatedProfiles, curr.ifThenPlan),
      };
    });

    await sendRuntimeMessage({ type: "SYNC_RULES" });
    window.location.href = "dashboard.html";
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
      selectedHobbies = selectedHobbies.map((h) => {
        const preset = HOBBY_PRESETS.find((p) => p.id === h.id);
        if (!preset) return h;
        return {
          ...h,
          name: pickLocalized(preset.name, activeLang),
          microAction: pickLocalized(preset.microAction, activeLang),
        };
      });
      // Re-localize default context if it matches one of IF_THEN_CONTEXTS
      const matchedCtx = IF_THEN_CONTEXTS.find(
        (c) => c.label.en === selectedContext || c.label.vi === selectedContext
      );
      if (matchedCtx) {
        selectedContext = pickLocalized(matchedCtx.label, activeLang);
      }
      renderTexts();
    });
  });
}

init();
