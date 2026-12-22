package es.stemgranada.ed.programacion;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import es.stemgranada.ed.programacion.Proyeccion.PosicionButaca;

/**
 * Representa un cine dentro del sistema.
 *
 * <p>Un cine guarda sus datos básicos y las colecciones de {@link Sala},
 * {@link Pelicula} y {@link Cliente} registradas. Además, permite gestionar
 * películas, salas, clientes y operaciones relacionadas con las
 * {@link Proyeccion} programadas.</p>
 *
 * @version 1.3
 * @since 1.0
 * @see Sala
 * @see Pelicula
 * @see Cliente
 * @see Proyeccion
 */
public class Cine {

    private String nombre;
    private String ciudad;
    private String pais;
    private final String codigo;
    private ArrayList<Sala> salas;
    private ArrayList<Pelicula> peliculas;
    private ArrayList<Cliente> clientes;

    /**
     * Crea un cine con sus datos básicos.
     *
     * @param nombre Nombre del cine.
     * @param ciudad Ciudad donde se encuentra.
     * @param pais País donde se encuentra.
     * @param codigo Código identificador del cine.
     */
    public Cine(String nombre, String ciudad, String pais, String codigo) {
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.pais = pais;
        this.codigo = codigo;
        this.salas = new ArrayList<>();
        this.peliculas = new ArrayList<>();
        this.clientes = new ArrayList<>();
    }

    /**
     * Devuelve el nombre del cine.
     *
     * @return Nombre del cine.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve la ciudad del cine.
     *
     * @return Ciudad del cine.
     */
    public String getCiudad() {
        return ciudad;
    }

    /**
     * Devuelve el país del cine.
     *
     * @return País del cine.
     */
    public String getPais() {
        return pais;
    }

    /**
     * Devuelve el código del cine.
     *
     * @return Código del cine.
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve la lista de salas registradas en el cine.
     *
     * @return Lista de {@link Sala}.
     */
    public ArrayList<Sala> getSalas() {
        return salas;
    }

    /**
     * Devuelve la lista de películas registradas en el cine.
     *
     * @return Lista de {@link Pelicula}.
     */
    public ArrayList<Pelicula> getPeliculas() {
        return peliculas;
    }

    /**
     * Devuelve la lista de clientes registrados en el cine.
     *
     * @return Lista de {@link Cliente}.
     */
    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    /**
     * Comprueba si una película ya existe en el cine a partir de su título.
     *
     * @param tituloNuevaPelicula Título de la película.
     * @return {@code true} si la película existe, {@code false} si no existe.
     */
    public boolean existePelicula(String tituloNuevaPelicula) {
        boolean existe = false;

        for (Pelicula pelicula : peliculas) {
            if (tituloNuevaPelicula.equalsIgnoreCase(pelicula.getTitulo())) {
                existe = true;
            }
        }

        return existe;
    }

    /**
     * Añade una película al cine si no existe otra con el mismo título.
     *
     * @param nuevaPelicula Película que se quiere añadir.
     * @return {@code true} si se añade correctamente, {@code false} si ya existía.
     * @see #existePelicula(String)
     */
    public boolean aniadirPelicula(Pelicula nuevaPelicula) {
        boolean peliculaAniadida = false;

        if (!existePelicula(nuevaPelicula.getTitulo())) {
            peliculas.add(nuevaPelicula);
            peliculaAniadida = true;
        }

        return peliculaAniadida;
    }

    /**
     * Busca una película a partir de su código.
     *
     * @param codigoPelicula Código de la película.
     * @return Película encontrada o {@code null} si no existe.
     */
    public Pelicula buscarPeliculaPorCodigo(String codigoPelicula) {
        Pelicula resultadoBuscarPelicula = null;

        for (Pelicula pelicula : peliculas) {
            if (codigoPelicula.equalsIgnoreCase(pelicula.getCodigo())) {
                resultadoBuscarPelicula = pelicula;
            }
        }

        return resultadoBuscarPelicula;
    }

    /**
     * Borra una película del cine a partir de su código.
     *
     * @param codigoPelicula Código de la película.
     * @return {@code true} si se borra correctamente, {@code false} si no existe.
     * @see #buscarPeliculaPorCodigo(String)
     */
    public boolean borrarPelicula(String codigoPelicula) {
        Pelicula peliculaABorrar = buscarPeliculaPorCodigo(codigoPelicula);
        boolean peliculaBorrada = false;

        if (peliculaABorrar != null) {
            peliculas.remove(peliculaABorrar);
            peliculaBorrada = true;
        }

        return peliculaBorrada;
    }

