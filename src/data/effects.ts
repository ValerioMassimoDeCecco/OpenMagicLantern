import type { EffectCategory, EffectItem } from '../types';

function inferGradient(nameEn: string, nameIt: string): {
  previewGradient: string;
  animation: 'shift' | 'reverse' | 'strobe';
} {
  const n = `${nameEn} ${nameIt}`.toLowerCase();
  const animation: 'shift' | 'reverse' | 'strobe' =
    n.includes('strobe') || n.includes('stroboscop') || n.includes('flash') || n.includes('lightning') || n.includes('fulmine') || n.includes('alarm') || n.includes('allarme') || n.includes('warnning')
      ? 'strobe'
      : n.includes('back') || n.includes('indietro')
        ? 'reverse'
        : 'shift';

  if (n.includes('7-color') || n.includes('sette colori') || n.includes('rainbow') || n.includes('arcobaleno') || n.includes('magic') || n.includes('auto play') || n.includes('ciclo') || n.includes('disco') || n.includes('party') || n.includes('festa') || n.includes('dazzle') || n.includes('scintillio') || n.includes('firework') || n.includes('fuochi') || n.includes('birthday') || n.includes('compleanno') || n.includes('christmas') || n.includes('natale') || n.includes('multicolore')) {
    return {
      previewGradient: 'linear-gradient(90deg, #ff3b30, #ff9500, #ffcc00, #34c759, #00c7be, #007aff, #af52de, #ff3b30)',
      animation,
    };
  }
  if (n.includes('r-g-b') || n.includes('rosso-verde-blu')) {
    return {
      previewGradient: 'linear-gradient(90deg, #ef4444, #22c55e, #3b82f6, #ef4444)',
      animation,
    };
  }
  if (n.includes('y-c-p') || n.includes('giallo-ciano-viola')) {
    return {
      previewGradient: 'linear-gradient(90deg, #eab308, #06b6d4, #a855f7, #eab308)',
      animation,
    };
  }
  if (n.includes('b-p-c-y') || n.includes('blu-viola-ciano-giallo')) {
    return {
      previewGradient: 'linear-gradient(90deg, #3b82f6, #a855f7, #06b6d4, #eab308, #3b82f6)',
      animation,
    };
  }
  if (n.includes('b-g-c-y') || n.includes('blu-verde-ciano-giallo')) {
    return {
      previewGradient: 'linear-gradient(90deg, #3b82f6, #22c55e, #06b6d4, #eab308, #3b82f6)',
      animation,
    };
  }
  if (n.includes('r-y') || n.includes('rosso-giallo') || n.includes('sunrise') || n.includes('alba') || n.includes('sunset') || n.includes('tramonto') || n.includes('fire') || n.includes('fuoco') || n.includes('candle') || n.includes('candela')) {
    return {
      previewGradient: 'linear-gradient(90deg, #ef4444, #f97316, #facc15, #ef4444)',
      animation,
    };
  }
  if (n.includes('r-p') || n.includes('rosso-viola') || n.includes('romantic') || n.includes('valentine') || n.includes('san valentino')) {
    return {
      previewGradient: 'linear-gradient(90deg, #f43f5e, #ec4899, #a855f7, #f43f5e)',
      animation,
    };
  }
  if (n.includes('g-c') || n.includes('verde-ciano') || n.includes('forest') || n.includes('foresta')) {
    return {
      previewGradient: 'linear-gradient(90deg, #16a34a, #10b981, #06b6d4, #16a34a)',
      animation,
    };
  }
  if (n.includes('g-y') || n.includes('verde-giallo') || n.includes('r-g') || n.includes('rosso-verde')) {
    return {
      previewGradient: 'linear-gradient(90deg, #22c55e, #eab308, #ef4444, #22c55e)',
      animation,
    };
  }
  if (n.includes('g-b') || n.includes('verde-blu') || n.includes('ocean') || n.includes('oceano')) {
    return {
      previewGradient: 'linear-gradient(90deg, #0ea5e9, #14b8a6, #2563eb, #0ea5e9)',
      animation,
    };
  }
  if (n.includes('b-p') || n.includes('blu-viola') || n.includes('starry') || n.includes('stellato') || n.includes('sleep') || n.includes('sonno')) {
    return {
      previewGradient: 'linear-gradient(90deg, #1e3a8a, #6366f1, #a855f7, #1e3a8a)',
      animation,
    };
  }
  if (n.includes('y-b') || n.includes('giallo-blu')) {
    return {
      previewGradient: 'linear-gradient(90deg, #facc15, #3b82f6, #facc15)',
      animation,
    };
  }
  if (n.includes('y-c') || n.includes('giallo-ciano')) {
    return {
      previewGradient: 'linear-gradient(90deg, #facc15, #06b6d4, #facc15)',
      animation,
    };
  }
  if (n.includes('c-p') || n.includes('ciano-viola')) {
    return {
      previewGradient: 'linear-gradient(90deg, #06b6d4, #a855f7, #06b6d4)',
      animation,
    };
  }
  if (n.includes('hallow')) {
    return {
      previewGradient: 'linear-gradient(90deg, #f97316, #581c87, #f97316)',
      animation,
    };
  }
  if (n.includes('snow') || n.includes('neve') || n.includes('reading') || n.includes('lettura') || n.includes('working') || n.includes('lavoro') || n.includes('wedding') || n.includes('matrimonio') || n.includes('gentle') || n.includes('delicato')) {
    return {
      previewGradient: 'linear-gradient(90deg, #e2e8f0, #f8fafc, #bae6fd, #e2e8f0)',
      animation,
    };
  }
  if (n.includes('w-r') || n.includes('r-w') || n.includes('rosso')) {
    return {
      previewGradient: 'linear-gradient(90deg, #ef4444, #fca5a5, #b91c1c, #ef4444)',
      animation,
    };
  }
  if (n.includes('w-g') || n.includes('g-w') || n.includes('verde') || n.includes('green')) {
    return {
      previewGradient: 'linear-gradient(90deg, #22c55e, #86efac, #15803d, #22c55e)',
      animation,
    };
  }
  if (n.includes('w-b') || n.includes('b-w') || n.includes('blu') || n.includes('blue')) {
    return {
      previewGradient: 'linear-gradient(90deg, #3b82f6, #93c5fd, #1d4ed8, #3b82f6)',
      animation,
    };
  }
  if (n.includes('w-y') || n.includes('y-w') || n.includes('giallo') || n.includes('yellow')) {
    return {
      previewGradient: 'linear-gradient(90deg, #facc15, #fef08a, #ca8a04, #facc15)',
      animation,
    };
  }
  if (n.includes('w-c') || n.includes('c-w') || n.includes('ciano') || n.includes('cyan') || n.includes('water') || n.includes('acqua')) {
    return {
      previewGradient: 'linear-gradient(90deg, #06b6d4, #67e8f9, #0e7490, #06b6d4)',
      animation,
    };
  }
  if (n.includes('w-p') || n.includes('p-w') || n.includes('viola') || n.includes('purple')) {
    return {
      previewGradient: 'linear-gradient(90deg, #a855f7, #d8b4fe, #7e22ce, #a855f7)',
      animation,
    };
  }
  if (n.includes('white') || n.includes('bianc')) {
    return {
      previewGradient: 'linear-gradient(90deg, #94a3b8, #f8fafc, #94a3b8)',
      animation,
    };
  }
  if (n.includes('red') || n.includes('alarm') || n.includes('allarme') || n.includes('warnning')) {
    return {
      previewGradient: 'linear-gradient(90deg, #991b1b, #ef4444, #991b1b)',
      animation,
    };
  }
  return {
    previewGradient: 'linear-gradient(90deg, #00ffcf, #38bdf8, #818cf8, #00ffcf)',
    animation,
  };
}

