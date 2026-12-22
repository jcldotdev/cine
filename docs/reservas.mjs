export function crearReservas(cartelera) {
  const proyecciones = new Map(cartelera.proyecciones.map(proyeccion => [proyeccion.id, proyeccion]));
  const plano = new Set(cartelera.plano.flat());
  const propias = new Map();

  function finalizada(proyeccion) {
    return cartelera.horaDemo >= proyeccion.fin;
  }

  return {
    finalizada,
    propias: id => new Set(propias.get(id)),
    reservar(id, butacas) {
      const proyeccion = proyecciones.get(id);
      if (!proyeccion) return { error: "La proyección no existe." };
      if (finalizada(proyeccion)) return { error: "La proyección ya ha finalizado." };
      if (!Array.isArray(butacas) || !butacas.length || butacas.some(butaca => !plano.has(butaca))) {
        return { error: "Selecciona butacas válidas del plano." };
      }

      const reserva = propias.get(id) ?? new Set();
      const ocupada = butacas.find(butaca => proyeccion.ocupadas.includes(butaca) || reserva.has(butaca));
      if (ocupada) return { error: `La butaca ${ocupada} ya está ocupada.` };
      if (new Set(butacas).size !== butacas.length) return { error: "La selección contiene butacas repetidas." };

      for (const otroId of propias.keys()) {
        if (otroId === id) continue;
        const otra = proyecciones.get(otroId);
        if (proyeccion.inicio < otra.fin && proyeccion.fin > otra.inicio) {
          return { error: `Ya tienes una reserva que coincide con la sesión de las ${otra.inicio} (${otra.sala}).` };
        }
      }

      butacas.forEach(butaca => reserva.add(butaca));
      propias.set(id, reserva);
      return { butacas: [...butacas] };
    },
    liberar(id, butacas) {
      const proyeccion = proyecciones.get(id);
      if (!proyeccion) return { error: "La proyección no existe." };
      if (finalizada(proyeccion)) return { error: "La proyección ya ha finalizado." };
      const reserva = propias.get(id);
      if (!Array.isArray(butacas) || !butacas.length || new Set(butacas).size !== butacas.length
          || butacas.some(butaca => !reserva?.has(butaca))) {
        return { error: "Selecciona las butacas de tu reserva que quieres liberar." };
      }

      butacas.forEach(butaca => reserva.delete(butaca));
      if (!reserva.size) propias.delete(id);
      return { butacas: [...butacas] };
    }
  };
}
