package es.stemgranada.ed.programacion.demo;

import es.stemgranada.ed.programacion.Butaca;
import es.stemgranada.ed.programacion.Cine;
import es.stemgranada.ed.programacion.Cliente;
import es.stemgranada.ed.programacion.Pelicula;
import es.stemgranada.ed.programacion.Proyeccion;
import es.stemgranada.ed.programacion.Sala;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/** Exporta el escenario reproducible de la cartelera estática. */
public final class ExportarDemo {

    private static final LocalTime HORA_DEMO = LocalTime.of(18, 10);
    private static final LocalTime HORA_CARGA = LocalTime.of(9, 0);

    private ExportarDemo() {
    }

    /** Escribe en la salida estándar el escenario JSON derivado del dominio. */
    public static void main(String[] args) {
        Cine cine = new Cine("Cine", "Granada", "España", "C001");
        List<Ficha> fichas = List.of(
                new Ficha(new Pelicula("La ciudad de las horas", 112, 12, "Ciencia ficción"), "ciudad",
                        LocalTime.of(18, 45), LocalTime.of(21, 15)),
                new Ficha(new Pelicula("El silencio del mármol", 104, 16, "Thriller"), "marmol",
                        LocalTime.of(18, 30), LocalTime.of(21, 0)),
                new Ficha(new Pelicula("Kilómetro cero", 98, 0, "Comedia"), "kilometro",
                        LocalTime.of(15, 45), LocalTime.of(20, 45))
        );
        List<Sesion> sesiones = new ArrayList<>();
        Random generador = new Random(217);
        for (int indice = 0; indice < fichas.size(); indice++) {
            Ficha ficha = fichas.get(indice);
            Sala sala = new Sala("Sala %02d".formatted(indice + 1));
            cine.aniadirPelicula(ficha.pelicula());
            cine.aniadirSala(sala);
            for (LocalTime inicio : List.of(ficha.primera(), ficha.segunda())) {
                Proyeccion proyeccion = new Proyeccion(ficha.pelicula(), inicio,
                        inicio.plusMinutes(ficha.pelicula().getDuracion()));
                if (!sala.programarProyeccion(proyeccion)) {
                    throw new IllegalStateException("Solapamiento en el escenario de demostración");
                }
                sembrarOcupacion(cine, proyeccion, generador);
                sesiones.add(new Sesion(sala, proyeccion));
            }
        }

        Butaca[][] plano = sesiones.getFirst().proyeccion().getButacas();
        try (PrintWriter salida = new PrintWriter(System.out, false, StandardCharsets.UTF_8)) {
            salida.println("{");
            salida.printf("  \"horaDemo\": %s,%n", cadena(HORA_DEMO.toString()));
            salida.println("  \"plano\": [");
            salida.println(Arrays.stream(plano)
                    .map(fila -> Arrays.stream(fila).map(Butaca::getIdentificador).map(ExportarDemo::cadena)
                            .collect(Collectors.joining(", ", "    [", "]")))
                    .collect(Collectors.joining(",\n")));
            salida.println("  ],");
            salida.println("  \"peliculas\": [");
            salida.println(fichas.stream().map(ExportarDemo::formatearPelicula).collect(Collectors.joining(",\n")));
            salida.println("  ],");
            salida.println("  \"proyecciones\": [");
            salida.println(sesiones.stream().map(ExportarDemo::formatearSesion).collect(Collectors.joining(",\n")));
            salida.println("  ]");
            salida.println("}");
        }
    }

    private static void sembrarOcupacion(Cine cine, Proyeccion proyeccion, Random generador) {
        Butaca[][] butacas = proyeccion.getButacas();
        for (int fila = 0; fila < butacas.length; fila++) {
            for (int columna = 0; columna < butacas[fila].length; columna++) {
                double probabilidad = fila >= 3 && fila <= 7 && columna >= 4 && columna <= 15 ? 0.58 : 0.14;
                if (generador.nextDouble() < probabilidad) {
                    String dni = proyeccion.getCodigo() + "-" + butacas[fila][columna].getIdentificador();
                    Cliente cliente = new Cliente("Asistente", "Demo", dni, 30);
                    cine.aniadirCliente(cliente);
                    if (!cine.registrarClienteEnProyeccion(cliente, proyeccion.getCodigo(), fila, columna, HORA_CARGA).getFirst()) {
                        throw new IllegalStateException("No se pudo ocupar " + dni);
                    }
                }
            }
        }
    }

    private static String formatearPelicula(Ficha ficha) {
        Pelicula pelicula = ficha.pelicula();
        return "    {\"id\": %s, \"titulo\": %s, \"genero\": %s, \"duracion\": %d, \"clasificacion\": %d, \"cartel\": %s}"
                .formatted(cadena(pelicula.getCodigo()), cadena(pelicula.getTitulo()), cadena(pelicula.getGenero()),
                        pelicula.getDuracion(), pelicula.getClasificacion(), cadena(ficha.cartel()));
    }

    private static String formatearSesion(Sesion sesion) {
        Proyeccion proyeccion = sesion.proyeccion();
        String ocupadas = Arrays.stream(proyeccion.getButacas()).flatMap(Arrays::stream)
                .filter(Butaca::estaOcupada).map(Butaca::getIdentificador).map(ExportarDemo::cadena)
                .collect(Collectors.joining(", ", "[", "]"));
        return "    {\"id\": %s, \"pelicula\": %s, \"sala\": %s, \"inicio\": %s, \"fin\": %s, \"ocupadas\": %s}"
                .formatted(cadena(proyeccion.getCodigo()), cadena(proyeccion.getPelicula().getCodigo()),
                        cadena(sesion.sala().getIdentificador()), cadena(proyeccion.getInicio().toString()),
                        cadena(proyeccion.getFin().toString()), ocupadas);
    }

    private static String cadena(String texto) {
        return "\"" + texto.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\b", "\\b").replace("\f", "\\f").replace("\n", "\\n")
                .replace("\r", "\\r").replace("\t", "\\t") + "\"";
    }

    private record Ficha(Pelicula pelicula, String cartel, LocalTime primera, LocalTime segunda) {
    }

    private record Sesion(Sala sala, Proyeccion proyeccion) {
    }
}
