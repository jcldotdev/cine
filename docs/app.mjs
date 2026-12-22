import { crearReservas } from "./reservas.mjs";

const porId = id => document.getElementById(id);
const films = porId("films");
const seatMap = porId("seat-map");
const reserveButton = porId("reserve");
const releaseButton = porId("release");
const status = porId("booking-status");

const textoClasificacion = edad => edad ? `+${edad}` : "TP";
const cantidadButacas = cantidad => `${cantidad} ${cantidad === 1 ? "butaca" : "butacas"}`;

function elemento(nombre, clase, texto) {
  const node = document.createElement(nombre);
  if (clase) node.className = clase;
  if (texto) node.textContent = texto;
  return node;
}

async function iniciar() {
  const response = await fetch("./cartelera.json");
  if (!response.ok) throw new Error("No se pudo leer la cartelera.");
  const cartelera = await response.json();
  const reservas = crearReservas(cartelera);
  const capacidad = cartelera.plano.flat().length;
  const primeraPelicula = cartelera.peliculas[0];
  const botonesSesiones = new Map();
  let proyeccion = cartelera.proyecciones.find(sesion => !reservas.finalizada(sesion)) ?? cartelera.proyecciones[0];
  const seleccion = new Set();
  const paraLiberar = new Set();
  let botonesButacas = [];

  porId("hero-art").style.backgroundImage = `url("./assets/${primeraPelicula.cartel}.webp")`;
  porId("hero-meta").textContent = `${primeraPelicula.genero}  ·  ${primeraPelicula.duracion} min  ·  ${textoClasificacion(primeraPelicula.clasificacion)}`;
  porId("hero-meta").hidden = false;
  porId("programme-note").textContent = `${cartelera.peliculas.length} películas · ${cartelera.proyecciones.length} funciones`;
  porId("room-capacity").textContent = `${capacidad} butacas · Hora de la demo ${cartelera.horaDemo}`;

  for (const pelicula of cartelera.peliculas) {
    const card = elemento("article", "film-card");
    card.dataset.film = pelicula.id;
    const art = elemento("div", `film-art film-art-${pelicula.cartel}`);
    const poster = elemento("img");
    poster.src = `./assets/${pelicula.cartel}.webp`;
    poster.alt = "";
    poster.width = 768;
    poster.height = 512;
    art.append(poster);

    const data = elemento("div", "film-info");
    const genre = elemento("p", "eyebrow film-genre", pelicula.genero);
    const title = elemento("h3", "", pelicula.titulo);
    const metadata = elemento("p", "film-metadata");
    const rating = elemento("span", "rating", textoClasificacion(pelicula.clasificacion));
    rating.setAttribute("aria-label", pelicula.clasificacion ? `A partir de ${pelicula.clasificacion} años` : "Todos los públicos");
    metadata.append(rating, elemento("span", "", `${pelicula.duracion} min`));

    const showtimes = elemento("div", "showtimes");
    showtimes.setAttribute("role", "group");
    showtimes.setAttribute("aria-label", `Horarios de ${pelicula.titulo}`);
    for (const sesion of cartelera.proyecciones.filter(item => item.pelicula === pelicula.id)) {
      const finalizada = reservas.finalizada(sesion);
      const button = elemento("button", "showtime", sesion.inicio);
      button.type = "button";
      button.setAttribute("aria-label", `${pelicula.titulo}, ${sesion.inicio}, ${sesion.sala}${finalizada ? ", finalizada" : ""}`);
      button.setAttribute("aria-controls", "booking-grid");
      button.setAttribute("aria-pressed", "false");
      if (finalizada) button.classList.add("showtime-ended");
      button.addEventListener("click", () => elegirSesion(sesion));
      botonesSesiones.set(sesion.id, button);
      showtimes.append(button);
    }
    data.append(genre, title, metadata, showtimes);
    card.append(art, data);
    films.append(card);
  }

  function elegirSesion(sesion) {
    if (sesion.id !== proyeccion.id) {
      proyeccion = sesion;
      seleccion.clear();
      paraLiberar.clear();
      status.textContent = "";
      mostrarPlano();
      actualizar();
    }
    porId("titulo-butacas").focus({ preventScroll: true });
    porId("butacas").scrollIntoView({ block: "start" });
  }

  function mostrarPlano() {
    const encabezado = elemento("div", "seat-row seat-column-labels");
    encabezado.setAttribute("aria-hidden", "true");
    encabezado.append(elemento("span"));
    for (const id of cartelera.plano[0]) encabezado.append(elemento("span", "", id.replace(/^\d+/, "")));
    const filas = [encabezado];
    botonesButacas = [];
    for (const ids of cartelera.plano) {
      const fila = elemento("div", "seat-row");
      const etiqueta = elemento("span", "row-number", ids[0].match(/^\d+/)[0]);
      etiqueta.setAttribute("aria-hidden", "true");
      fila.append(etiqueta);
      for (const id of ids) {
        const button = elemento("button", "seat");
        button.type = "button";
        button.dataset.seat = id;
        button.tabIndex = -1;
        button.addEventListener("click", () => elegirButaca(button));
        botonesButacas.push(button);
        fila.append(button);
      }
      filas.push(fila);
    }
    seatMap.replaceChildren(...filas);
    const propias = reservas.propias(proyeccion.id);
    moverFoco(botonesButacas.find(button => propias.has(button.dataset.seat))
      ?? botonesButacas.find(button => !proyeccion.ocupadas.includes(button.dataset.seat))
      ?? botonesButacas[0]);
    porId("seat-scroll").scrollLeft = 0;
  }

  function moverFoco(button) {
    const anterior = seatMap.querySelector('[tabindex="0"]');
    if (anterior) anterior.tabIndex = -1;
    button.tabIndex = 0;
  }

  function elegirButaca(button) {
    moverFoco(button);
    const id = button.dataset.seat;
    if (reservas.finalizada(proyeccion)) {
      status.textContent = "La sesión ha finalizado.";
      return;
    }
    if (proyeccion.ocupadas.includes(id)) {
      status.textContent = `La butaca ${id} está ocupada.`;
      return;
    }
    if (reservas.propias(proyeccion.id).has(id)) {
      alternarLiberacion(id);
    } else {
      alternarSeleccion(id);
    }
  }

  function alternarSeleccion(id) {
    if (seleccion.delete(id)) {
      status.textContent = `Butaca ${id} deseleccionada.`;
    } else {
      seleccion.add(id);
      status.textContent = `Butaca ${id} seleccionada.`;
    }
    actualizar();
  }

  function alternarLiberacion(id) {
    if (paraLiberar.delete(id)) {
      status.textContent = `Butaca ${id} desmarcada.`;
    } else {
      paraLiberar.add(id);
      status.textContent = `Butaca ${id} marcada para liberar.`;
    }
    actualizar();
  }

  function mostrarChips(propias, finalizada) {
    const seleccionadas = porId("selected-seats");
    const reservadas = porId("booked-seats");
    const anterior = document.activeElement?.dataset.chip;
    seleccionadas.replaceChildren();
    reservadas.replaceChildren();

    for (const id of seleccion) {
      const button = elemento("button", "seat-chip", id);
      button.type = "button";
      button.dataset.chip = id;
      button.setAttribute("aria-label", `Deseleccionar butaca ${id}`);
      const cruz = elemento("span", "", "×");
      cruz.setAttribute("aria-hidden", "true");
      button.append(cruz);
      button.addEventListener("click", () => alternarSeleccion(id));
      seleccionadas.append(button);
    }
    for (const id of propias) {
      const button = elemento("button", "seat-chip", id);
      button.type = "button";
      button.dataset.chip = id;
      button.setAttribute("aria-label", `Marcar butaca ${id} para liberar`);
      button.setAttribute("aria-pressed", String(paraLiberar.has(id)));
      button.disabled = finalizada;
      button.addEventListener("click", () => alternarLiberacion(id));
      reservadas.append(button);
    }
    seleccionadas.hidden = !seleccion.size;
    porId("booked-section").hidden = !propias.size;
    if (anterior) {
      const siguiente = [...seleccionadas.children, ...reservadas.children].find(button => button.dataset.chip === anterior)
        ?? seleccionadas.firstElementChild
        ?? reserveButton;
      if (siguiente.disabled) {
        enfocarButaca(anterior);
      } else {
        siguiente.focus({ preventScroll: true });
      }
    }
  }

  function enfocarButaca(id) {
    const button = botonesButacas.find(butaca => butaca.dataset.seat === id);
    moverFoco(button);
    button.focus({ preventScroll: true });
  }

  seatMap.addEventListener("keydown", event => {
    const columnas = cartelera.plano[0].length;
    const actual = botonesButacas.indexOf(event.target);
    if (actual < 0) return;
    let siguiente = actual;
    if (event.key === "ArrowRight" && actual % columnas < columnas - 1) siguiente++;
    if (event.key === "ArrowLeft" && actual % columnas > 0) siguiente--;
    if (event.key === "ArrowDown" && actual + columnas < capacidad) siguiente += columnas;
    if (event.key === "ArrowUp" && actual >= columnas) siguiente -= columnas;
    if (event.key === "Home") siguiente = actual - actual % columnas;
    if (event.key === "End") siguiente = actual - actual % columnas + columnas - 1;
    if (siguiente === actual) return;
    event.preventDefault();
    const destino = botonesButacas[siguiente];
    moverFoco(destino);
    destino.focus();
  });

  function actualizar() {
    const pelicula = cartelera.peliculas.find(item => item.id === proyeccion.pelicula);
    const propias = reservas.propias(proyeccion.id);
    const finalizada = reservas.finalizada(proyeccion);
    const libres = capacidad - proyeccion.ocupadas.length - propias.size;

    for (const card of films.children) card.classList.toggle("film-current", card.dataset.film === pelicula.id);
    for (const [id, button] of botonesSesiones) button.setAttribute("aria-pressed", String(id === proyeccion.id));

    for (const button of botonesButacas) {
      const id = button.dataset.seat;
      const ajena = proyeccion.ocupadas.includes(id);
      const reservada = propias.has(id);
      const elegida = seleccion.has(id);
      const marcada = paraLiberar.has(id);
      button.classList.toggle("is-occupied", ajena);
      button.classList.toggle("is-booked", reservada);
      button.classList.toggle("is-selected", elegida);
      button.classList.toggle("is-release", marcada);
      button.setAttribute("aria-pressed", String(elegida || marcada));
      button.setAttribute("aria-disabled", String(ajena || finalizada));
      const estado = marcada ? "marcada para liberar"
        : reservada ? "tu reserva, pulsa para marcar y liberar"
        : ajena ? "ocupada" : elegida ? "seleccionada" : "disponible";
      button.setAttribute("aria-label", `Butaca ${id}, ${estado}${finalizada ? ", sesión finalizada" : ""}`);
      button.title = button.getAttribute("aria-label");
    }

    porId("free-count").textContent = finalizada ? "Sesión finalizada" : `${libres} de ${capacidad} libres`;
    porId("summary-film").textContent = pelicula.titulo;
    porId("summary-time").textContent = `${proyeccion.inicio}–${proyeccion.fin}${finalizada ? " · Finalizada" : ""}`;
    porId("session-room").textContent = proyeccion.sala;
    porId("selected-count").textContent = seleccion.size;
    porId("booked-count").textContent = propias.size;
    porId("legend-booked").hidden = !propias.size;
    porId("reserve-label").textContent = seleccion.size ? `Reservar ${cantidadButacas(seleccion.size)}` : "Reservar butacas";
    releaseButton.hidden = !propias.size;
    releaseButton.textContent = paraLiberar.size ? `Liberar ${cantidadButacas(paraLiberar.size)}` : "Liberar toda la reserva";
    reserveButton.disabled = finalizada || !seleccion.size;
    releaseButton.disabled = finalizada;
    mostrarChips(propias, finalizada);
  }

  reserveButton.addEventListener("click", () => {
    const resultado = reservas.reservar(proyeccion.id, [...seleccion]);
    if (resultado.error) {
      status.textContent = resultado.error;
      return;
    }
    seleccion.clear();
    actualizar();
    status.textContent = `Reserva confirmada. ${resultado.butacas.join(", ")}.`;
    releaseButton.focus({ preventScroll: true });
  });

  releaseButton.addEventListener("click", () => {
    const butacas = paraLiberar.size ? paraLiberar : reservas.propias(proyeccion.id);
    const resultado = reservas.liberar(proyeccion.id, [...butacas]);
    if (resultado.error) {
      status.textContent = resultado.error;
      return;
    }
    paraLiberar.clear();
    actualizar();
    status.textContent = `Se han liberado ${cantidadButacas(resultado.butacas.length)}: ${resultado.butacas.join(", ")}.`;
    enfocarButaca(resultado.butacas[0]);
  });

  porId("booking-grid").hidden = false;
  porId("load-status").hidden = true;
  mostrarPlano();
  actualizar();
}

iniciar().catch(error => {
  porId("load-status").textContent = "No se pudo cargar la cartelera. Recarga la página para volver a intentarlo.";
  console.error(error);
});
