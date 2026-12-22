package es.stemgranada.ed.programacion;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Representa una proyección de una película en un horario concreto.
 *
 * <p>Una proyección guarda la {@link Pelicula} proyectada, su horario
 * y una matriz de {@link Butaca} que permite gestionar la asistencia
 * de los {@link Cliente} registrados.</p>
 *
 * @version 1.3
 * @since 1.0
 * @see Pelicula
 * @see Butaca
 * @see Cliente
 */
public class Proyeccion {

    /**
     * Número total de filas de butacas: {@value #NUM_FILAS}.
     */
    private static final int NUM_FILAS = 10;

    /**
     * Número total de columnas de butacas: {@value #NUM_COLUMNAS}.
     */
    private static final int NUM_COLUMNAS = 20;

    private Pelicula pelicula;
    private LocalTime inicio;
    private LocalTime fin;
    private final String codigo;
    private static int contadorProyecciones = 0;
    private Butaca[][] butacas;

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Crea una proyección con su película y su horario.
     *
     * <p>Al crear la proyección se genera automáticamente un código único
     * y se inicializa la matriz de butacas mediante
     * {@link #inicializarButacas()}.</p>
     *
     * @param pelicula Película proyectada.
     * @param inicio Hora de inicio.
     * @param fin Hora de fin.
     */
    public Proyeccion(Pelicula pelicula, LocalTime inicio, LocalTime fin) {
        this.pelicula = pelicula;
        this.inicio = inicio;
        this.fin = fin;
        this.codigo = generarCodigo();
        this.butacas = new Butaca[NUM_FILAS][NUM_COLUMNAS];
        inicializarButacas();
    }

    /**
     * Devuelve la película asociada a la proyección.
     *
     * @return Película de la proyección.
     */
    public Pelicula getPelicula() {
        return pelicula;
    }

    /**
     * Devuelve la hora de inicio de la proyección.
     *
     * @return Hora de inicio.
     */
    public LocalTime getInicio() {
        return inicio;
    }

    /**
     * Devuelve la hora de fin de la proyección.
     *
     * @return Hora de fin.
     */
    public LocalTime getFin() {
        return fin;
    }

    /**
     * Devuelve el código identificador de la proyección.
     *
     * @return Código de la proyección.
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve la matriz de butacas de la proyección.
     *
     * @return Matriz de {@link Butaca}.
     */
    public Butaca[][] getButacas() {
        return butacas;
    }

    /**
     * Genera automáticamente el código de la proyección.
     *
     * @return Código generado con formato {@code PR001}, {@code PR002}, etc.
     */
    private String generarCodigo() {
        contadorProyecciones++;
        return String.format("PR%03d", contadorProyecciones);
    }

    /**
     * Inicializa la matriz de butacas de la proyección.
     *
     * <p>Cada {@link Butaca} se crea con un identificador formado por
     * el número de fila y la letra de columna.</p>
     */
    private void inicializarButacas() {
        for (int i = 0; i < NUM_FILAS; i++) {
            for (int j = 0; j < NUM_COLUMNAS; j++) {
                String identificadorButaca = (i + 1) + String.valueOf((char) ('A' + j));
                butacas[i][j] = new Butaca(identificadorButaca);
            }
        }
    }

    /**
     * Comprueba si una posición de butaca existe dentro de la matriz.
     *
     * @param fila Fila de la butaca.
     * @param columna Columna de la butaca.
     * @return {@code true} si la posición existe, {@code false} si no existe.
     */
    public boolean posicionButacaValida(int fila, int columna) {
        boolean posicionValida = false;

        if (fila >= 0 && fila < NUM_FILAS && columna >= 0 && columna < NUM_COLUMNAS) {
            posicionValida = true;
        }

        return posicionValida;
    }

    /**
     * Comprueba si una butaca concreta está libre.
     *
     * @param fila Fila de la butaca.
     * @param columna Columna de la butaca.
     * @return {@code true} si la butaca está libre, {@code false} si está ocupada.
     */
    public boolean butacaLibre(int fila, int columna) {
        boolean butacaDisponible = false;

        if (!butacas[fila][columna].estaOcupada()) {
            butacaDisponible = true;
        }

        return butacaDisponible;
    }

    /**
     * Comprueba si un cliente tiene alguna butaca asignada en esta proyección.
     *
     * @param dni DNI del cliente.
     * @return {@code true} si el cliente ya tiene butaca, {@code false} si no la tiene.
     */
    public boolean clienteYaTieneButaca(String dni) {
        boolean clienteTieneButaca = false;

        for (int i = 0; i < NUM_FILAS; i++) {
            for (int j = 0; j < NUM_COLUMNAS; j++) {
                if (perteneceAlCliente(butacas[i][j], dni)) {
                    clienteTieneButaca = true;
                }
            }
        }

        return clienteTieneButaca;
    }

    /**
     * Asigna una butaca válida y libre al cliente.
     *
     * @param cliente Cliente que quiere registrarse.
     * @param fila Fila de la butaca.
     * @param columna Columna de la butaca.
     * @return {@code true} si la butaca se asigna correctamente, {@code false} si no.
     * @see #butacaLibre(int, int)
     */
    public boolean asignarButaca(Cliente cliente, int fila, int columna) {
        boolean butacaAsignada = false;

        if (posicionButacaValida(fila, columna) && butacaLibre(fila, columna)) {
            butacas[fila][columna].ocuparButaca(cliente);
            butacaAsignada = true;
        }

        return butacaAsignada;
    }

    /**
     * Cancela la asistencia de un cliente liberando todas sus butacas.
     *
     * @param dni DNI del cliente.
     * @return {@code true} si se cancela correctamente, {@code false} si el cliente
     *         no tenía butaca en esta proyección.
     * @see Butaca#liberarButaca()
     */
    public boolean cancelarAsistencia(String dni) {
        boolean asistenciaCancelada = false;

        for (int i = 0; i < NUM_FILAS; i++) {
            for (int j = 0; j < NUM_COLUMNAS; j++) {
                if (perteneceAlCliente(butacas[i][j], dni)) {
                    butacas[i][j].liberarButaca();
                    asistenciaCancelada = true;
                }
            }
        }

        return asistenciaCancelada;
    }

    /**
     * Libera un conjunto de butacas si todas pertenecen al cliente.
     *
     * @param dni DNI del cliente.
     * @param posiciones Butacas que se quieren liberar.
     * @return Si se ha liberado el conjunto completo.
     */
    public boolean liberarButacas(String dni, List<PosicionButaca> posiciones) {
        if (!posicionesValidas(posiciones) || new HashSet<>(posiciones).size() != posiciones.size()
                || posiciones.stream().anyMatch(posicion -> !perteneceAlCliente(
                        butacas[posicion.fila()][posicion.columna()], dni))) {
            return false;
        }
        posiciones.forEach(posicion -> butacas[posicion.fila()][posicion.columna()].liberarButaca());
        return true;
    }

    boolean posicionesValidas(List<PosicionButaca> posiciones) {
        return !posiciones.isEmpty() && posiciones.stream().allMatch(posicion -> posicion != null
                && posicionButacaValida(posicion.fila(), posicion.columna()));
    }

    private boolean perteneceAlCliente(Butaca butaca, String dni) {
        return butaca.estaOcupada() && butaca.getCliente().getDni().equalsIgnoreCase(dni);
    }

    /**
     * Coordenadas de una butaca en el plano, con origen en cero.
     *
     * @param fila Índice de fila.
     * @param columna Índice de columna.
     */
    public record PosicionButaca(int fila, int columna) {
    }

    /**
     * Cuenta el número total de asistentes de la proyección a partir de las butacas ocupadas.
     *
     * @return Número total de asistentes.
     */
    public int numeroAsistentes() {
        int totalAsistentes = 0;

        for (int i = 0; i < NUM_FILAS; i++) {
            for (int j = 0; j < NUM_COLUMNAS; j++) {
                if (butacas[i][j].estaOcupada()) {
                    totalAsistentes++;
                }
            }
        }

        return totalAsistentes;
    }

    /**
     * Devuelve el listado ordenado de asistentes de la proyección.
     *
     * <p>Cada línea muestra los datos del cliente y la butaca ocupada.
     * Si no hay asistentes, devuelve un mensaje indicándolo.</p>
     *
     * @return Texto con el listado ordenado de asistentes.
     */
    public String mostrarAsistentesOrdenados() {
        ArrayList<String> asistentesRegistrados = new ArrayList<>();
        String listadoAsistentes = "";

        for (int i = 0; i < NUM_FILAS; i++) {
            for (int j = 0; j < NUM_COLUMNAS; j++) {
                if (butacas[i][j].estaOcupada()) {
                    String lineaAsistente =
                            butacas[i][j].getCliente().toString() +
                            " | Butaca: " + butacas[i][j].getIdentificador();

                    asistentesRegistrados.add(lineaAsistente);
                }
            }
        }

        for (int i = 0; i < asistentesRegistrados.size() - 1; i++) {
            for (int j = i + 1; j < asistentesRegistrados.size(); j++) {
                if (asistentesRegistrados.get(i).compareToIgnoreCase(asistentesRegistrados.get(j)) > 0) {
                    String textoTemporal = asistentesRegistrados.get(i);
                    asistentesRegistrados.set(i, asistentesRegistrados.get(j));
                    asistentesRegistrados.set(j, textoTemporal);
                }
            }
        }

        if (asistentesRegistrados.isEmpty()) {
            listadoAsistentes = "No hay clientes registrados en esta proyección.";
        } else {
            for (int i = 0; i < asistentesRegistrados.size(); i++) {
                listadoAsistentes += asistentesRegistrados.get(i) + "\n";
            }
        }

        return listadoAsistentes;
    }

    /**
     * Devuelve una representación visual de la matriz de butacas.
     *
     * <p>Las columnas se muestran con letras y las filas con números.
     * Las butacas disponibles se representan con {@code [O]}
     * y las ocupadas con {@code [X]}.</p>
     *
     * @return Texto con la matriz de butacas.
     */
    public String mostrarButacas() {
        String resultado = "    ";

        for (int j = 0; j < NUM_COLUMNAS; j++) {
            resultado += (char) ('A' + j) + "   ";
        }

        resultado += "\n";

        for (int i = 0; i < NUM_FILAS; i++) {
            if (i + 1 < 10) {
                resultado += " ";
            }

            resultado += (i + 1) + "  ";

            for (int j = 0; j < NUM_COLUMNAS; j++) {
                if (butacas[i][j].estaOcupada()) {
                    resultado += "[X] ";
                } else {
                    resultado += "[O] ";
                }
            }

            resultado += "\n";
        }

        return resultado;
    }

    /**
     * Comprueba si la proyección ya ha finalizado para una hora dada.
     *
     * @param hora Hora que se quiere comprobar.
     * @return {@code true} si la proyección ya ha finalizado, {@code false} si no.
     */
    public boolean proyeccionFinalizada(LocalTime hora) {
        boolean proyeccionTerminada = false;

        if (hora.isAfter(fin) || hora.equals(fin)) {
            proyeccionTerminada = true;
        }

        return proyeccionTerminada;
    }

    /**
     * Devuelve una representación en texto de la proyección.
     *
     * @return Información de la proyección.
     */
    @Override
    public String toString() {
        String horaInicio = inicio.format(FORMATO_HORA);
        String horaFin = fin.format(FORMATO_HORA);

        return codigo + " - " + pelicula.getTitulo() + " - De " + horaInicio + " a " + horaFin;
    }
}