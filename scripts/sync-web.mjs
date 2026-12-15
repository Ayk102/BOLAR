import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const rootDir = path.resolve(__dirname, '..');
const wwwDir = path.join(rootDir, 'www');

const WEB_ASSETS = [
  'index.html',
  'privacy.html',
  'manifest.webmanifest',
  'icon-512.png',
  'og-cover.jpg'
];

fs.rmSync(wwwDir, { recursive: true, force: true });
fs.mkdirSync(wwwDir, { recursive: true });

let copied = 0;
for (const rel of WEB_ASSETS) {
  const src = path.join(rootDir, rel);
  const dst = path.join(wwwDir, rel);
  if (!fs.existsSync(src)) {
    throw new Error(`Missing required web asset: ${rel}`);
  }
  fs.copyFileSync(src, dst);
  copied++;
}

console.log(`[BOLAR] Staged ${copied} web assets into www/ for Capacitor sync.`);
