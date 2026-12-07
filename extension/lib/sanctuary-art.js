export const PALETTES = {
  sage_forest: {
    id: "sage_forest",
    name: { en: "Sage Forest", vi: "Rừng Xô Thơm" },
    skyTop: "#10211B",
    skyBottom: "#1B3B2E",
    accent: "#5CC995",
    accentSoft: "#A7F3D0",
    glow: "#F2B872",
    tiles: ["#5CC995", "#39A874", "#F2B872", "#74D9A8"],
  },
  amber_lantern: {
    id: "amber_lantern",
    name: { en: "Amber Lantern", vi: "Đèn Lồng Hổ Phách" },
    skyTop: "#241913",
    skyBottom: "#3D291C",
    accent: "#F2B872",
    accentSoft: "#FDE68A",
    glow: "#EA9072",
    tiles: ["#F2B872", "#D97757", "#FBBF24", "#5CC995"],
  },
  midnight_aurora: {
    id: "midnight_aurora",
    name: { en: "Midnight Aurora", vi: "Cực Quang Đêm" },
    skyTop: "#0F172A",
    skyBottom: "#1E293B",
    accent: "#38BDF8",
    accentSoft: "#7DD3FC",
    glow: "#5CC995",
    tiles: ["#38BDF8", "#818CF8", "#5CC995", "#2DD4BF"],
  },
  sakura_dusk: {
    id: "sakura_dusk",
    name: { en: "Sakura Dusk", vi: "Hoàng Hôn Anh Đào" },
    skyTop: "#241827",
    skyBottom: "#3B243E",
    accent: "#F472B6",
    accentSoft: "#FBCFE8",
    glow: "#F2B872",
    tiles: ["#F472B6", "#C084FC", "#F2B872", "#FB7185"],
  },
};

export const SANCTUARY_STAGES = [
  { stage: 0, minXp: 0, name: { en: "Moss Stone", vi: "Phiến Đá Rêu" } },
  { stage: 1, minXp: 60, name: { en: "Warm Lantern", vi: "Đèn Lồng Ấm" } },
  { stage: 2, minXp: 180, name: { en: "Bonsai Sapling", vi: "Mầm Bonsai" } },
  { stage: 3, minXp: 360, name: { en: "Stepping Stones", vi: "Lối Đá Tĩnh Tâm" } },
  { stage: 4, minXp: 600, name: { en: "Glowing Fireflies", vi: "Đom Đóm Đêm" } },
  { stage: 5, minXp: 950, name: { en: "Moonlit Pond", vi: "Hồ Trăng Yên Bình" } },
  { stage: 6, minXp: 1400, name: { en: "Starry Aurora", vi: "Cực Quang Rực Rỡ" } },
];

export function renderSanctuarySvg(stageIndex = 0, paletteId = "sage_forest") {
  const palette = PALETTES[paletteId] || PALETTES.sage_forest;
  const s = Math.max(0, Math.min(6, Number(stageIndex) || 0));

  const aurora = s >= 6
    ? `<path d="M0 78 Q170 28 320 74 T640 58 V124 Q470 86 320 120 T0 112 Z" fill="${palette.accent}" opacity="0.22"/>
       <circle cx="96" cy="52" r="3" fill="#FFFDF9" opacity="0.9"/>
       <circle cx="212" cy="40" r="2.5" fill="#FFFDF9" opacity="0.8"/>
       <circle cx="448" cy="48" r="3" fill="${palette.glow}" opacity="0.9"/>
       <circle cx="566" cy="64" r="2.5" fill="#FFFDF9" opacity="0.8"/>`
    : `<circle cx="140" cy="66" r="2.5" fill="#FFFDF9" opacity="0.5"/>
       <circle cx="490" cy="54" r="2.5" fill="#FFFDF9" opacity="0.5"/>`;

  const pond = s >= 5
    ? `<ellipse cx="470" cy="272" rx="126" ry="34" fill="#2A7B9B" opacity="0.72"/>
       <ellipse cx="470" cy="270" rx="92" ry="18" fill="#7DD3FC" opacity="0.28"/>
       <ellipse cx="494" cy="264" rx="18" ry="8" fill="#FFF4E6" opacity="0.3"/>`
    : "";

  const stones = s >= 3
    ? `<ellipse cx="148" cy="276" rx="34" ry="12" fill="#78716C"/>
       <ellipse cx="218" cy="292" rx="38" ry="13" fill="#57534E"/>
       <ellipse cx="294" cy="284" rx="30" ry="10" fill="#78716C"/>`
    : "";

  const lantern = s >= 1
    ? `<line x1="128" y1="254" x2="128" y2="174" stroke="#8C6239" stroke-width="8" stroke-linecap="round"/>
       <rect x="108" y="136" width="40" height="44" rx="12" fill="${palette.glow}" opacity="0.92"/>
       <circle cx="128" cy="158" r="46" fill="${palette.glow}" opacity="0.18"/>`
    : "";

  const bonsai = s >= 2
    ? `<path d="M320 250 C318 214 338 190 326 154" stroke="#78513A" stroke-width="16" stroke-linecap="round" fill="none"/>
       <path d="M324 198 C294 188 276 170 264 156" stroke="#78513A" stroke-width="10" stroke-linecap="round" fill="none"/>
       <ellipse cx="326" cy="138" rx="66" ry="34" fill="${palette.accent}"/>
       <ellipse cx="262" cy="154" rx="44" ry="26" fill="${palette.accentSoft}" opacity="0.9"/>
       <ellipse cx="378" cy="158" rx="40" ry="22" fill="${palette.accent}" opacity="0.88"/>`
    : "";

  const fireflies = s >= 4
    ? `<circle cx="214" cy="126" r="5" fill="${palette.glow}"/>
       <circle cx="214" cy="126" r="14" fill="${palette.glow}" opacity="0.22"/>
       <circle cx="422" cy="132" r="5" fill="${palette.accentSoft}"/>
       <circle cx="422" cy="132" r="14" fill="${palette.accentSoft}" opacity="0.22"/>
       <circle cx="364" cy="96" r="4" fill="${palette.glow}"/>
       <circle cx="272" cy="212" r="4.5" fill="${palette.glow}"/>`
    : "";

  return `<svg viewBox="0 0 640 320" preserveAspectRatio="xMidYMid meet" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
    <defs>
      <linearGradient id="sanc-sky" x1="0" y1="0" x2="0" y2="320" gradientUnits="userSpaceOnUse">
        <stop offset="0%" stop-color="${palette.skyTop}"/>
        <stop offset="100%" stop-color="${palette.skyBottom}"/>
      </linearGradient>
    </defs>
    <rect width="640" height="320" rx="22" fill="url(#sanc-sky)"/>
    ${aurora}
    <circle cx="520" cy="86" r="34" fill="${palette.glow}" opacity="0.86"/>
    <ellipse cx="320" cy="286" rx="340" ry="64" fill="#1F3A2C"/>
    <ellipse cx="320" cy="258" rx="116" ry="34" fill="#44403C"/>
    <ellipse cx="320" cy="252" rx="92" ry="22" fill="${palette.accent}" opacity="0.45"/>
    ${pond}
    ${stones}
    ${lantern}
    ${bonsai}
    ${fireflies}
  </svg>`;
}
