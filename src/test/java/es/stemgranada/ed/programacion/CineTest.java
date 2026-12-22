package es.stemgranada.ed.programacion;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CineTest {

    @Test
    void existeSala_devuelveTrue_siSalaFueAniadida() {

        Cine cine = new Cine("Kinepolis", "Granada", "España", "C001");
        Sala sala = new Sala("1");

        cine.aniadirSala(sala);

        boolean resultado = cine.existeSala("1");

        assertTrue(resultado);
    }

    @Test
    void buscarSala_devuelveSala_siExiste() {

        Cine cine = new Cine("Kinepolis", "Granada", "España", "C001");
        Sala sala = new Sala("1");

        cine.aniadirSala(sala);

        Sala resultado = cine.buscarSala("1");

        assertNotNull(resultado);
        assertEquals("1", resultado.getIdentificador());
    }

    @Test
    void buscarSala_devuelveNull_siNoExiste() {

        Cine cine = new Cine("Kinepolis", "Granada", "España", "C001");

        Sala resultado = cine.buscarSala("99");

        assertNull(resultado);
    }

    @Test
    void aniadirCliente_devuelveTrue_siNoExisteOtroConMismoDni() {

        Cine cine = new Cine("Kinepolis", "Granada", "España", "C001");
        Cliente cliente = new Cliente("Ana", "Lopez", "123A", 20);

        boolean resultado = cine.aniadirCliente(cliente);

        assertTrue(resultado);
    }

    @Test
    void consultarDisponibilidadSala_devuelveResultadoCorrecto_siSalaExisteYEstaLibre() {

        Cine cine = new Cine("Kinepolis", "Granada", "España", "C001");
        Sala sala = new Sala("1");
        cine.aniadirSala(sala);

        ArrayList<Boolean> resultado = cine.consultarDisponibilidadSala("1", LocalTime.of(10, 0));

        assertEquals(3, resultado.size());
        assertTrue(resultado.get(0));
        assertTrue(resultado.get(1));
        assertTrue(resultado.get(2));
    }
}