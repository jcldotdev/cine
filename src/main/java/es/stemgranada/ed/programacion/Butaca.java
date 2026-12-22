package es.stemgranada.ed.programacion;

/**
 * Representa una butaca de una proyección.
 *
 * <p>Una butaca tiene un identificador, un estado de ocupación y,
 * en caso de estar ocupada, una referencia al {@link Cliente} asignado.</p>
 *
 * @version 1.2
 * @since 1.0
 * @see Cliente
 * @see Proyeccion
 */
public class Butaca {

    private String identificador;
    private boolean ocupada;
    private Cliente cliente;

    /**
     * Crea una butaca con su identificador.
     *
     * <p>La butaca se inicializa como disponible y sin cliente asignado.</p>
     *
     * @param identificador Identificador de la butaca.
     */
    public Butaca(String identificador) {
        this.identificador = identificador;
        this.ocupada = false;
        this.cliente = null;
    }

    /**
     * Devuelve el identificador de la butaca.
     *
     * @return Identificador de la butaca.
     */
    public String getIdentificador() {
        return identificador;
    }

    /**
     * Comprueba si la butaca está ocupada.
     *
     * @return {@code true} si está ocupada, {@code false} si está libre.
     */
    public boolean estaOcupada() {
        return ocupada;
    }

    /**
     * Devuelve el cliente asociado a la butaca.
     *
     * @return Cliente asignado o {@code null} si la butaca está libre.
     */
    public Cliente getCliente() {
        return cliente;
    }

    /**
     * Ocupa la butaca con un cliente.
     *
     * @param cliente Cliente que ocupa la butaca.
     */
    public void ocuparButaca(Cliente cliente) {
        this.cliente = cliente;
        this.ocupada = true;
    }

    /**
     * Libera la butaca.
     */
    public void liberarButaca() {
        this.cliente = null;
        this.ocupada = false;
    }

    /**
     * Devuelve una representación en texto de la butaca.
     *
     * @return Información básica de la butaca.
     */
    @Override
    public String toString() {
        String estado = "Disponible";

        if (ocupada) {
            estado = "Ocupada";
        }

        return "Butaca " + identificador + " - " + estado;
    }
}
