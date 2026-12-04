import { readFile, writeFile } from 'node:fs/promises';
const root = new URL('./', import.meta.url);
const env = await readFile(new URL('.env', root), 'utf8');
const key = env.match(/^OPENAI_API_KEY=(.+)$/m)[1].trim();
const reportes = JSON.parse(await readFile(new URL('.test-reportes.json', root), 'utf8'));
const input = reportes.map(r => [r.datos.descripcion, r.datos.caracteristicas.marca,
  r.datos.caracteristicas.modelo, r.datos.caracteristicas.color].filter(Boolean).join(' | '));
const res = await fetch('https://api.openai.com/v1/embeddings', { method: 'POST',
  headers: { Authorization: `Bearer ${key}`, 'Content-Type': 'application/json' },
  body: JSON.stringify({ model: 'text-embedding-3-small', dimensions: 512, input }),
  signal: AbortSignal.timeout(30000) });
if (!res.ok) throw Error(`OpenAI HTTP ${res.status}`);
const data = await res.json();
const vectors = data.data.sort((a,b) => a.index-b.index).map(r => r.embedding);
const coseno = (a,b) => a.reduce((n,v,i)=>n+v*b[i],0)/Math.sqrt(a.reduce((n,v)=>n+v*v,0)*b.reduce((n,v)=>n+v*v,0));
const pares = [];
reportes.forEach((p,i)=>{if(p.datos.tipo==='PERDIDO')reportes.forEach((h,j)=>{
  if(h.datos.tipo==='ENCONTRADO'&&p.datos.categoria===h.datos.categoria)pares.push({
    perdida:p.etiqueta,hallazgo:h.etiqueta,coseno:Number(coseno(vectors[i],vectors[j]).toFixed(4))});
});});
await writeFile(new URL('resultados/evaluacion.json',root),JSON.stringify(pares,null,2));
console.log(JSON.stringify(pares,null,2));
