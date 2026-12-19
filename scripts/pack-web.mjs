import fs from 'node:fs';
import path from 'node:path';
import { execFileSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const rootDir = path.resolve(__dirname, '..');
const wwwDir = path.join(rootDir, 'www');
const distDir = path.join(rootDir, 'dist');
const zipPath = path.join(distDir, 'bolar-web.zip');

// 1. Stage only the clean web portal assets into www/
execFileSync(process.execPath, [path.join(__dirname, 'sync-web.mjs')], { stdio: 'inherit' });

// 2. Pack www/* into dist/bolar-web.zip (index.html directly at ZIP root for itch.io & Newgrounds)
fs.mkdirSync(distDir, { recursive: true });
fs.rmSync(zipPath, { force: true });

if (process.platform === 'win32') {
  execFileSync('powershell.exe', [
    '-NoProfile', '-Command',
    `$ProgressPreference = 'SilentlyContinue'; Compress-Archive -Path '${wwwDir}\\*' -DestinationPath '${zipPath}' -CompressionLevel Optimal -Force`
  ], { stdio: 'inherit' });
} else {
  execFileSync('zip', ['-r', '-9', zipPath, '.'], { cwd: wwwDir, stdio: 'inherit' });
}

const kb = (fs.statSync(zipPath).size / 1024).toFixed(1);
console.log(`[BOLAR] Portal ZIP ready: dist/bolar-web.zip (${kb} KB)`);
