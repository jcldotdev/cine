package es.stemgranada.ed.programacion;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    @ParameterizedTest
    @CsvSource({
            "10, Reducida",
            "20, Normal",
            "65, Reducida"
    })
    void getTipoEntrada_devuelveTipoCorrecto_segunEdad(int edad, String tipoEsperado) {

        Cliente cliente = new Cliente("Ana", "Lopez", "123A", edad);

        assertEquals(tipoEsperado, cliente.getTipoEntrada());
    }

    @Test
    void setEdad_actualizaTipoEntrada_siCambiaLaEdad() {

        Cliente cliente = new Cliente("Ana", "Lopez", "123A", 20);

        cliente.setEdad(70);

        assertEquals("Reducida", cliente.getTipoEntrada());
    }
}