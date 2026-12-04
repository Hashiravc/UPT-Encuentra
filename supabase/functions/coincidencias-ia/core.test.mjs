import { test } from 'node:test';
import assert from 'node:assert/strict';
import { completarEmbeddings, validarVectores, DIMENSIONES } from './core.mjs';
const vector = () => Array.from({ length: DIMENSIONES }, (_, i) => i === 0 ? 1 : 0);
test('cache persistida evita llamadas y escrituras', async () => {
  assert.equal(await completarEmbeddings([{ embedding: vector() }], {
    generar() { throw Error('No debe llamar'); }, guardar() { throw Error('No debe guardar'); },
  }), 0);
});
test('un solo lote envia exclusivamente texto publico y guarda identidad/hash/modelo', async () => {
  let llamadas = 0; let guardados;
  const docs = [{ id: 'a', texto: 'Billetera negra', texto_hash: 'h1', embedding: null, particulares: 'secreto' },
    { id: 'b', texto: 'Cartera oscura', texto_hash: 'h2', embedding: null }];
  assert.equal(await completarEmbeddings(docs, {
    async generar(input) { llamadas++; assert.deepEqual(input, ['Billetera negra', 'Cartera oscura']);
      return [{ index: 1, embedding: vector() }, { index: 0, embedding: vector() }]; },
    async guardar(rows) { guardados = rows; },
  }), 2);
  assert.equal(llamadas, 1); assert.equal(guardados[0].texto_hash, 'h1');
  assert.equal(guardados[1].reporte_id, 'b'); assert.equal(guardados[0].particulares, undefined);
});
test('respuesta incompleta, dimensiones, indices repetidos o no finitos no se persisten', async () => {
  for (const datos of [[], [{ index: 0, embedding: [1] }], [{ index: 0, embedding: Array(DIMENSIONES).fill(0) }],
    [{ index: 0, embedding: vector().map(() => NaN) }]]) {
    assert.throws(() => validarVectores(datos, 1));
  }
  assert.throws(() => validarVectores([{ index: 0, embedding: vector() }, { index: 0, embedding: vector() }], 2));
});
test('limita gasto y propaga fallo sin escribir cache', async () => {
  await assert.rejects(() => completarEmbeddings(Array(42).fill({}), {}));
  let guardado = false;
  await assert.rejects(() => completarEmbeddings([{ texto: 'Llaves', embedding: null }], {
    async generar() { throw Error('Proveedor caido'); }, async guardar() { guardado = true; },
  }));
  assert.equal(guardado, false);
});
