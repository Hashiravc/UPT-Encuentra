import { readFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { inflateRawSync } from 'node:zlib';
const key = readFileSync('server/.env', 'utf8').match(/^OPENAI_API_KEY=(.+)$/m)?.[1]?.trim();
if (!key) throw Error('Falta la clave local para efectuar la comprobacion');
const archivos = execFileSync('git', ['diff', '--cached', '--name-only', '--diff-filter=ACM'], { encoding: 'utf8' })
  .trim().split('\n').filter(Boolean);
for (const path of archivos) {
  const data = execFileSync('git', ['show', `:${path}`]);
  if (data.includes(Buffer.from(key)) || /sk-(?:proj-)?[A-Za-z0-9_-]{30,}/.test(data.toString('utf8'))) {
    throw Error(`Posible secreto en el archivo preparado para Git: ${path}`);
  }
}
const zip = readFileSync('app/build/outputs/apk/debug/app-debug.apk');
const end = zip.lastIndexOf(Buffer.from([0x50, 0x4b, 0x05, 0x06]));
if (end < 0) throw Error('APK no valido');
let offset = zip.readUInt32LE(end + 16);
let entradas = 0;
while (zip.readUInt32LE(offset) === 0x02014b50) {
  const method = zip.readUInt16LE(offset + 10), size = zip.readUInt32LE(offset + 20);
  const nameLen = zip.readUInt16LE(offset + 28), extraLen = zip.readUInt16LE(offset + 30), commentLen = zip.readUInt16LE(offset + 32);
  const local = zip.readUInt32LE(offset + 42);
  const start = local + 30 + zip.readUInt16LE(local + 26) + zip.readUInt16LE(local + 28);
  const compressed = zip.subarray(start, start + size);
  const data = method === 8 ? inflateRawSync(compressed) : compressed;
  if (data.includes(Buffer.from(key))) throw Error('La clave aparece en el APK');
  offset += 46 + nameLen + extraLen + commentLen;
  entradas++;
}
console.log(`Sin clave OpenAI en ${archivos.length} archivos preparados para Git ni en ${entradas} entradas del APK.`);
