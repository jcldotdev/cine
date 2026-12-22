package es.stemgranada.ed.programacion.consola;

import es.stemgranada.ed.programacion.Cliente;
import es.stemgranada.ed.programacion.Pelicula;

import java.time.LocalTime;

public class Faker {

    private static final String[] NOMBRES_CLIENTE = {
            "Javier", "Lucía", "Carlos", "Marta", "Pablo", "Elena", "Sergio", "Laura",
            "Álvaro", "Carmen", "Raúl", "Paula", "Diego", "Sara", "Adrián", "Nuria"
    };

    private static final String[] APELLIDOS_CLIENTE = {
            "García", "López", "Martínez", "Sánchez", "Fernández", "Pérez", "Gómez", "Ruiz",
            "Díaz", "Moreno", "Álvarez", "Muñoz", "Romero", "Alonso", "Navarro", "Torres"
    };

    private static final String[] TITULOS_PELICULA = {
            "Origen", "Interstellar", "Akira", "El Padrino", "Gladiator", "Pesadilla Antes de Navidad",
            "El Señor de los Anillos", "El Truco Final", "Up", "Dune", "Memento", "El Caballero Oscuro"
    };

    private static final String[] GENEROS_PELICULA = {
            "Ciencia ficción", "Drama", "Acción", "Animación", "Thriller", "Aventura"
    };

    private static final int[] CLASIFICACIONES = {0, 7, 12, 16, 18};

    /**
     * Devuelve un entero aleatorio entre mínimo y máximo, ambos incluidos.
     *
     * @param minimo valor mínimo
     * @param maximo valor máximo
     * @return número aleatorio dentro del rango
     */
    public static int generarEnteroAleatorio(int minimo, int maximo) {
        int numeroAleatorio = (int) (Math.random() * (maximo - minimo + 1)) + minimo;
        return numeroAleatorio;
    }

    /**
     * Devuelve un elemento aleatorio de un array de textos.
     *
     * @param opciones array del que se quiere extraer un valor
     * @return texto aleatorio del array
     */
    public static String generarTextoAleatorio(String[] opciones) {
        int posicionAleatoria = generarEnteroAleatorio(0, opciones.length - 1);
        String textoAleatorio = opciones[posicionAleatoria];
        return textoAleatorio;
    }

    /**
     * Genera un nombre aleatorio.
     *
     * @return nombre aleatorio
     */
    public static String generarNombreCliente() {
        String nombreCliente = generarTextoAleatorio(NOMBRES_CLIENTE);
        return nombreCliente;
    }

    /**
     * Genera unos apellidos aleatorios.
     *
     * @return apellidos aleatorios
     */
    public static String generarApellidosCliente() {
        String apellidosCliente =
                generarTextoAleatorio(APELLIDOS_CLIENTE) + " " + generarTextoAleatorio(APELLIDOS_CLIENTE);

        return apellidosCliente;
    }

    /**
     * Genera un DNI sencillo con 8 números y una letra.
     *
     * @return dni aleatorio
     */
    public static String generarDniCliente() {
        int numeroDni = generarEnteroAleatorio(10000000, 99999999);
        char letraDni = (char) ('A' + generarEnteroAleatorio(0, 25));
        String dniCliente = numeroDni + String.valueOf(letraDni);
        return dniCliente;
    }

    /**
     * Genera una edad aleatoria para cliente.
     *
     * @return edad aleatoria
     */
    public static int generarEdadCliente() {
        int edadCliente = generarEnteroAleatorio(5, 80);
        return edadCliente;
    }

    /**
     * Genera un cliente aleatorio.
     *
     * @return cliente aleatorio
     */
    public static Cliente generarCliente() {
        Cliente clienteGenerado = new Cliente(
                generarNombreCliente(),
                generarApellidosCliente(),
                generarDniCliente(),
                generarEdadCliente()
        );

        return clienteGenerado;
    }

    /**
     * Genera un título de película aleatorio.
     *
     * @return título aleatorio
     */
    public static String generarTituloPelicula() {
        String tituloPelicula = generarTextoAleatorio(TITULOS_PELICULA);
        return tituloPelicula;
    }

    /**
     * Genera una duración aleatoria.
     *
     * @return duración en minutos
     */
    public static int generarDuracionPelicula() {
        int duracionPelicula = generarEnteroAleatorio(80, 180);
        return duracionPelicula;
    }

    /**
     * Genera una clasificación aleatoria.
     *
     * @return clasificación por edades
     */
    public static int generarClasificacionPelicula() {
        int posicionAleatoria = generarEnteroAleatorio(0, CLASIFICACIONES.length - 1);
        int clasificacion = CLASIFICACIONES[posicionAleatoria];
        return clasificacion;
    }

    /**
     * Genera un género aleatorio.
     *
     * @return género aleatorio
     */
    public static String generarGeneroPelicula() {
        String generoPelicula = generarTextoAleatorio(GENEROS_PELICULA);
        return generoPelicula;
    }

    /**
     * Genera una película aleatoria.
     *
     * @return película aleatoria
     */
    public static Pelicula generarPelicula() {
        Pelicula peliculaGenerada = new Pelicula(
                generarTituloPelicula(),
                generarDuracionPelicula(),
                generarClasificacionPelicula(),
                generarGeneroPelicula()
        );

        return peliculaGenerada;
    }

    /**
     * Genera una hora de inicio de proyección en bloques sencillos.
     *
     * @return hora de inicio
     */
    public static LocalTime generarHoraInicioProyeccion() {
        int[] horasPosibles = {10, 12, 16, 18, 20, 22};
        int posicionAleatoria = generarEnteroAleatorio(0, horasPosibles.length - 1);
        LocalTime horaInicio = LocalTime.of(horasPosibles[posicionAleatoria], 0);
        return horaInicio;
    }

    /**
     * Genera una hora de fin a partir de la duración de la película.
     *
     * @param horaInicio hora de inicio
     * @param duracion duración de la película
     * @return hora de fin
     */
    public static LocalTime generarHoraFinProyeccion(LocalTime horaInicio, int duracion) {
        LocalTime horaFin = horaInicio.plusMinutes(duracion);
        return horaFin;
    }
}