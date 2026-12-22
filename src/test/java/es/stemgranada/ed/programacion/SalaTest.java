package es.stemgranada.ed.programacion;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class SalaTest {

    @Test
    void programarProyeccion_devuelveTrue_siNoHaySolapamiento() {

        Sala sala = new Sala("1");
        Pelicula peli = new Pelicula("Test", 120, 12, "Accion");
        Proyeccion proyeccion = new Proyeccion(peli, LocalTime.of(10, 0), LocalTime.of(12, 0));

        boolean resultado = sala.programarProyeccion(proyeccion);

        assertTrue(resultado);
    }

    @Test
    void programarProyeccion_devuelveFalse_siHaySolapamiento() {

        Sala sala = new Sala("1");
        Pelicula peli = new Pelicula("Test", 120, 12, "Accion");

        Proyeccion p1 = new Proyeccion(peli, LocalTime.of(10, 0), LocalTime.of(12, 0));
        Proyeccion p2 = new Proyeccion(peli, LocalTime.of(11, 0), LocalTime.of(13, 0));

        sala.programarProyeccion(p1);

        boolean resultado = sala.programarProyeccion(p2);

        assertFalse(resultado);
    }

    @Test
    void buscarProyeccion_devuelveProyeccion_siExiste() {

        Sala sala = new Sala("1");
        Pelicula peli = new Pelicula("Test", 120, 12, "Accion");
        Proyeccion proyeccion = new Proyeccion(peli, LocalTime.of(10, 0), LocalTime.of(12, 0));

        sala.programarProyeccion(proyeccion);

        Proyeccion resultado = sala.buscarProyeccion(proyeccion.getCodigo());

        assertNotNull(resultado);
        assertEquals(proyeccion.getCodigo(), resultado.getCodigo());
    }

    @Test
    void salaDisponible_devuelveFalse_siHayProyeccionEnEsaHora() {

        Sala sala = new Sala("1");
        Pelicula peli = new Pelicula("Test", 120, 12, "Accion");
        Proyeccion proyeccion = new Proyeccion(peli, LocalTime.of(10, 0), LocalTime.of(12, 0));

        sala.programarProyeccion(proyeccion);

        boolean disponible = sala.salaDisponible(LocalTime.of(11, 0));

        assertFalse(disponible);
    }
}