package es.stemgranada.ed.programacion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PeliculaTest {

    @Test
    void toString_muestraTP_siClasificacionEsCero() {

        Pelicula pelicula = new Pelicula("Toy Story", 90, 0, "Animacion");

        String resultado = pelicula.toString();

        assertTrue(resultado.contains("TP"));
    }
}