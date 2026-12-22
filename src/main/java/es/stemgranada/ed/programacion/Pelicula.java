package es.stemgranada.ed.programacion;

/**
 * Representa una película del sistema.
 *
 * <p>Una película contiene su título, duración, clasificación por edades,
 * género y un código identificador único generado automáticamente.</p>
 *
 * @version 1.2
 * @since 1.0
 * @see Proyeccion
 */
public class Pelicula {

    private String titulo;
    private int duracion;
    private int clasificacion;
    private String genero;
    private final String codigo;
    private static int contadorPeliculas = 0;

    /**
     * Crea una película con sus datos principales.
     *
     * @param titulo Título de la película.
     * @param duracion Duración en minutos.
     * @param clasificacion Clasificación por edades.
     * @param genero Género de la película.
     */
    public Pelicula(String titulo, int duracion, int clasificacion, String genero) {
        this.titulo = titulo;
        this.duracion = duracion;
        this.clasificacion = clasificacion;
        this.genero = genero;
        this.codigo = generarCodigo();
    }

    /**
     * Devuelve el título de la película.
     *
     * @return Título de la película.
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Modifica el título de la película.
     *
     * @param titulo Nuevo título.
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Devuelve la duración de la película.
     *
     * @return Duración en minutos.
     */
    public int getDuracion() {
        return duracion;
    }

    /**
     * Modifica la duración de la película.
     *
     * @param duracion Nueva duración.
     */
    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }

    /**
     * Devuelve la clasificación por edades.
     *
     * @return Clasificación por edades.
     */
    public int getClasificacion() {
        return clasificacion;
    }

    /**
     * Modifica la clasificación por edades.
     *
     * @param clasificacion Nueva clasificación.
     */
    public void setClasificacion(int clasificacion) {
        this.clasificacion = clasificacion;
    }

    /**
     * Devuelve el género de la película.
     *
     * @return Género de la película.
     */
    public String getGenero() {
        return genero;
    }

    /**
     * Modifica el género de la película.
     *
     * @param genero Nuevo género.
     */
    public void setGenero(String genero) {
        this.genero = genero;
    }

    /**
     * Devuelve el código identificador de la película.
     *
     * @return Código de la película.
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Genera automáticamente el código de la película.
     *
     * @return Código generado con formato {@code P001}, {@code P002}, etc.
     */
    private String generarCodigo() {
        contadorPeliculas++;
        return String.format("P%03d", contadorPeliculas);
    }

    /**
     * Devuelve una representación en texto de la película.
     *
     * @return Información de la película.
     */
    @Override
    public String toString() {
        String clasificacionTexto = "";

        if (clasificacion == 0) {
            clasificacionTexto = "TP";
        } else {
            clasificacionTexto = "+" + clasificacion;
        }

        return codigo + " - " + titulo + " | " + duracion + " min, " + clasificacionTexto + ", " + genero;
    }
}