    /**
     * Devuelve las proyecciones registradas de una película concreta.
     *
     * @param peliculaBuscada Película de la que se quieren consultar las proyecciones.
     * @return Texto con las proyecciones encontradas o un mensaje si no tiene ninguna.
     * @see Sala#getProyecciones()
     */
    public String mostrarProyeccionesDePelicula(Pelicula peliculaBuscada) {
        String mensajeProyecciones = "Proyecciones de la película " + peliculaBuscada.getTitulo() + ":\n";
        boolean hayProyeccionesDeLaPelicula = false;

        for (Sala sala : salas) {
            for (Proyeccion proyeccion : sala.getProyecciones()) {
                if (proyeccion.getPelicula().getCodigo().equalsIgnoreCase(peliculaBuscada.getCodigo())) {
                    mensajeProyecciones += proyeccion + " | Sala: " + sala.getIdentificador() + "\n";
                    hayProyeccionesDeLaPelicula = true;
                }
            }
        }

        if (!hayProyeccionesDeLaPelicula) {
            mensajeProyecciones += "No hay proyecciones registradas para esta película.";
        }

        return mensajeProyecciones;
    }

    /**
     * Comprueba si una sala ya existe en el cine a partir de su identificador.
     *
     * @param identificadorNuevaSala Identificador de la sala.
     * @return {@code true} si la sala existe, {@code false} si no existe.
     */
    public boolean existeSala(String identificadorNuevaSala) {
        boolean existe = false;

        for (Sala sala : salas) {
            if (identificadorNuevaSala.equalsIgnoreCase(sala.getIdentificador())) {
                existe = true;
            }
        }

        return existe;
    }

    /**
     * Añade una sala al cine si no existe otra con el mismo identificador.
     *
     * @param nuevaSala Sala que se quiere añadir.
     * @return {@code true} si se añade correctamente, {@code false} si ya existía.
     * @see #existeSala(String)
     */
    public boolean aniadirSala(Sala nuevaSala) {
        boolean salaAniadida = false;

        if (!existeSala(nuevaSala.getIdentificador())) {
            salas.add(nuevaSala);
            salaAniadida = true;
        }

        return salaAniadida;
    }

    /**
     * Busca una sala a partir de su identificador.
     *
     * @param identificadorSala Identificador de la sala.
     * @return Sala encontrada o {@code null} si no existe.
     */
    public Sala buscarSala(String identificadorSala) {
        Sala resultadoBuscarSala = null;

        for (Sala sala : salas) {
            if (sala.getIdentificador().equalsIgnoreCase(identificadorSala)) {
                resultadoBuscarSala = sala;
            }
        }

        return resultadoBuscarSala;
    }

    /**
     * Borra una sala del cine a partir de su identificador.
     *
     * @param identificadorSala Identificador de la sala.
     * @return {@code true} si se borra correctamente, {@code false} si no existe.
     * @see #buscarSala(String)
     */
    public boolean borrarSala(String identificadorSala) {
        Sala salaABorrar = buscarSala(identificadorSala);
        boolean salaBorrada = false;

        if (salaABorrar != null) {
            salas.remove(salaABorrar);
            salaBorrada = true;
        }

        return salaBorrada;
    }

    /**
     * Busca una proyección en cualquiera de las salas del cine a partir de su código.
     *
     * @param codigoProyeccion Código de la proyección.
     * @return Proyección encontrada o {@code null} si no existe.
     * @see Sala#buscarProyeccion(String)
     */
    public Proyeccion buscarProyeccion(String codigoProyeccion) {
        Proyeccion proyeccionEncontrada = null;

        for (Sala sala : salas) {
            Proyeccion proyeccion = sala.buscarProyeccion(codigoProyeccion);

            if (proyeccion != null) {
                proyeccionEncontrada = proyeccion;
            }
        }

        return proyeccionEncontrada;
    }

