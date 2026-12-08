let sharedCtx = null;

function getAudioContext() {
  try {
    const AudioCtx = globalThis.AudioContext || globalThis.webkitAudioContext;
    if (!AudioCtx) return null;
    if (!sharedCtx) sharedCtx = new AudioCtx();
    return sharedCtx;
  } catch {
    return null;
  }
}

export function unlockAudio() {
  try {
    const ctx = getAudioContext();
    if (ctx && ctx.state === "suspended") {
      ctx.resume().catch(() => {});
    }
  } catch {
    // No-op in restricted contexts
  }
}

function scheduleTone(ctx, freq, durationSec, type, gainPeak, delaySec) {
  const now = ctx.currentTime + delaySec;
  const osc = ctx.createOscillator();
  const harmonic = ctx.createOscillator();
  const gain = ctx.createGain();
  const harmGain = ctx.createGain();

  osc.type = type;
  osc.frequency.setValueAtTime(freq, now);

  harmonic.type = "sine";
  harmonic.frequency.setValueAtTime(freq * 2, now);
  harmGain.gain.setValueAtTime(0.22, now);

  gain.gain.setValueAtTime(0.0001, now);
  gain.gain.exponentialRampToValueAtTime(gainPeak, now + 0.018);
  gain.gain.exponentialRampToValueAtTime(0.0001, now + durationSec);

  osc.connect(gain);
  harmonic.connect(harmGain);
  harmGain.connect(gain);
  gain.connect(ctx.destination);

  osc.start(now);
  harmonic.start(now);
  osc.stop(now + durationSec + 0.02);
  harmonic.stop(now + durationSec + 0.02);
}

function playTone(freq, durationSec = 0.16, type = "sine", gainPeak = 0.18, delaySec = 0) {
  try {
    const ctx = getAudioContext();
    if (!ctx) return;
    if (ctx.state === "suspended") {
      ctx
        .resume()
        .then(() => {
          scheduleTone(ctx, freq, durationSec, type, gainPeak, delaySec);
        })
        .catch(() => {});
      return;
    }
    scheduleTone(ctx, freq, durationSec, type, gainPeak, delaySec);
  } catch {
    // No-op in headless or restricted contexts
  }
}

function vibrateWeb(pattern) {
  try {
    const ua = globalThis.navigator?.userActivation;
    if (ua && !ua.hasBeenActive && !ua.isActive) return;
    if (typeof globalThis.navigator?.vibrate === "function") {
      globalThis.navigator.vibrate(pattern);
    }
  } catch {
    // No-op where Vibration API is unavailable
  }
}

export function playBreathCue(enabled, phase) {
  if (phase === "inhale1") vibrateWeb([55]);
  else if (phase === "inhale2") vibrateWeb([40, 40, 65]);
  else vibrateWeb([45, 35, 65]);

  if (!enabled) return;
  if (phase === "inhale1") {
    playTone(329.63, 0.24, "sine", 0.16);
    playTone(392.0, 0.24, "sine", 0.15, 0.09);
  } else if (phase === "inhale2") {
    playTone(440.0, 0.20, "sine", 0.18);
    playTone(523.25, 0.20, "sine", 0.16, 0.07);
  } else if (phase === "exhale") {
    playTone(329.63, 0.22, "triangle", 0.14);
    playTone(261.63, 0.36, "triangle", 0.15, 0.11);
  }
}

export function playPickupTick(enabled) {
  vibrateWeb([22]);
  if (!enabled) return;
  playTone(659.25, 0.07, "sine", 0.14);
}

export function playBlockSnap(enabled, linesCleared = 0) {
  vibrateWeb(linesCleared > 0 ? [50, 40, 85] : [40]);
  if (!enabled) return;
  playTone(523.25, 0.10, "triangle", 0.19);
  if (linesCleared > 0) {
    playTone(659.25, 0.14, "sine", 0.19, 0.06);
    playTone(783.99, 0.18, "sine", 0.20, 0.12);
    playTone(1046.5, 0.22, "sine", 0.18, 0.19);
  }
}

export function playTapChime(enabled) {
  vibrateWeb([32]);
  if (!enabled) return;
  playTone(587.33, 0.14, "sine", 0.18);
}

export function playVictoryChord(enabled) {
  vibrateWeb([45, 40, 60, 40, 105]);
  if (!enabled) return;
  const notes = [392.0, 493.88, 587.33, 739.99, 783.99];
  notes.forEach((n, idx) => {
    playTone(n, 0.30, "sine", 0.17, idx * 0.07);
  });
}
