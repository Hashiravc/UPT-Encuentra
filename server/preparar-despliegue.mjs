import { readFile, writeFile, mkdir } from 'node:fs/promises';
const root = new URL('../', import.meta.url);
const core = await readFile(new URL('supabase/functions/coincidencias-ia/core.mjs', root), 'utf8');
const entry = await readFile(new URL('supabase/functions/coincidencias-ia/index.ts', root), 'utf8');
await mkdir(new URL('server/deploy/', root), { recursive: true });
await writeFile(new URL('server/deploy/index.ts', root), core + '\n' +
  entry.replace("import { completarEmbeddings, MODELO, DIMENSIONES } from './core.mjs';", ''));
console.log('server/deploy/index.ts preparado sin secretos para el editor web.');
