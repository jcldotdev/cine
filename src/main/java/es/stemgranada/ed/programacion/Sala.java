package es.stemgranada.ed.programacion;

import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Representa una sala del cine.
 *
 * <p>Una sala tiene un identificador, una capacidad máxima fija y una lista
 * de {@link Proyeccion} programadas. Se encarga de gestionar las proyecciones
 * que pertenecen a dicha sala.</p>
 *
 * @version 1.3
 * @since 1.0
 * @see Cine
 * @see Proyeccion
 */
public class Sala {

    /**
     * Capacidad máxima por defecto de la sala: {@value #CAPACIDAD_MAXIMA}.
     */
    private static final int CAPACIDAD_MAXIMA = 200;

    private String identificador;
    private int capacidadMaxima;
    private ArrayList<Proyeccion> proyecciones;

    /**
     * Crea una sala con su identificador y la capacidad máxima por defecto.
     *
     * @param identificador Identificador de la sala.
     */
    public Sala(String identificador) {
        this.identificador = identificador;
        this.capacidadMaxima = CAPACIDAD_MAXIMA;
        this.proyecciones = new ArrayList<>();
    }

    /**
     * Devuelve el identificador de la sala.
     *
     * @return Identificador de la sala.
     */
    public String getIdentificador() {
        return identificador;
    }

    /**
     * Devuelve la capacidad máxima de la sala.
     *
     * @return Capacidad máxima de la sala.
     */
    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    /**
     * Devuelve la lista de proyecciones programadas en la sala.
     *
     * @return Lista de {@link Proyeccion}.
     */
    public ArrayList<Proyeccion> getProyecciones() {
        return proyecciones;
    }

    /**
     * Comprueba si una proyección existe en la sala a partir de su código.
     *
     * @param codigo Código de la proyección.
     * @return {@code true} si la proyección existe, {@code false} si no existe.
     */
    public boolean existeProyeccion(String codigo) {
        boolean existe = false;

        for (Proyeccion proyeccion : proyecciones) {
            if (codigo.equalsIgnoreCase(proyeccion.getCodigo())) {
                existe = true;
            }
        }

        return existe;
    }

    /**
     * Comprueba si una proyección concreta pertenece a la sala.
     *
     * @param proyeccionBuscada Proyección a comprobar.
     * @return {@code true} si la proyección está en la sala, {@code false} si no está.
     */
    public boolean contieneProyeccion(Proyeccion proyeccionBuscada) {
        boolean contiene = false;

        for (Proyeccion proyeccion : proyecciones) {
            if (proyeccion == proyeccionBuscada) {
                contiene = true;
            }
        }

        return contiene;
    }

    /**
     * Comprueba si una nueva proyección se solapa con alguna ya programada.
     *
     * @param nuevaProyeccion Proyección que se quiere programar.
     * @return {@code true} si hay solapamiento, {@code false} si no lo hay.
     */
    public boolean comprobarSolapamiento(Proyeccion nuevaProyeccion) {
        boolean haySolapamiento = false;

        for (Proyeccion proyeccionProgramada : proyecciones) {
            if (!haySolapamiento
                    && nuevaProyeccion.getInicio().isBefore(proyeccionProgramada.getFin())
                    && nuevaProyeccion.getFin().isAfter(proyeccionProgramada.getInicio())) {
                haySolapamiento = true;
            }
        }

        return haySolapamiento;
    }

    /**
     * Programa una nueva proyección si no se solapa con otra.
     *
     * @param nuevaProyeccion Proyección que se quiere añadir.
     * @return {@code true} si se programa correctamente, {@code false} si hay solapamiento.
     * @see #comprobarSolapamiento(Proyeccion)
     */
    public boolean programarProyeccion(Proyeccion nuevaProyeccion) {
        boolean proyeccionProgramada = false;

        if (!comprobarSolapamiento(nuevaProyeccion)) {
            proyecciones.add(nuevaProyeccion);
            proyeccionProgramada = true;
        }

        return proyeccionProgramada;
    }

    /**
     * Busca una proyección de la sala a partir de su código.
     *
     * @param codigo Código de la proyección.
     * @return Proyección encontrada o {@code null} si no existe.
     */
    public Proyeccion buscarProyeccion(String codigo) {
        Proyeccion proyeccionEncontrada = null;

        for (Proyeccion proyeccionProgramada : proyecciones) {
            if (codigo.equalsIgnoreCase(proyeccionProgramada.getCodigo())) {
                proyeccionEncontrada = proyeccionProgramada;
            }
        }

        return proyeccionEncontrada;
    }

    /**
     * Elimina una proyección concreta de la sala.
     *
     * @param proyeccionAEliminar Proyección que se quiere eliminar.
     * @return {@code true} si se elimina correctamente, {@code false} si no se elimina.
     * @see #contieneProyeccion(Proyeccion)
     */
    public boolean eliminarProyeccion(Proyeccion proyeccionAEliminar) {
        boolean proyeccionEliminada = false;

        if (proyeccionAEliminar != null && contieneProyeccion(proyeccionAEliminar)) {
            proyecciones.remove(proyeccionAEliminar);
            proyeccionEliminada = true;
        }

        return proyeccionEliminada;
    }

    /**
     * Comprueba si la sala está disponible en una hora concreta.
     *
     * @param hora Hora que se quiere comprobar.
     * @return {@code true} si la sala está disponible, {@code false} si está ocupada.
     */
    public boolean salaDisponible(LocalTime hora) {
        boolean disponible = true;

        for (Proyeccion proyeccion : proyecciones) {
            if (!hora.isBefore(proyeccion.getInicio())
                    && hora.isBefore(proyeccion.getFin())) {
                disponible = false;
            }
        }

        return disponible;
    }

    /**
     * Devuelve un resumen de la sala con su estado actual.
     *
     * @param horaActual Hora que se usa para comprobar si está ocupada.
     * @return Texto con identificador, capacidad y estado actual.
     * @see #salaDisponible(LocalTime)
     */
    public String mostrarResumenSala(LocalTime horaActual) {
        String estadoActual = "Disponible";

        if (!salaDisponible(horaActual)) {
            estadoActual = "Ocupada";
        }

        return "Sala " + identificador +
                " | Capacidad máxima: " + capacidadMaxima +
                " | Estado actual: " + estadoActual;
    }

    /**
     * Devuelve una representación en texto de la sala y sus proyecciones.
     *
     * @return Información de la sala.
     */
    @Override
    public String toString() {
        StringBuilder mensajeSala = new StringBuilder();

        mensajeSala.append("Sala ")
                .append(identificador)
                .append(" | Capacidad: ")
                .append(capacidadMaxima)
                .append(" | Proyecciones:\n");

        for (Proyeccion proyeccion : proyecciones) {
            mensajeSala.append("   ")
                    .append(proyeccion)
                    .append("\n");
        }

        return mensajeSala.toString();
    }
}