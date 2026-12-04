// Ejecutar desde la raiz: node server/probar-integracion.mjs
// Crea dos cuentas de prueba y sus reportes. No modifica datos ajenos.
import { readFile, writeFile, mkdir } from 'node:fs/promises';
import { randomBytes, randomUUID } from 'node:crypto';
import assert from 'node:assert/strict';
const root = new URL('../', import.meta.url);
const configuracion = await readFile(new URL('app/src/main/java/com/example/uptencuentra/data/api/ConfiguracionSupabase.kt', root), 'utf8');
const url = configuracion.match(/const val url\s*=\s*"([^"]+)"/)[1].replace(/\/$/, '');
const publica = configuracion.match(/const val clavePublica\s*=\s*"([^"]+)"/)[1];
const privado = new URL('server/.test-accounts.json', root);
let cuentas;
try { cuentas = JSON.parse(await readFile(privado, 'utf8')); } catch (error) {
  if (error.code !== 'ENOENT') throw error;
  const sufijo = Date.now();
  cuentas = ['perdidas', 'hallazgos'].map(rol => ({ correo: `upt-ia-${rol}-${sufijo}@example.com`,
    clave: randomBytes(24).toString('base64url'), rol }));
  await writeFile(privado, JSON.stringify(cuentas, null, 2));
}
async function peticion(path, datos, token = publica) {
  const res = await fetch(url + path, { method: 'POST', headers: { apikey: publica,
    Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' },
    body: JSON.stringify(datos), signal: AbortSignal.timeout(60000) });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    // No imprime solicitudes ni tokens; los errores de BD ayudan a detectar incompatibilidades.
    throw new Error(`${path}: HTTP ${res.status}: ${data.error_description || data.error || data.message || data.msg || data.code || 'fallo'}`);
  }
  return data;
}
for (const cuenta of cuentas) {
  if (!cuenta.registrada) {
    const sesion = await peticion('/auth/v1/signup', { email: cuenta.correo, password: cuenta.clave,
      data: { nombre: `Pruebas IA ${cuenta.rol}` } });
    if (!sesion.access_token) throw Error('La cuenta requiere confirmar el correo. No se enviaran mas registros.');
    cuenta.registrada = true;
    await writeFile(privado, JSON.stringify(cuentas, null, 2));
  }
}
const sesiones = [];
for (const cuenta of cuentas) sesiones.push(await peticion('/auth/v1/token?grant_type=password', { email: cuenta.correo, password: cuenta.clave }));
const fixturePath = new URL('server/.test-reportes.json', root);
let reportes;
try { reportes = JSON.parse(await readFile(fixturePath, 'utf8')); } catch (error) {
  if (error.code !== 'ENOENT') throw error;
  const fecha = new Date().toLocaleDateString('en-CA', { timeZone: 'America/Lima' });
  const crear = (etiqueta, tipo, categoria, descripcion, marca = '', modelo = '', extras = {}) => ({ etiqueta,
    datos: { id: randomUUID(), tipo, tipoObjeto: categoria, categoria, descripcion, fechaEvento: fecha,
      zona: 'Lab-A', referencia: etiqueta, caracteristicas: { marca, modelo, color: 'Negro' },
      particulares: { senal: 'pequena marca triangular en el borde', accesorios: 'cinta azul', inscripcion: '' },
      areaEntrega: tipo === 'ENCONTRADO' ? 'Secretaria de pruebas IA' : null, estado: 'ACTIVO', version: 1, ...extras } });
  reportes = [
    crear('IA-FACIL-PERDIDA', 'PERDIDO', 'Billetera', 'Billetera negra plegable con compartimento para monedas y tarjetas.'),
    crear('IA-FACIL-CORRECTO', 'ENCONTRADO', 'Billetera', 'Billetera negra plegable con compartimento para monedas y tarjetas.'),
    crear('IA-FACIL-DISTRACTOR', 'ENCONTRADO', 'Billetera', 'Estuche rigido para guardar lentes de lectura, sin bolsillos para dinero.'),
    crear('IA-DIFICIL-USB-PERDIDA', 'PERDIDO', 'Otros', 'Memoria USB plateada de 32 GB, con cubierta que gira para proteger la conexion.'),
    crear('IA-DIFICIL-USB-CORRECTO', 'ENCONTRADO', 'Otros', 'Pendrive metalico de treinta y dos gigas; tiene una tapa rotatoria sobre el conector.'),
    crear('IA-DIFICIL-USB-DISTRACTOR', 'ENCONTRADO', 'Otros', 'Adaptador de puerto USB a red ethernet, con cable corto para conectar internet.'),
    crear('IA-DIFICIL-AUDIO-PERDIDA', 'PERDIDO', 'Audífonos', 'Auriculares inalambricos pequenos, se guardan en un estuche que carga las baterias.', 'Xiaomi', 'Redmi Buds 4'),
    crear('IA-DIFICIL-AUDIO-CORRECTO', 'ENCONTRADO', 'Audífonos', 'Par de audifonos Bluetooth diminutos dentro de su caja de recarga.', 'Xiaomi', 'Redmi Buds 4'),
    crear('IA-DIFICIL-AUDIO-OTRA-MARCA', 'ENCONTRADO', 'Audífonos', 'Auriculares inalambricos pequenos dentro de una caja de carga.', 'Samsung', 'Galaxy Buds'),
    crear('IA-DIFICIL-AUDIO-CANCELADO', 'ENCONTRADO', 'Audífonos', 'Auriculares inalambricos pequenos, se guardan en un estuche que carga las baterias.', 'Xiaomi', 'Redmi Buds 4'),
  ];
  await writeFile(fixturePath, JSON.stringify(reportes, null, 2));
}
for (const fila of reportes) {
  const sesion = sesiones[fila.datos.tipo === 'PERDIDO' ? 0 : 1];
  await peticion('/rest/v1/rpc/guardar_reporte', { datos: fila.datos }, sesion.access_token);
  if (fila.etiqueta.endsWith('CANCELADO')) await peticion('/rest/v1/rpc/guardar_reporte', {
    datos: { ...fila.datos, estado: 'CANCELADO', version: 2 },
  }, sesion.access_token);
}
console.log(`Reportes de prueba persistidos: ${reportes.length}. Etiquetas IA-FACIL / IA-DIFICIL en referencia.`);
const resultados = [];
for (const prefijo of ['IA-FACIL', 'IA-DIFICIL-USB', 'IA-DIFICIL-AUDIO']) {
  if (resultados.length) await new Promise(resolve => setTimeout(resolve, 10500));
  const perdida = reportes.find(r => r.etiqueta === `${prefijo}-PERDIDA`);
  const correcto = reportes.find(r => r.etiqueta === `${prefijo}-CORRECTO`);
  const lista = await peticion('/functions/v1/coincidencias-ia', { perdida_id: perdida.datos.id }, sesiones[0].access_token);
  assert.ok(Array.isArray(lista));
  assert.ok(lista.length <= 5);
  assert.ok(lista.every(r => r.perdida_id === perdida.datos.id && r.motivos.some(m => m.includes('IA'))));
  // El servidor devuelve resúmenes autorizados, nunca las pruebas particulares o autores.
  assert.ok(lista.every(r => !('particulares' in r) && !('descripcion' in r)));
  const posicion = lista.findIndex(r => r.hallazgo_id === correcto.datos.id);
  const excluidos = reportes.filter(r => /OTRA-MARCA|CANCELADO|DISTRACTOR/.test(r.etiqueta));
  assert.ok(lista.every(r => !excluidos.some(e => e.datos.id === r.hallazgo_id)));
  resultados.push({ caso: prefijo, posicionCorrecto: posicion + 1, candidatos: lista.length,
    puntajes: lista.map(r => r.puntaje), coincidencias: lista.map(r => ({
      referencia: reportes.find(f => f.datos.id === r.hallazgo_id)?.etiqueta || 'otro', puntaje: r.puntaje })) });
  assert.equal(posicion, 0, `${prefijo}: el candidato esperado debe quedar primero`);
}
await mkdir(new URL('server/resultados/', root), { recursive: true });
await writeFile(new URL('server/resultados/integracion.json', root), JSON.stringify(resultados, null, 2));
console.log(JSON.stringify(resultados, null, 2));
const perdidaAjena = reportes.find(r => r.etiqueta === 'IA-FACIL-PERDIDA').datos.id;
for (const caso of [{ nombre: 'sin sesion', token: publica, esperado: 401 },
  { nombre: 'perdida de otra cuenta', token: sesiones[1].access_token, esperado: 404 }]) {
  const res = await fetch(url + '/functions/v1/coincidencias-ia', { method: 'POST',
    headers: { apikey: publica, Authorization: `Bearer ${caso.token}`, 'Content-Type': 'application/json' },
    body: JSON.stringify({ perdida_id: perdidaAjena }), signal: AbortSignal.timeout(30000) });
  assert.equal(res.status, caso.esperado, caso.nombre);
  console.log(`Acceso rechazado correctamente: ${caso.nombre}`);
}
console.log('Credenciales de las cuentas de prueba guardadas localmente en server/.test-accounts.json (excluido de Git).');
