package es.stemgranada.ed.programacion;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ProyeccionTest {

    @Test
    void posicionButacaValida_devuelveTrue_siPosicionExiste() {

        Proyeccion proyeccion = new Proyeccion(
                new Pelicula("Test", 120, 12, "Accion"),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        );

        boolean resultado = proyeccion.posicionButacaValida(0, 0);

        assertTrue(resultado);
    }

    @Test
    void posicionButacaValida_devuelveFalse_siPosicionNoExiste() {

        Proyeccion proyeccion = new Proyeccion(
                new Pelicula("Test", 120, 12, "Accion"),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        );

        boolean resultado = proyeccion.posicionButacaValida(20, 30);

        assertFalse(resultado);
    }

    @Test
    void asignarButaca_devuelveTrue_siButacaEstaLibre() {

        Proyeccion proyeccion = new Proyeccion(
                new Pelicula("Test", 120, 12, "Accion"),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        );

        Cliente cliente = new Cliente("Ana", "Lopez", "123A", 20);

        boolean resultado = proyeccion.asignarButaca(cliente, 0, 0);

        assertTrue(resultado);
    }

    @Test
    void asignarButaca_devuelveFalse_siLaMismaButacaYaEstaOcupada() {

        Proyeccion proyeccion = new Proyeccion(
                new Pelicula("Test", 120, 12, "Accion"),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        );

        Cliente cliente = new Cliente("Ana", "Lopez", "123A", 20);
        proyeccion.asignarButaca(cliente, 0, 0);

        boolean resultado = proyeccion.asignarButaca(cliente, 0, 0);

        assertFalse(resultado);
    }

    @Test
    void numeroAsistentes_devuelveUno_siHayUnaButacaOcupada() {

        Proyeccion proyeccion = new Proyeccion(
                new Pelicula("Test", 120, 12, "Accion"),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        );

        Cliente cliente = new Cliente("Ana", "Lopez", "123A", 20);
        proyeccion.asignarButaca(cliente, 0, 0);

        int resultado = proyeccion.numeroAsistentes();

        assertEquals(1, resultado);
    }

    @Test
    void proyeccionFinalizada_devuelveTrue_siHoraActualEsPosterior() {

        Proyeccion proyeccion = new Proyeccion(
                new Pelicula("Test", 120, 12, "Accion"),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        );

        boolean resultado = proyeccion.proyeccionFinalizada(LocalTime.of(12, 30));

        assertTrue(resultado);
    }
}