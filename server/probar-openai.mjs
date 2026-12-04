import { readFile, mkdir, writeFile } from 'node:fs/promises';
const env = await readFile(new URL('./.env', import.meta.url), 'utf8');
const key = env.match(/^OPENAI_API_KEY=(.+)$/m)?.[1]?.trim();
if (!key) throw Error('No hay clave configurada en server/.env');
const response = await fetch('https://api.openai.com/v1/embeddings', {
  method: 'POST', headers: { Authorization: `Bearer ${key}`, 'Content-Type': 'application/json' },
  body: JSON.stringify({ model: 'text-embedding-3-small', dimensions: 512,
    input: ['Billetera negra plegable con monedas y tarjetas.'], encoding_format: 'float' }),
  signal: AbortSignal.timeout(30000),
});
const data = await response.json();
const resultado = { estado: response.status, modelo: data.model, dimensiones: data.data?.[0]?.embedding?.length,
  tokens: data.usage?.total_tokens, error: data.error ? { codigo: data.error.code, tipo: data.error.type } : undefined };
await mkdir(new URL('./resultados/', import.meta.url), { recursive: true });
await writeFile(new URL('./resultados/openai.json', import.meta.url), JSON.stringify(resultado, null, 2));
console.log(JSON.stringify(resultado));
if (!response.ok) process.exitCode = 1;