    /**
     * Cancela una proyección del cine a partir de su código.
     *
     * <p>Significado de las posiciones del array devuelto:</p>
     * <ul>
     *   <li>[0] es {@code true} si la proyección se ha cancelado correctamente.</li>
     *   <li>[1] es {@code true} si la proyección pertenece a alguna sala del cine.</li>
     *   <li>[2] es {@code true} si la proyección no ha finalizado todavía.</li>
     *   <li>[3] es {@code true} si la proyección existe.</li>
     * </ul>
     *
     * @param codigoProyeccion Código de la proyección que se quiere cancelar.
     * @param horaComprobacion Hora que se quiere usar para comprobar si la proyección ya ha finalizado.
     * @return Lista de booleanos con el resultado de la operación.
     * @see #buscarProyeccion(String)
     * @see Sala#contieneProyeccion(Proyeccion)
     * @see Sala#eliminarProyeccion(Proyeccion)
     * @see Proyeccion#proyeccionFinalizada(LocalTime)
     */
    public ArrayList<Boolean> cancelarProyeccion(String codigoProyeccion, LocalTime horaComprobacion) {
        ArrayList<Boolean> resultadosCancelacion =
                new ArrayList<>(Arrays.asList(false, false, false, false));

        Sala salaConProyeccion = null;
        Proyeccion proyeccionAEliminar = buscarProyeccion(codigoProyeccion);

        if (proyeccionAEliminar != null) {
            resultadosCancelacion.set(3, true);

            for (Sala sala : salas) {
                if (sala.contieneProyeccion(proyeccionAEliminar)) {
                    salaConProyeccion = sala;
                    resultadosCancelacion.set(1, true);
                }
            }

            if (salaConProyeccion != null) {
                if (!proyeccionAEliminar.proyeccionFinalizada(horaComprobacion)) {
                    resultadosCancelacion.set(2, true);
                    salaConProyeccion.eliminarProyeccion(proyeccionAEliminar);
                    resultadosCancelacion.set(0, true);
                }
            }
        }

        return resultadosCancelacion;
    }

    /**
     * Consulta la disponibilidad de una sala en una hora concreta.
     *
     * <p>Significado de las posiciones del array devuelto:</p>
     * <ul>
     *   <li>[0] es {@code true} si la consulta se ha realizado correctamente.</li>
     *   <li>[1] es {@code true} si la sala existe.</li>
     *   <li>[2] es {@code true} si la sala está disponible en esa hora.</li>
     * </ul>
     *
     * @param identificadorSala Identificador de la sala.
     * @param horaConsulta Hora que se quiere consultar.
     * @return Lista de booleanos con el resultado de la operación.
     * @see #buscarSala(String)
     * @see Sala#salaDisponible(LocalTime)
     */
    public ArrayList<Boolean> consultarDisponibilidadSala(String identificadorSala, LocalTime horaConsulta) {
        ArrayList<Boolean> resultadosConsulta =
                new ArrayList<>(Arrays.asList(false, false, false));

        Sala salaEncontrada = buscarSala(identificadorSala);

        if (salaEncontrada != null) {
            resultadosConsulta.set(1, true);

            if (salaEncontrada.salaDisponible(horaConsulta)) {
                resultadosConsulta.set(2, true);
            }

            resultadosConsulta.set(0, true);
        }

        return resultadosConsulta;
    }

    /**
     * Consulta la disponibilidad de una sala usando la hora actual del sistema.
     *
     * <p>Significado de las posiciones del array devuelto:</p>
     * <ul>
     *   <li>[0] es {@code true} si la consulta se ha realizado correctamente.</li>
     *   <li>[1] es {@code true} si la sala existe.</li>
     *   <li>[2] es {@code true} si la sala está disponible en la hora actual.</li>
     * </ul>
     *
     * @param identificadorSala Identificador de la sala.
     * @return Lista de booleanos con el resultado de la operación.
     * @see #consultarDisponibilidadSala(String, LocalTime)
     */
    public ArrayList<Boolean> consultarDisponibilidadSalaHoraActual(String identificadorSala) {
        LocalTime horaActual = LocalTime.now();
        ArrayList<Boolean> resultadosConsulta = consultarDisponibilidadSala(identificadorSala, horaActual);

        return resultadosConsulta;
    }

    /**
     * Comprueba si un cliente ya existe en el cine a partir de su DNI.
     *
     * @param dni DNI del cliente.
     * @return {@code true} si el cliente existe, {@code false} si no existe.
     */
    public boolean existeCliente(String dni) {
        boolean existe = false;

        for (Cliente cliente : clientes) {
            if (dni.equalsIgnoreCase(cliente.getDni())) {
                existe = true;
            }
        }

        return existe;
    }

    /**
     * Añade un cliente al cine si no existe otro con el mismo DNI.
     *
     * @param nuevoCliente Cliente que se quiere añadir.
     * @return {@code true} si se añade correctamente, {@code false} si ya existía.
     * @see #existeCliente(String)
     */
    public boolean aniadirCliente(Cliente nuevoCliente) {
        boolean clienteAniadido = false;

        if (!existeCliente(nuevoCliente.getDni())) {
            clientes.add(nuevoCliente);
            clienteAniadido = true;
        }

        return clienteAniadido;
    }

