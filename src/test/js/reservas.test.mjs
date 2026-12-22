import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import test from "node:test";

import { crearReservas } from "../../../docs/reservas.mjs";

const cartelera = JSON.parse(await readFile(new URL("../../../docs/cartelera.json", import.meta.url), "utf8"));
const [primera, segunda, solapada, , finalizada, posterior] = cartelera.proyecciones;
const libresEn = sesion => cartelera.plano.flat().filter(id => !sesion.ocupadas.includes(id));

test("Java exporta los tres títulos y las 200 butacas con la ocupación de cada sesión", () => {
  assert.deepEqual(cartelera.peliculas.map(pelicula => [pelicula.titulo, pelicula.genero]), [
    ["La ciudad de las horas", "Ciencia ficción"],
    ["El silencio del mármol", "Thriller"],
    ["Kilómetro cero", "Comedia"]
  ]);
  assert.equal(cartelera.plano.length, 10);
  assert.ok(cartelera.plano.every(fila => fila.length === 20));
  const butacas = new Set(cartelera.plano.flat());
  assert.equal(butacas.size, 200);
  assert.ok(butacas.has("10T"));
  for (const sesion of cartelera.proyecciones) {
    assert.equal(new Set(sesion.ocupadas).size, sesion.ocupadas.length);
    assert.ok(sesion.ocupadas.every(id => butacas.has(id)));
  }
});

test("reserva un lote, lo amplía y libera varias butacas sin perder las restantes", () => {
  const reservas = crearReservas(cartelera);
  const [a, b, c] = libresEn(primera);
  assert.deepEqual(reservas.reservar(primera.id, [a, b]), { butacas: [a, b] });
  assert.deepEqual(reservas.reservar(primera.id, [c]), { butacas: [c] });
  assert.deepEqual(reservas.propias(primera.id), new Set([a, b, c]));
  assert.deepEqual(reservas.liberar(primera.id, [a, c]), { butacas: [a, c] });
  assert.deepEqual(reservas.propias(primera.id), new Set([b]));
  assert.deepEqual(reservas.reservar(primera.id, [a]), { butacas: [a] });
});

test("un lote ocupado, inválido o repetido se rechaza completo", () => {
  const reservas = crearReservas(cartelera);
  const [a, b] = libresEn(primera);
  assert.match(reservas.reservar(primera.id, [a, primera.ocupadas[0]]).error, /ocupada/);
  assert.match(reservas.reservar(primera.id, [a, "11A"]).error, /plano/);
  assert.match(reservas.reservar(primera.id, [a, a]).error, /repetidas/);
  assert.equal(reservas.propias(primera.id).size, 0);
  reservas.reservar(primera.id, [a]);
  assert.match(reservas.reservar(primera.id, [b, a]).error, /ocupada/);
  assert.deepEqual(reservas.propias(primera.id), new Set([a]));
});

test("una liberación que incluye butacas ajenas conserva la reserva completa", () => {
  const reservas = crearReservas(cartelera);
  const [a, b] = libresEn(primera);
  reservas.reservar(primera.id, [a, b]);
  assert.match(reservas.liberar(primera.id, [a, primera.ocupadas[0]]).error, /tu reserva/);
  assert.deepEqual(reservas.propias(primera.id), new Set([a, b]));
});

test("una reserva parcial mantiene el solapamiento hasta liberar la última butaca", () => {
  const reservas = crearReservas(cartelera);
  const [a, b] = libresEn(primera);
  reservas.reservar(primera.id, [a, b]);
  assert.match(reservas.reservar(solapada.id, libresEn(solapada).slice(0, 2)).error, /coincide/);
  assert.equal(reservas.propias(solapada.id).size, 0);
  assert.ok(reservas.reservar(posterior.id, libresEn(posterior).slice(0, 2)).butacas);
  reservas.liberar(primera.id, [a]);
  assert.match(reservas.reservar(solapada.id, libresEn(solapada).slice(0, 2)).error, /coincide/);
  reservas.liberar(primera.id, [b]);
  assert.ok(reservas.reservar(solapada.id, libresEn(solapada).slice(0, 2)).butacas);
});

test("acepta una sesión que comienza justo al terminar la anterior", () => {
  const consecutiva = { ...segunda, inicio: primera.fin };
  const escenario = { ...cartelera, proyecciones: [primera, consecutiva] };
  const reservas = crearReservas(escenario);
  assert.ok(reservas.reservar(primera.id, libresEn(primera).slice(0, 2)).butacas);
  assert.ok(reservas.reservar(consecutiva.id, libresEn(consecutiva).slice(0, 2)).butacas);
});

test("rechaza la reserva y la liberación al alcanzar el fin de la proyección", () => {
  const reservas = crearReservas(cartelera);
  assert.match(reservas.reservar(finalizada.id, libresEn(finalizada).slice(0, 2)).error, /finalizado/);
  const alFinalizar = crearReservas({ ...cartelera, horaDemo: primera.fin });
  assert.match(alFinalizar.reservar(primera.id, libresEn(primera).slice(0, 2)).error, /finalizado/);
  assert.match(alFinalizar.liberar(primera.id, libresEn(primera).slice(0, 2)).error, /finalizado/);
});
