import { Resvg } from '@resvg/resvg-js';
import { readFileSync, writeFileSync, mkdirSync, copyFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { resolve, dirname } from 'node:path';
const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const assets = resolve(root, 'branding/assets');
const output = resolve(root, 'generated');
mkdirSync(output, { recursive: true });
const read = name => readFileSync(resolve(assets, name), 'utf8');
function render(name, svg, width) {
  const image = new Resvg(svg, { fitTo: { mode: 'width', value: width }, font: { loadSystemFonts: true } }).render();
  writeFileSync(resolve(output, name + '.svg'), svg);
  writeFileSync(resolve(output, name + '.png'), image.asPng());
}
// Brand-supplied masters remain intact; generated PNGs are Android build assets.
const mark = read('solas-mark-gold.svg');
const lockup = read('solas-live-lockup-dark.svg');
for (const [app, label] of [['mirror', 'SCREEN MIRROR'], ['decoder', 'IPTV DECODER']]) {
  const words = label.split(' ');
  const namedIcon = `<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 1024 1024">
<rect width="1024" height="1024" rx="190" fill="#0B1424"/>
<g transform="translate(128 130) scale(1.4)">${lockup}</g>
<path d="M468 490h88" stroke="#E0AE2A" stroke-width="4"/>
<text x="512" y="640" text-anchor="middle" fill="#F4F7FC" font-family="Helvetica Neue,Arial,sans-serif" font-size="112" font-weight="600" letter-spacing="7">${words[0]}</text>
<text x="512" y="790" text-anchor="middle" fill="#F4F7FC" font-family="Helvetica Neue,Arial,sans-serif" font-size="112" font-weight="600" letter-spacing="7">${words.slice(1).join(' ')}</text>
</svg>`;
  render(`solas_${app}_icon`, namedIcon, 512);
  render(`solas_${app}_mark`, mark, 512);
  render(`solas_${app}_foreground`, `<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 1024 1024"><g transform="translate(212 212) scale(6)">${mark}</g></svg>`, 512);
  render(`solas_${app}_banner`, `<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="720" viewBox="0 0 1280 720">
<defs><linearGradient id="tile" x2="1" y2="1"><stop stop-color="#14243B"/><stop offset="1" stop-color="#080F1C"/></linearGradient><linearGradient id="edge"><stop stop-color="#F9E08A"/><stop offset=".5" stop-color="#E0AE2A"/><stop offset="1" stop-color="#A06D08"/></linearGradient></defs>
<rect width="1280" height="720" fill="url(#tile)"/>
<path d="M0 716H1280" stroke="url(#edge)" stroke-width="8"/>
<g transform="translate(165 125) scale(1.733)">${lockup}</g>
<path d="M594 510h92" stroke="#E0AE2A" stroke-width="3"/>
<text x="640" y="584" text-anchor="middle" fill="#EDF2F9" font-family="Helvetica Neue,Arial,sans-serif" font-size="52" font-weight="500" letter-spacing="7">${label}</text>
</svg>`, 1280);
}
const option = process.argv.indexOf('--decoder-res');
if (option !== -1) {
  if (!process.argv[option + 1]) throw new Error('--decoder-res needs an output directory');
  const resources = resolve(process.argv[option + 1]);
  for (const dir of ['drawable-nodpi', 'mipmap-nodpi']) mkdirSync(resolve(resources, dir), { recursive: true });
  for (const name of ['mark', 'foreground', 'banner']) copyFileSync(resolve(output, `solas_decoder_${name}.png`), resolve(resources, `drawable-nodpi/solas_decoder_${name}.png`));
  copyFileSync(resolve(output, 'solas_decoder_icon.png'), resolve(resources, 'mipmap-nodpi/solas_decoder.png'));
  copyFileSync(resolve(output, 'solas_decoder_icon.png'), resolve(resources, 'drawable-nodpi/solas_decoder_icon.png'));
}
console.log('Rendered Solas Live artwork for Screen Mirror and IPTV Decoder.');