    /**
     * Busca un cliente a partir de su DNI.
     *
     * @param dni DNI del cliente.
     * @return Cliente encontrado o {@code null} si no existe.
     */
    public Cliente buscarCliente(String dni) {
        Cliente resultadoBuscarCliente = null;

        for (Cliente cliente : clientes) {
            if (cliente.getDni().equalsIgnoreCase(dni)) {
                resultadoBuscarCliente = cliente;
            }
        }

        return resultadoBuscarCliente;
    }

    /**
     * Borra un cliente del cine a partir de su DNI.
     *
     * @param dni DNI del cliente.
     * @return {@code true} si se borra correctamente, {@code false} si no existe.
     * @see #buscarCliente(String)
     */
    public boolean borrarCliente(String dni) {
        Cliente clienteABorrar = buscarCliente(dni);
        boolean clienteBorrado = false;

        if (clienteABorrar != null) {
            clientes.remove(clienteABorrar);
            clienteBorrado = true;
        }

        return clienteBorrado;
    }

    /**
     * Comprueba si un cliente ya está registrado en otra proyección
     * cuyo horario se solapa con la proyección indicada.
     *
     * @param cliente Cliente que se quiere comprobar.
     * @param proyeccionReferencia Proyección en la que se quiere registrar.
     * @return {@code true} si el cliente ya está en otra proyección solapada,
     *         {@code false} si no hay conflicto horario.
     * @see Proyeccion#clienteYaTieneButaca(String)
     */
    public boolean clienteEnOtraProyeccionMismaHora(Cliente cliente, Proyeccion proyeccionReferencia) {
        boolean conflictoHorario = false;

        for (Sala sala : salas) {
            for (Proyeccion proyeccion : sala.getProyecciones()) {
                if (proyeccion != proyeccionReferencia) {
                    boolean horariosSolapados =
                            proyeccionReferencia.getInicio().isBefore(proyeccion.getFin()) &&
                            proyeccionReferencia.getFin().isAfter(proyeccion.getInicio());

                    if (horariosSolapados && proyeccion.clienteYaTieneButaca(cliente.getDni())) {
                        conflictoHorario = true;
                    }
                }
            }
        }

        return conflictoHorario;
    }

    /**
     * Registra al cliente en una butaca de la proyección.
     *
     * @param cliente Cliente que se quiere registrar.
     * @param codigoProyeccion Código de la proyección.
     * @param fila Fila de la butaca.
     * @param columna Columna de la butaca.
     * @param horaComprobacion Hora usada para comprobar si la proyección ha finalizado.
     * @return Los resultados definidos en la operación para varias butacas.
     * @see #registrarClienteEnProyeccion(Cliente, String, List, LocalTime)
     */
    public ArrayList<Boolean> registrarClienteEnProyeccion(Cliente cliente, String codigoProyeccion, int fila, int columna, LocalTime horaComprobacion) {
        return registrarClienteEnProyeccion(cliente, codigoProyeccion,
                List.of(new PosicionButaca(fila, columna)), horaComprobacion);
    }

    /**
     * Reserva todas las butacas solicitadas o deja la proyección intacta.
     *
     * <ul>
     *   <li>[0] indica que la reserva se ha completado.</li>
     *   <li>[1] indica que la proyección existe.</li>
     *   <li>[2] indica que la proyección sigue abierta.</li>
     *   <li>[3] indica que la selección contiene posiciones válidas.</li>
     *   <li>[4] indica que todas las butacas seleccionadas están libres.</li>
     *   <li>[5] indica que la selección no repite ninguna butaca.</li>
     *   <li>[6] indica que el cliente no tiene otra proyección solapada.</li>
     * </ul>
     *
     * @param cliente Cliente que se quiere registrar.
     * @param codigoProyeccion Código de la proyección.
     * @param posiciones Lista de coordenadas de las butacas solicitadas.
     * @param horaComprobacion Hora usada para comprobar si la proyección ha finalizado.
     * @return Resultados de las comprobaciones efectuadas.
     */
    public ArrayList<Boolean> registrarClienteEnProyeccion(Cliente cliente, String codigoProyeccion,
            List<PosicionButaca> posiciones, LocalTime horaComprobacion) {
        ArrayList<Boolean> resultados = new ArrayList<>(Arrays.asList(false, false, false, false, false, false, false));
        Proyeccion proyeccion = buscarProyeccion(codigoProyeccion);
        if (proyeccion == null) return resultados;
        resultados.set(1, true);
        if (proyeccion.proyeccionFinalizada(horaComprobacion)) return resultados;
        resultados.set(2, true);
        if (!proyeccion.posicionesValidas(posiciones)) return resultados;
        resultados.set(3, true);
        if (posiciones.stream().anyMatch(posicion -> !proyeccion.butacaLibre(posicion.fila(), posicion.columna()))) {
            return resultados;
        }
        resultados.set(4, true);
        if (new HashSet<>(posiciones).size() != posiciones.size()) return resultados;
        resultados.set(5, true);
        if (clienteEnOtraProyeccionMismaHora(cliente, proyeccion)) return resultados;
        resultados.set(6, true);

        posiciones.forEach(posicion -> proyeccion.asignarButaca(cliente, posicion.fila(), posicion.columna()));
        resultados.set(0, true);
        return resultados;
    }

