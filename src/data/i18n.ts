import type { AppLanguage } from '../types';

export interface AppStrings {
  appName: string;
  tabColor: string;
  tabEffects: string;
  tabMusic: string;
  tabMic: string;
  tabTimer: string;
  settings: string;
  devices: string;
  connected: string;
  disconnected: string;
  notConnected: string;
  connectedViaBle: string;
  connecting: string;
  noDevice: string;
  connectedCount: (n: number) => string;
  lightsOn: string;
  lightsOff: string;
  toggleLights: string;
  color: string;
  white: string;
  brightness: string;
  saved: string;
  savedEmpty: string;
  base: string;
  saveColor: string;
  deleteColor: string;
  editColor: string;
  colorTemperature: string;
  whiteIntensity: string;
  warm: string;
  cold: string;
  rgbwHint: string;
  hex: string;
  cancel: string;
  ok: string;
  close: string;
  back: string;
  delete: string;
  rename: string;
  confirm: string;
  speed: string;
  effectsCount: (n: number) => string;
  effectsHint: string;
  musicEmpty: string;
  musicEmptyHint: string;
  chooseTracks: string;
  bundledLibrary: string;
  localTracks: string;
  noMusicSelected: string;
  previous: string;
  next: string;
  play: string;
  pause: string;
  repeatSequential: string;
  repeatOne: string;
  repeatShuffle: string;
  micPhone: string;
  micExternal: string;
  micTapToListen: string;
  micListening: string;
  micStart: string;
  micStop: string;
  micPermissionNeeded: string;
  micSensitivity: string;
  micEq: string;
  micEqEnergic: string;
  micEqRhythm: string;
  micEqSpectrum: string;
  micEqRolling: string;
  micExternalOnOff: string;
  timerOn: string;
  timerOff: string;
  time: string;
  repeat: string;
  syncTime: string;
  timeSynced: string;
  scheduleSaved: string;
  txNoTimerNote: string;
  daysShort: string[];
  daysFull: string[];
  refresh: string;
  selectAll: string;
  newGroup: string;
  groupName: string;
  addGroup: string;
  noDevicesFound: string;
  noDevicesHint: string;
  scanBle: string;
  scanning: string;
  webBleUnsupported: string;
  webBleUnsupportedHint: string;
  nearbyDevices: string;
  recentDevices: string;
  connect: string;
  disconnect: string;
  ledStrip: string;
  connection: string;
  autoConnect: string;
  autoConnectHint: string;
  shake: string;
  shakeHint: string;
  shakeTest: string;
  pinOrder: string;
  totalPixels: string;
  appSection: string;
  theme: string;
  themeLights: string;
  themeLightsHint: string;
  themePhone: string;
  themePhoneHint: string;
  themeFixed: string;
  fixedColor: string;
  modeSystem: string;
  modeLight: string;
  modeDark: string;
  language: string;
  instructions: string;
  about: string;
  version: string;
  privacyNote: string;
  fontLicenseNote: string;
  helpSections: Array<{ title: string; items: string[] }>;
  allGroups: string;
}

