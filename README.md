# OpenMagicLantern (React Web App)

Web rewrite of **OpenMagicLantern** — a Bluetooth LED strip controller for ELK / MELK controllers — built with **React 19**, **TypeScript**, **Vite**, and **Tailwind CSS v4**.

## Features

- **Colore**: Interactive HSV color wheel, brightness slider, editable HEX / R / G / B dialog, saved color presets, base swatches, and Bianco mode (`RGB`, `CT`, `W`, `RGBW`) with warm/cold temperature controls.
- **Effetti**: All 9 categories and 213 effects with exact ELK/MELK command bytes, speed slider, and animated strip previews.
- **Musica**: Playback for the 9 bundled MP3 tracks (`public/musics/`) plus local audio file import, seek bar, repeat modes (sequential, repeat one, shuffle), and real-time Web Audio reactivity.
- **Microfono**: Browser microphone capture (`getUserMedia` + `AnalyserNode`) with live amplitude bars in Phone mode, plus External mic controls (on/off, sensitivity, EQ rhythm modes).
- **Timer**: On/Off daily schedules with 7-day repeat toggles and system clock sync (automatically hidden for `MELK-TX` devices).
- **Dispositivi**: Real Web Bluetooth GATT scanning (`0000fff0-...` / `0000fff3-...`), multi-device selection, and custom device groups persisted in `localStorage`.
- **Impostazioni**: Pin order (`RGB`–`BGR`), pixel count (`1–1024`), auto-connect, Material 3 dynamic theme (`Colore delle luci`, `Colori del sistema`, `Fisso`), light/dark/system mode, shake-to-change-color, Italian/English language toggle, instructions, and app info.

## Development

```bash
npm install
npm run dev
```

The dev server runs on port `3000`.

## Build & Type Check

```bash
npm run lint
npm run build
```

## Notes

- **Web Bluetooth** requires a compatible browser (Chrome, Edge, or Chromium-based) over HTTPS or `localhost`.
- Zero telemetry: all preferences, saved colors, devices, groups, and schedules are stored locally in `localStorage`.
- The bundled **Figtree** font (400 / 600) is licensed under SIL OFL (`public/fonts/OFL-Figtree.txt`).