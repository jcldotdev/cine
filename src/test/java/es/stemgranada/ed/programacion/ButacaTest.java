package es.stemgranada.ed.programacion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ButacaTest {

    @Test
    void unaButacaNuevaEstaDisponible() {
        Butaca butaca = new Butaca("1A");

        assertEquals("1A", butaca.getIdentificador());
        assertFalse(butaca.estaOcupada());
        assertNull(butaca.getCliente());
    }

    @Test
    void ocuparButacaAsociaAlCliente() {
        Butaca butaca = new Butaca("1A");
        Cliente cliente = new Cliente("Ana", "López", "DEMO-1", 20);

        butaca.ocuparButaca(cliente);

        assertTrue(butaca.estaOcupada());
        assertSame(cliente, butaca.getCliente());
    }

    @Test
    void liberarButacaRetiraAlCliente() {
        Butaca butaca = new Butaca("1A");
        butaca.ocuparButaca(new Cliente("Ana", "López", "DEMO-1", 20));

        butaca.liberarButaca();

        assertFalse(butaca.estaOcupada());
        assertNull(butaca.getCliente());
    }
}