const IT: AppStrings = {
  appName: 'Magic Lantern',
  tabColor: 'Colore',
  tabEffects: 'Effetti',
  tabMusic: 'Musica',
  tabMic: 'Microfono',
  tabTimer: 'Timer',
  settings: 'Impostazioni',
  devices: 'Dispositivi',
  connected: 'Connesso',
  disconnected: 'Disconnesso',
  notConnected: 'Non connesso',
  connectedViaBle: 'Connesso via Bluetooth',
  connecting: 'Connessione…',
  noDevice: 'Nessun dispositivo',
  connectedCount: (n) => `${n} connessi`,
  lightsOn: 'Luci accese',
  lightsOff: 'Luci spente',
  toggleLights: 'Attiva o disattiva luci',
  color: 'Colore',
  white: 'Bianco',
  brightness: 'Luminosità',
  saved: 'Salvati',
  savedEmpty: 'Salva un colore per ritrovarlo qui',
  base: 'Base',
  saveColor: 'Salva colore',
  deleteColor: 'Elimina colore',
  editColor: 'Modifica colore',
  colorTemperature: 'Temperatura colore',
  whiteIntensity: 'Intensità bianco',
  warm: 'Caldo',
  cold: 'Freddo',
  rgbwHint: 'Controlla i canali RGB, bianco e temperatura.',
  hex: 'HEX',
  cancel: 'Annulla',
  ok: 'OK',
  close: 'Chiudi',
  back: 'Indietro',
  delete: 'Elimina',
  rename: 'Rinomina',
  confirm: 'Conferma',
  speed: 'Velocità',
  effectsCount: (n) => `${n} effetti`,
  effectsHint: 'Seleziona un effetto per inviarlo alla striscia LED',
  musicEmpty: 'Nessun brano',
  musicEmptyHint: 'Scegli i brani da riprodurre con le luci.',
  chooseTracks: 'Scegli brani',
  bundledLibrary: 'Libreria inclusa',
  localTracks: 'Brani locali',
  noMusicSelected: 'Nessun brano selezionato',
  previous: 'Precedente',
  next: 'Successivo',
  play: 'Riproduci',
  pause: 'Pausa',
  repeatSequential: 'Sequenziale',
  repeatOne: 'Ripeti brano',
  repeatShuffle: 'Casuale',
  micPhone: 'Telefono',
  micExternal: 'Esterno',
  micTapToListen: 'Tocca per ascoltare',
  micListening: 'In ascolto',
  micStart: 'Avvia ascolto',
  micStop: 'Ferma ascolto',
  micPermissionNeeded: 'Serve il permesso per il microfono del browser per rilevare il volume.',
  micSensitivity: 'Sensibilità',
  micEq: 'Modalità ritmica',
  micEqEnergic: 'Energico',
  micEqRhythm: 'Ritmo',
  micEqSpectrum: 'Spettro',
  micEqRolling: 'Scorrevole',
  micExternalOnOff: 'Microfono esterno',
  timerOn: 'Accensione',
  timerOff: 'Spegnimento',
  time: 'Orario',
  repeat: 'Ripeti',
  syncTime: 'Sincronizza ora',
  timeSynced: 'Orario di sistema inviato',
  scheduleSaved: 'Programmazione salvata',
  txNoTimerNote: 'Alcuni dispositivi MELK-TX non supportano il timer.',
  daysShort: ['L', 'M', 'M', 'G', 'V', 'S', 'D'],
  daysFull: ['Lunedì', 'Martedì', 'Mercoledì', 'Giovedì', 'Venerdì', 'Sabato', 'Domenica'],
  refresh: 'Aggiorna',
  selectAll: 'Seleziona tutti',
  newGroup: 'Nuovo gruppo',
  groupName: 'Nome gruppo',
  addGroup: 'Aggiungi gruppo',
  noDevicesFound: 'Nessun dispositivo trovato',
  noDevicesHint: 'Cerca una striscia LED MELK o JSY-BT5V tramite Bluetooth.',
  scanBle: 'Cerca dispositivi',
  scanning: 'Ricerca…',
  webBleUnsupported: 'Web Bluetooth non disponibile',
  webBleUnsupportedHint: 'Usa Chrome, Edge o un browser compatibile su HTTPS per collegare strisce BLE reali.',
  nearbyDevices: 'I miei dispositivi',
  recentDevices: 'Dispositivi recenti',
  connect: 'Connetti',
  disconnect: 'Disconnetti',
  ledStrip: 'Striscia LED',
  connection: 'Connessione',
  autoConnect: 'Connessione automatica',
  autoConnectHint: 'Riconnette automaticamente l’ultimo dispositivo utilizzato.',
  shake: 'Agita',
  shakeHint: 'Cambia colore a ogni scuotimento del dispositivo.',
  shakeTest: 'Prova cambio colore',
  pinOrder: 'Ordine pin',
  totalPixels: 'Numero pixel',
  appSection: 'App',
  theme: 'Tema',
  themeLights: 'Colore delle luci',
  themeLightsHint: 'Derivato dinamicamente dal colore selezionato.',
  themePhone: 'Colori del sistema',
  themePhoneHint: 'Palette neutra adattata al tema chiaro o scuro.',
  themeFixed: 'Fisso',
  fixedColor: 'Colore tema fisso',
  modeSystem: 'Sistema',
  modeLight: 'Chiaro',
  modeDark: 'Scuro',
  language: 'Lingua',
  instructions: 'Istruzioni',
  about: 'Informazioni',
  version: 'Versione',
  privacyNote: 'Nessuna telemetria o tracciamento: tutti i dati restano nel browser.',
  fontLicenseNote: 'Font Bricolage Grotesque Variable distribuito in locale tramite @fontsource-variable.',
  allGroups: 'Tutti',
  helpSections: [
    {
      title: 'Colore',
      items: [
        'Scorri o tocca la ruota dei colori per regolare tonalità e saturazione.',
        'Tocca il codice HEX per aprire la regolazione manuale di HEX, R, G e B.',
        'Usa lo slider Luminosità e salva fino a 6 colori preferiti.',
        'Passa a Bianco per controllare RGB, temperatura colore (CT), canale W e RGBW.',
      ],
    },
    {
      title: 'Effetti',
      items: [
        'Scorri le categorie per esplorare tutti i 213 effetti ELK/MELK.',
        'Seleziona un effetto e regola la velocità con lo slider dedicato.',
      ],
    },
    {
      title: 'Musica',
      items: [
        'Riproduci i brani inclusi oppure importa file audio dal tuo dispositivo.',
        'L’ampiezza sonora regola in tempo reale luminosità e colore delle luci.',
      ],
    },
    {
      title: 'Microfono',
      items: [
        'In modalità Telefono usa il microfono locale per reagire ai suoni dell’ambiente.',
        'In modalità Esterno controlla il microfono integrato nel controller LED, sensibilità e modalità ritmica.',
      ],
    },
    {
      title: 'Timer',
      items: [
        'Imposta accensione e spegnimento programmati con ripetizione settimanale.',
        'La scheda Timer viene nascosta automaticamente per i dispositivi MELK-TX.',
      ],
    },
    {
      title: 'Dispositivi e Impostazioni',
      items: [
        'Organizza le strisce in gruppi e gestisci l’ordine dei pin RGB e il numero di pixel (1–1024).',
        'Scegli tra tema dinamico dalle luci, colori del sistema o colore fisso.',
      ],
    },
  ],
};