function buildEffects(
  itNames: string[],
  enNames: string[],
  commands: number[]
): EffectItem[] {
  return commands.map((command, idx) => {
    const nameIt = itNames[idx] ?? enNames[idx] ?? `Effetto ${idx + 1}`;
    const nameEn = enNames[idx] ?? itNames[idx] ?? `Effect ${idx + 1}`;
    const { previewGradient, animation } = inferGradient(nameEn, nameIt);
    return {
      id: idx + 1,
      command,
      nameIt,
      nameEn,
      previewGradient,
      animation,
    };
  });
}

export const EFFECT_CATEGORIES: EffectCategory[] = [
  {
    id: 0,
    key: 'basic',
    labelIt: 'Base',
    labelEn: 'Basic',
    effects: buildEffects(
      [
        'Ciclo automatico',
        'Arcobaleno in avanti',
        "Arcobaleno all'indietro",
        'Energia multicolore',
        'Salto sette colori',
        'Salto Rosso-Verde-Blu',
        'Salto Giallo-Ciano-Viola',
        'Stroboscopio sette colori',
        'Stroboscopio Rosso-Verde-Blu',
        'Stroboscopio Giallo-Ciano-Viola',
        'Graduale sette colori',
        'Graduale Rosso-Giallo',
        'Graduale Rosso-Viola',
        'Graduale Verde-Ciano',
        'Graduale Verde-Giallo',
        'Graduale Blu-Viola',
        'Scorrimento rosso',
        'Scorrimento verde',
        'Scorrimento blu',
        'Scorrimento giallo',
        'Scorrimento ciano',
        'Scorrimento viola',
        'Scorrimento bianco',
        'Corsa sette colori',
        "Corsa sette colori all'indietro",
        'Corsa Rosso-Verde-Blu',
        "Corsa Rosso-Verde-Blu all'indietro",
        'Corsa Giallo-Ciano-Viola',
        "Corsa Giallo-Ciano-Viola all'indietro",
        'Onda sette colori',
        "Onda sette colori all'indietro",
        'Onda Rosso-Verde-Blu',
        "Onda Rosso-Verde-Blu all'indietro",
        'Onda Giallo-Ciano-Viola',
        "Onda Giallo-Ciano-Viola all'indietro",
        'Lampo sette colori',
        "Lampo sette colori all'indietro",
        'Lampo Rosso-Verde-Blu',
        "Lampo Rosso-Verde-Blu all'indietro",
        'Lampo Giallo-Ciano-Viola',
        "Lampo Giallo-Ciano-Viola all'indietro",
        'Lampo sette colori chiusura',
        'Lampo sette colori apertura',
        'Lampo Rosso-Verde-Blu chiusura',
        'Lampo Rosso-Verde-Blu apertura',
        'Lampo Giallo-Ciano-Viola chiusura',
        'Lampo Giallo-Ciano-Viola apertura',
      ],
      [
        'Auto Play',
        'Magic Forward',
        'Magic Back',
        '7-Color Energy',
        '7-Color Jump',
        'R-G-B Jump',
        'Y-C-P Jump',
        '7-Color Strobe',
        'R-G-B Strobe',
        'Y-C-P Strobe',
        '7-Color Gradual',
        'R-Y Gradual',
        'R-P Gradual',
        'G-C Gradual',
        'G-Y Gradual',
        'B-P Gradual',
        'Red Marquee',
        'Green Marquee',
        'Blue Marquee',
        'Yellow Marquee',
        'Cyan Marquee',
        'Purple Marquee',
        'White Marquee',
        '7-Color Race',
        '7-Color Race Back',
        'R-G-B Race',
        'R-G-B Race Back',
        'Y-C-P Race',
        'Y-C-P Race Back',
        '7-Color Wave',
        '7-Color Wave Back',
        'R-G-B Wave',
        'R-G-B Wave Back',
        'Y-C-P Wave',
        'Y-C-P Wave Back',
        '7-Color Flush',
        '7-Color Flush Back',
        'R-G-B Flush',
        'R-G-B Flush Back',
        'Y-C-P Flush',
        'Y-C-P Flush Back',
        '7-Color Flush Close',
        '7-Color Flush Open',
        'R-G-B Flush Close',
        'R-G-B Flush Open',
        'Y-C-P Flush Close',
        'Y-C-P Flush Open',
      ],
      [
        0, 1, 2, 212, 193, 194, 195, 196, 197, 198, 199, 200, 201, 202, 203, 204, 205, 206, 207,
        208, 209, 210, 211, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 181, 182, 183, 184,
        185, 186, 187, 188, 189, 190, 191, 192,
      ]
    ),
  },
  {
    id: 1,
    key: 'curtain',
    labelIt: 'Apri/Chiudi',
    labelEn: 'Curtain',
    effects: buildEffects(
      [
        'Chiusura sette colori',
        'Apertura sette colori',
        'Chiusura Rosso-Verde-Blu',
        'Apertura Rosso-Verde-Blu',
        'Chiusura Giallo-Ciano-Viola',
        'Apertura Giallo-Ciano-Viola',
        'Chiusura rossa',
        'Apertura rossa',
        'Chiusura verde',
        'Apertura verde',
        'Chiusura blu',
        'Apertura blu',
        'Chiusura gialla',
        'Apertura gialla',
        'Chiusura ciano',
        'Apertura ciano',
        'Chiusura viola',
        'Apertura viola',
        'Chiusura bianca',
        'Apertura bianca',
      ],
      [
        '7-Color Close',
        '7-Color Open',
        'R-G-B Close',
        'R-G-B Open',
        'Y-C-P Close',
        'Y-C-P Open',
        'Red Close',
        'Red Open',
        'Green Close',
        'Green Open',
        'Blue Close',
        'Blue Open',
        'Yellow Close',
        'Yellow Open',
        'Cyan Close',
        'Cyan Open',
        'Purple Close',
        'Purple Open',
        'White Close',
        'White Open',
      ],
      [57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76]
    ),
  },
  {
    id: 2,
    key: 'trans',
    labelIt: 'Transizione',
    labelEn: 'Trans',
    effects: buildEffects(
      [
        'Transizione sette colori',
        "Transizione sette colori all'indietro",
        'Transizione Rosso-Verde-Blu',
        "Transizione Rosso-Verde-Blu all'indietro",
        'Transizione Giallo-Ciano-Viola',
        "Transizione Giallo-Ciano-Viola all'indietro",
        'Sei colori verso rosso',
        "Sei colori verso rosso all'indietro",
        'Sei colori verso verde',
        "Sei colori verso verde all'indietro",
        'Sei colori verso blu',
        "Sei colori verso blu all'indietro",
        'Sei colori verso ciano',
        "Sei colori verso ciano all'indietro",
        'Sei colori verso giallo',
        "Sei colori verso giallo all'indietro",
        'Sei colori verso viola',
        "Sei colori verso viola all'indietro",
        'Sei colori verso bianco',
        "Sei colori verso bianco all'indietro",
      ],
      [
        '7-Color Trans',
        '7-Color Trans Back',
        'R-G-B Trans',
        'R-G-B Trans Back',
        'Y-C-P Trans',
        'Y-C-P Trans Back',
        '6-Color to Red',
        '6-Color to Red Back',
        '6-Color to Green',
        '6-Color to Green Back',
        '6-Color to Blue',
        '6-Color to Blue Back',
        '6-Color to Cyan',
        '6-Color to Cyan Back',
        '6-Color to Yellow',
        '6-Color to Yellow Back',
        '6-Color to Purple',
        '6-Color to Purple Back',
        '6-Color to White',
        '6-Color to White Back',
      ],
      [3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22]
    ),
  },
  {
    id: 3,
    key: 'water',
    labelIt: 'Acqua',
    labelEn: 'Water',
    effects: buildEffects(
      [
        'Acqua sette colori',
        "Acqua sette colori all'indietro",
        'Acqua Rosso-Verde-Blu',
        "Acqua Rosso-Verde-Blu all'indietro",
        'Acqua Giallo-Ciano-Viola',
        "Acqua Giallo-Ciano-Viola all'indietro",
        'Acqua Rosso-Verde',
        "Acqua Rosso-Verde all'indietro",
        'Acqua Verde-Blu',
        "Acqua Verde-Blu all'indietro",
        'Acqua Giallo-Blu',
        "Acqua Giallo-Blu all'indietro",
        'Acqua Giallo-Ciano',
        "Acqua Giallo-Ciano all'indietro",
        'Acqua Ciano-Viola',
        "Acqua Ciano-Viola all'indietro",
        'Acqua bianca',
        "Acqua bianca all'indietro",
      ],
      [
        '7-Color Water',
        '7-Color Water Back',
        'R-G-B Water',
        'R-G-B Water Back',
        'Y-C-P Water',
        'Y-C-P Water Back',
        'R-G Water',
        'R-G Water Back',
        'G-B Water',
        'G-B Water Back',
        'Y-B Water',
        'Y-B Water Back',
        'Y-C Water',
        'Y-C Water Back',
        'C-P Water',
        'C-P Water Back',
        'White Water',
        'White Water Back',
      ],
      [39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56]
    ),
  },
  {
    id: 4,
    key: 'flow',
    labelIt: 'Flusso',
    labelEn: 'Flow',
    effects: buildEffects(
      [
        'Flusso Bianco-Rosso-Bianco',
        "Flusso Bianco-Rosso-Bianco all'indietro",
        'Flusso Bianco-Verde-Bianco',
        "Flusso Bianco-Verde-Bianco all'indietro",
        'Flusso Bianco-Blu-Bianco',
        "Flusso Bianco-Blu-Bianco all'indietro",
        'Flusso Bianco-Giallo-Bianco',
        "Flusso Bianco-Giallo-Bianco all'indietro",
        'Flusso Bianco-Ciano-Bianco',
        "Flusso Bianco-Ciano-Bianco all'indietro",
        'Flusso Bianco-Viola-Bianco',
        "Flusso Bianco-Viola-Bianco all'indietro",
        'Flusso Rosso-Bianco-Rosso',
        "Flusso Rosso-Bianco-Rosso all'indietro",
        'Flusso Verde-Bianco-Verde',
        "Flusso Verde-Bianco-Verde all'indietro",
        'Flusso Blu-Bianco-Blu',
        "Flusso Blu-Bianco-Blu all'indietro",
        'Flusso Giallo-Bianco-Giallo',
        "Flusso Giallo-Bianco-Giallo all'indietro",
        'Flusso Ciano-Bianco-Ciano',
        "Flusso Ciano-Bianco-Ciano all'indietro",
        'Flusso Viola-Bianco-Viola',
        "Flusso Viola-Bianco-Viola all'indietro",
      ],
      [
        'W-R-W Flow',
        'W-R-W Flow Back',
        'W-G-W Flow',
        'W-G-W Flow Back',
        'W-B-W Flow',
        'W-B-W Flow Back',
        'W-Y-W Flow',
        'W-Y-W Flow Back',
        'W-C-W Flow',
        'W-C-W Flow Back',
        'W-P-W Flow',
        'W-P-W Flow Back',
        'R-W-R Flow',
        'R-W-R Flow Back',
        'G-W-G Flow',
        'G-W-G Flow Back',
        'B-W-B Flow',
        'B-W-B Flow Back',
        'Y-W-Y Flow',
        'Y-W-Y Flow Back',
        'C-W-C Flow',
        'C-W-C Flow Back',
        'P-W-P Flow',
        'P-W-P Flow Back',
      ],
      [
        143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 154, 155, 156, 157, 158, 159, 160,
        161, 162, 163, 164, 165, 166,
      ]
    ),
  },
  {
    id: 5,
    key: 'tail',
    labelIt: 'Scia',
    labelEn: 'Tail',
    effects: buildEffects(
      [
        'Scia sette colori',
        "Scia sette colori all'indietro",
        'Scia rossa',
        "Scia rossa all'indietro",
        'Scia verde',
        "Scia verde all'indietro",
        'Scia blu',
        "Scia blu all'indietro",
        'Scia gialla',
        "Scia gialla all'indietro",
        'Scia ciano',
        "Scia ciano all'indietro",
        'Scia viola',
        "Scia viola all'indietro",
        'Scia bianca',
        "Scia bianca all'indietro",
      ],
      [
        '7-Color Tail',
        '7-Color Tail Back',
        'Red Tail',
        'Red Tail Back',
        'Green Tail',
        'Green Tail Back',
        'Blue Tail',
        'Blue Tail Back',
        'Yellow Tail',
        'Yellow Tail Back',
        'Cyan Tail',
        'Cyan Tail Back',
        'Purple Tail',
        'Purple Tail Back',
        'White Tail',
        'White Tail Back',
      ],
      [23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38]
    ),
  },
  {
    id: 6,
    key: 'run',
    labelIt: 'Corsa',
    labelEn: 'Run',
    effects: buildEffects(
      [
        'Corsa rossa',
        'Corsa verde',
        'Corsa blu',
        'Corsa gialla',
        'Corsa ciano',
        'Corsa viola',
        'Corsa bianca',
        'Corsa sette colori',
        'Corsa Rosso-Verde-Blu',
        'Corsa Giallo-Ciano-Viola',
        'Corsa Blu-Viola-Ciano-Giallo',
        'Corsa Blu-Verde-Ciano-Giallo',
        'Punto rosso in corsa bianca',
        'Punto verde in corsa rossa',
        'Punto blu in corsa verde',
        'Punto giallo in corsa blu',
        'Punto ciano in corsa gialla',
        'Punto viola in corsa ciano',
        'Punto bianco in corsa viola',
        'Punto bianco in corsa rossa',
        'Sette colori in corsa rossa',
        'Sette colori in corsa verde',
        'Sette colori in corsa blu',
        'Sette colori in corsa gialla',
        'Sette colori in corsa ciano',
        'Sette colori in corsa viola',
        'Sette colori in corsa bianca',
        'Punto verde in corsa blu',
        'Punto verde in corsa rossa (alt)',
        'Punto rosso in corsa blu',
        'Punto ciano in corsa gialla (alt)',
        'Punto giallo in corsa viola',
        'Punto bianco in corsa gialla',
        'Punto giallo in corsa bianca',
      ],
      [
        'Red Running',
        'Green Running',
        'Blue Running',
        'Yellow Running',
        'Cyan Running',
        'Purple Running',
        'White Running',
        '7-Color Running',
        'R-G-B Running',
        'Y-C-P Running',
        'B-P-C-Y Running',
        'B-G-C-Y Running',
        'Red-Dot in White Running',
        'Green-Dot in Red Running',
        'Blue-Dot in Green Running',
        'Yellow-Dot in Blue Running',
        'Cyan-Dot in Yellow Running',
        'Purple-Dot in Cyan Running',
        'White-Dot in Purple Running',
        'White-Dot in Red Running',
        '7-Color in Red Running',
        '7-Color in Green Running',
        '7-Color in Blue Running',
        '7-Color in Yellow Running',
        '7-Color in Cyan Running',
        '7-Color in Purple Running',
        '7-Color in White Running',
        'Green-Dot in Blue Running',
        'Green-Dot in Red Running (alt)',
        'Red-Dot in Blue Running',
        'Cyan-Dot in Yellow Running (alt)',
        'Yellow-Dot in Purple Running',
        'White-Dot in Yellow Running',
        'Yellow-Dot in White Running',
      ],
      [
        89, 91, 93, 95, 97, 99, 101, 103, 105, 107, 109, 111, 113, 115, 117, 119, 121, 123, 125,
        127, 129, 131, 133, 135, 137, 139, 141, 167, 169, 171, 173, 175, 177, 179,
      ]
    ),
  },
  {
    id: 7,
    key: 'runback',
    labelIt: "Corsa all'indietro",
    labelEn: 'RunBack',
    effects: buildEffects(
      [
        "Corsa rossa all'indietro",
        "Corsa verde all'indietro",
        "Corsa blu all'indietro",
        "Corsa gialla all'indietro",
        "Corsa ciano all'indietro",
        "Corsa viola all'indietro",
        "Corsa bianca all'indietro",
        "Corsa sette colori all'indietro",
        "Corsa Rosso-Verde-Blu all'indietro",
        "Corsa Giallo-Ciano-Viola all'indietro",
        "Corsa Blu-Viola-Ciano-Giallo all'indietro",
        "Corsa Blu-Verde-Ciano-Giallo all'indietro",
        "Punto rosso in corsa bianca all'indietro",
        "Punto verde in corsa rossa all'indietro",
        "Punto blu in corsa verde all'indietro",
        "Punto giallo in corsa blu all'indietro",
        "Punto ciano in corsa gialla all'indietro",
        "Punto viola in corsa ciano all'indietro",
        "Punto bianco in corsa viola all'indietro",
        "Punto bianco in corsa rossa all'indietro",
        "Sette colori in corsa rossa all'indietro",
        "Sette colori in corsa verde all'indietro",
        "Sette colori in corsa blu all'indietro",
        "Sette colori in corsa gialla all'indietro",
        "Sette colori in corsa ciano all'indietro",
        "Sette colori in corsa viola all'indietro",
        "Sette colori in corsa bianca all'indietro",
        "Punto verde in corsa blu all'indietro",
        "Punto verde in corsa rossa all'indietro (alt)",
        "Punto rosso in corsa blu all'indietro",
        "Punto ciano in corsa gialla all'indietro (alt)",
        "Punto giallo in corsa viola all'indietro",
        "Punto bianco in corsa gialla all'indietro",
        "Punto giallo in corsa bianca all'indietro",
      ],
      [
        'Red Run Back',
        'Green Run Back',
        'Blue Run Back',
        'Yellow Run Back',
        'Cyan Run Back',
        'Purple Run Back',
        'White Run Back',
        '7-Color Run Back',
        'R-G-B Run Back',
        'Y-C-P Run Back',
        'B-P-C-Y Run Back',
        'B-G-C-Y Run Back',
        'Red-Dot in White Run Back',
        'Green-Dot in Red Run Back',
        'Blue-Dot in Green Run Back',
        'Yellow-Dot in Blue Run Back',
        'Cyan-Dot in Yellow Run Back',
        'Purple-Dot in Cyan Run Back',
        'White-Dot in Purple Run Back',
        'White-Dot in Red Run Back',
        '7-Color in Red Run Back',
        '7-Color in Green Run Back',
        '7-Color in Blue Run Back',
        '7-Color in Yellow Run Back',
        '7-Color in Cyan Run Back',
        '7-Color in Purple Run Back',
        '7-Color in White Run Back',
        'Green-Dot in Blue Run Back',
        'Green-Dot in Red Run Back (alt)',
        'Red-Dot in Blue Run Back',
        'Cyan-Dot in Yellow Run Back (alt)',
        'Yellow-Dot in Purple Run Back',
        'White-Dot in Yellow Run Back',
        'Yellow-Dot in White Run Back',
      ],
      [
        90, 92, 94, 96, 98, 100, 102, 104, 106, 108, 110, 112, 114, 116, 118, 120, 122, 124, 126,
        128, 130, 132, 134, 136, 138, 140, 142, 168, 170, 172, 174, 176, 178, 180,
      ]
    ),
  },
  {
    id: 8,
    key: 'scenes',
    labelIt: 'Altri',
    labelEn: 'Scenes',
    effects: buildEffects(
      [
        'Alba',
        'Tramonto',
        'Compleanno',
        'Luce di candela',
        "Fuochi d'artificio",
        'Festa',
        'Incontro',
        'Cielo stellato',
        'Romantico',
        'Disco',
        'Arcobaleno',
        'Film',
        'Natale',
        'Flusso continuo',
        'Sonno',
        'Oceano',
        'Foresta',
        'Lettura',
        'Lavoro',
        'Scintillio',
        'Delicato',
        'Matrimonio',
        'Neve',
        'Fuoco',
        'Fulmine',
        'San Valentino',
        'Halloween',
        'Allarme',
      ],
      [
        'Sunrise',
        'Sunset',
        'Birthday',
        'Candlelight',
        'Fireworks',
        'Party',
        'Dating',
        'Starry sky',
        'Romantic',
        'Disco',
        'Rainbow',
        'Movie',
        'Christmas',
        'Flowing',
        'Sleeping',
        'Ocean',
        'Forest',
        'Reading',
        'Working',
        'Dazzle',
        'Gentle',
        'Wedding',
        'Snow',
        'Fire',
        'Lightning',
        "Valentine's Day",
        'Halloween',
        'Warning',
      ],
      [
        1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25,
        26, 27, 28,
      ]
    ),
  },
];

export const TOTAL_EFFECTS_COUNT = EFFECT_CATEGORIES.reduce(
  (sum, c) => sum + c.effects.length,
  0
);
