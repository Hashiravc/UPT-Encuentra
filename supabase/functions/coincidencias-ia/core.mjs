export const MODELO = 'text-embedding-3-small';
export const DIMENSIONES = 512;

export function validarVectores(data, cantidad) {
  if (!Array.isArray(data) || data.length !== cantidad) throw new Error('Respuesta de embeddings incompleta');
  const ordenados = [...data].sort((a, b) => a.index - b.index);
  return ordenados.map((fila, i) => {
    if (fila.index !== i || !Array.isArray(fila.embedding) || fila.embedding.length !== DIMENSIONES ||
        fila.embedding.some(v => typeof v !== 'number' || !Number.isFinite(v)) ||
        !fila.embedding.some(v => v !== 0)) throw new Error('Embedding invalido');
    return fila.embedding;
  });
}

// Una sola peticion por lote y ninguna si todos los textos ya estan en cache.
export async function completarEmbeddings(documentos, { generar, guardar }) {
  if (!Array.isArray(documentos) || documentos.length > 41) throw new Error('Lote fuera de limite');
  const faltantes = documentos.filter(d => d.embedding == null);
  if (!faltantes.length) return 0;
  const entradas = faltantes.map(d => {
    if (typeof d.texto !== 'string' || !d.texto.trim() || d.texto.length > 1200) throw new Error('Texto invalido');
    return d.texto;
  });
  const vectores = validarVectores(await generar(entradas), entradas.length);
  await guardar(faltantes.map((d, i) => ({ reporte_id: d.id, modelo: MODELO,
    texto_hash: d.texto_hash, embedding: JSON.stringify(vectores[i]) })));
  return faltantes.length;
}