const EN: AppStrings = {
  appName: 'Magic Lantern',
  tabColor: 'Color',
  tabEffects: 'Effects',
  tabMusic: 'Music',
  tabMic: 'Microphone',
  tabTimer: 'Timer',
  settings: 'Settings',
  devices: 'Devices',
  connected: 'Connected',
  disconnected: 'Disconnected',
  notConnected: 'Not connected',
  connectedViaBle: 'Connected via Bluetooth',
  connecting: 'Connecting…',
  noDevice: 'No device',
  connectedCount: (n) => `${n} connected`,
  lightsOn: 'Lights on',
  lightsOff: 'Lights off',
  toggleLights: 'Toggle lights',
  color: 'Color',
  white: 'White',
  brightness: 'Brightness',
  saved: 'Saved',
  savedEmpty: 'Save a color to find it here',
  base: 'Base',
  saveColor: 'Save color',
  deleteColor: 'Delete color',
  editColor: 'Edit color',
  colorTemperature: 'Color temperature',
  whiteIntensity: 'White intensity',
  warm: 'Warm',
  cold: 'Cold',
  rgbwHint: 'Controls the RGB, white and temperature channels.',
  hex: 'HEX',
  cancel: 'Cancel',
  ok: 'OK',
  close: 'Close',
  back: 'Back',
  delete: 'Delete',
  rename: 'Rename',
  confirm: 'Confirm',
  speed: 'Speed',
  effectsCount: (n) => `${n} effects`,
  effectsHint: 'Select an effect to send it to the LED strip',
  musicEmpty: 'No tracks',
  musicEmptyHint: 'Choose tracks to play with the lights.',
  chooseTracks: 'Choose tracks',
  bundledLibrary: 'Included library',
  localTracks: 'Local tracks',
  noMusicSelected: 'No track selected',
  previous: 'Previous',
  next: 'Next',
  play: 'Play',
  pause: 'Pause',
  repeatSequential: 'Sequential',
  repeatOne: 'Repeat one',
  repeatShuffle: 'Shuffle',
  micPhone: 'Phone',
  micExternal: 'External',
  micTapToListen: 'Tap to listen',
  micListening: 'Listening',
  micStart: 'Start listening',
  micStop: 'Stop listening',
  micPermissionNeeded: 'Browser microphone permission is needed to measure input amplitude.',
  micSensitivity: 'Sensitivity',
  micEq: 'Rhythm mode',
  micEqEnergic: 'Energic',
  micEqRhythm: 'Rhythm',
  micEqSpectrum: 'Spectrum',
  micEqRolling: 'Rolling',
  micExternalOnOff: 'External microphone',
  timerOn: 'Schedule On',
  timerOff: 'Schedule Off',
  time: 'Time',
  repeat: 'Repeat',
  syncTime: 'Sync clock',
  timeSynced: 'System time sent',
  scheduleSaved: 'Schedule saved',
  txNoTimerNote: 'Some MELK-TX devices do not support schedules.',
  daysShort: ['M', 'T', 'W', 'T', 'F', 'S', 'S'],
  daysFull: ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'],
  refresh: 'Refresh',
  selectAll: 'Select all',
  newGroup: 'New group',
  groupName: 'Group name',
  addGroup: 'Add group',
  noDevicesFound: 'No devices found',
  noDevicesHint: 'Scan for a nearby MELK or JSY-BT5V LED strip via Bluetooth.',
  scanBle: 'Scan devices',
  scanning: 'Scanning…',
  webBleUnsupported: 'Web Bluetooth unavailable',
  webBleUnsupportedHint: 'Use Chrome, Edge, or another compatible browser over HTTPS to connect real BLE strips.',
  nearbyDevices: 'My Devices',
  recentDevices: 'Recent Devices',
  connect: 'Connect',
  disconnect: 'Disconnect',
  ledStrip: 'LED Strip',
  connection: 'Connection',
  autoConnect: 'Auto connect',
  autoConnectHint: 'Automatically reconnects to the last used device.',
  shake: 'Shake',
  shakeHint: 'Change LED color whenever the device is shaken.',
  shakeTest: 'Test color change',
  pinOrder: 'Pin order',
  totalPixels: 'Number of pixels',
  appSection: 'App',
  theme: 'Theme',
  themeLights: 'Light color',
  themeLightsHint: 'Dynamically derived from the selected LED color.',
  themePhone: 'System colors',
  themePhoneHint: 'Neutral palette adapted to light or dark mode.',
  themeFixed: 'Fixed',
  fixedColor: 'Fixed theme color',
  modeSystem: 'System',
  modeLight: 'Light',
  modeDark: 'Dark',
  language: 'Language',
  instructions: 'Instructions',
  about: 'About',
  version: 'Version',
  privacyNote: 'Zero telemetry or tracking: all data stays in your browser.',
  fontLicenseNote: 'Bricolage Grotesque Variable font bundled locally via @fontsource-variable.',
  allGroups: 'All',
  helpSections: [
    {
      title: 'Color',
      items: [
        'Drag or tap the color wheel to adjust hue and saturation.',
        'Click the HEX code to open manual HEX, R, G, and B entry.',
        'Use the Brightness slider and save up to 6 favorite swatches.',
        'Switch to White mode to control RGB, color temperature (CT), W, and RGBW.',
      ],
    },
    {
      title: 'Effects',
      items: [
        'Scroll the category bar to browse all 213 ELK/MELK effects.',
        'Pick an effect and adjust speed with the slider.',
      ],
    },
    {
      title: 'Music',
      items: [
        'Play the bundled tracks or import audio files from your device.',
        'Audio amplitude drives real-time LED brightness and color updates.',
      ],
    },
    {
      title: 'Microphone',
      items: [
        'Phone mode uses your local microphone to react to ambient sound.',
        'External mode controls the LED controller mic, sensitivity, and rhythm mode.',
      ],
    },
    {
      title: 'Timer',
      items: [
        'Configure On and Off schedules with weekly repeat days.',
        'The Timer tab automatically hides when a MELK-TX device is selected.',
      ],
    },
    {
      title: 'Devices & Settings',
      items: [
        'Organize strips into groups, adjust RGB pin order, and set pixel count (1–1024).',
        'Choose between dynamic light color, system colors, or a fixed theme seed.',
      ],
    },
  ],
};

export function getStrings(lang: AppLanguage): AppStrings {
  return lang === 'en' ? EN : IT;
}
