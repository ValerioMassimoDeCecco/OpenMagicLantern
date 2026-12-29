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
bun install
bun run dev
```

The dev server runs on port `3000`.

## Build & Type Check

```bash
bun run lint
bun run build
```

## Windows EXE (Electron)

```bash
bun run desktop:start   # avvia l'app desktop in locale
bun run build:win       # genera Setup.exe e portable.exe in release-win/
```

## Release di produzione con firma persistente

Il workflow `.github/workflows/release.yml` compila sia il bundle web sia i binari Windows `.exe` (installer NSIS + portable con Electron e supporto Web Bluetooth), genera `SHA256SUMS.txt`, firma i checksum con una chiave GPG persistente e pubblica la GitHub Release con attestazione SLSA/Sigstore (`actions/attest-build-provenance`).

### Configurazione (una sola volta su GitHub)

In **Settings → Secrets and variables → Actions** (oppure nell'environment `production`), aggiungi:

- `RELEASE_GPG_PRIVATE_KEY`: chiave privata GPG esportata in formato ASCII armor (`gpg --armor --export-secret-keys <KEY_ID>`)
- `RELEASE_GPG_PASSPHRASE`: passphrase della chiave (se protetta)
- `WIN_CSC_LINK` *(opzionale)*: certificato Windows `.pfx` codificato in base64 per la firma Authenticode degli `.exe`
- `WIN_CSC_KEY_PASSWORD` *(opzionale)*: password del certificato `.pfx`

### Avvio della release

```bash
git tag v6.11.15
git push origin v6.11.15
```

Oppure avviala manualmente da **Actions → Production Release → Run workflow**.

### Verifica della firma

```bash
gpg --verify SHA256SUMS.txt.asc SHA256SUMS.txt
sha256sum -c SHA256SUMS.txt
```

## Notes

- **Web Bluetooth** requires a compatible browser (Chrome, Edge, or Chromium-based) over HTTPS or `localhost`.
- Zero telemetry: all preferences, saved colors, devices, groups, and schedules are stored locally in `localStorage`.
- The bundled **Figtree** font (400 / 600) is licensed under SIL OFL (`public/fonts/OFL-Figtree.txt`).