    /**
     * Libera solo las butacas solicitadas, siempre que todas pertenezcan al cliente
     * y la sesión siga abierta.
     *
     * @param cliente Titular de las butacas.
     * @param codigoProyeccion Código de la proyección.
     * @param posiciones Lista de coordenadas que se quieren liberar.
     * @param horaComprobacion Hora usada para comprobar si la proyección ha finalizado.
     * @return Si se ha liberado el conjunto completo.
     */
    public boolean liberarButacas(Cliente cliente, String codigoProyeccion,
            List<PosicionButaca> posiciones, LocalTime horaComprobacion) {
        Proyeccion proyeccion = buscarProyeccion(codigoProyeccion);
        return proyeccion != null && !proyeccion.proyeccionFinalizada(horaComprobacion)
                && proyeccion.liberarButacas(cliente.getDni(), posiciones);
    }

    /**
     * Cancela la asistencia de un cliente liberando todas sus butacas en la proyección.
     *
     * <p>Significado de las posiciones del array devuelto:</p>
     * <ul>
     *   <li>[0] es {@code true} si la asistencia se ha cancelado correctamente.</li>
     *   <li>[1] es {@code true} si la proyección existe.</li>
     *   <li>[2] es {@code true} si la proyección no ha finalizado todavía.</li>
     *   <li>[3] es {@code true} si el cliente estaba registrado en esa proyección.</li>
     * </ul>
     *
     * @param cliente Cliente cuya asistencia se quiere cancelar.
     * @param codigoProyeccion Código de la proyección.
     * @param horaComprobacion Hora que se quiere usar para comprobar si la proyección ya ha finalizado.
     * @return Lista de booleanos con el resultado de la operación.
     * @see #buscarProyeccion(String)
     * @see Proyeccion#proyeccionFinalizada(LocalTime)
     * @see Proyeccion#clienteYaTieneButaca(String)
     * @see Proyeccion#cancelarAsistencia(String)
     */
    public ArrayList<Boolean> cancelarAsistencia(Cliente cliente, String codigoProyeccion, LocalTime horaComprobacion) {
        ArrayList<Boolean> resultadosCancelacion =
                new ArrayList<>(Arrays.asList(false, false, false, false));

        Proyeccion proyeccionEncontrada = buscarProyeccion(codigoProyeccion);

        if (proyeccionEncontrada != null) {
            resultadosCancelacion.set(1, true);

            if (!proyeccionEncontrada.proyeccionFinalizada(horaComprobacion)) {
                resultadosCancelacion.set(2, true);

                if (proyeccionEncontrada.clienteYaTieneButaca(cliente.getDni())) {
                    resultadosCancelacion.set(3, true);

                    if (proyeccionEncontrada.cancelarAsistencia(cliente.getDni())) {
                        resultadosCancelacion.set(0, true);
                    }
                }
            }
        }

        return resultadosCancelacion;
    }

    /**
     * Devuelve los detalles básicos del cine.
     *
     * @return Texto con ciudad, país, código y número total de salas.
     */
    public String mostrarDetallesCine() {
        String detallesCine = "Nombre: " + nombre +
                " | Ciudad: " + ciudad +
                " | País: " + pais +
                " | Código: " + codigo +
                " | Número total de salas: " + salas.size();

        return detallesCine;
    }

    /**
     * Devuelve una representación en texto del cine y sus salas.
     *
     * @return Información del cine.
     */
    @Override
    public String toString() {
        String mensajeCine = "Cine " + codigo +
                " | Nombre: " + nombre +
                " | Ciudad: " + ciudad +
                " | País: " + pais +
                " | Salas:\n";

        for (Sala sala : salas) {
            mensajeCine += "   " + sala + "\n";
        }

        return mensajeCine;
    }
}