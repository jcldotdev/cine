package es.stemgranada.ed.programacion;

import es.stemgranada.ed.programacion.Proyeccion.PosicionButaca;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservaButacasTest {

    private static final LocalTime HORA_RESERVA = LocalTime.of(9, 0);

    private Cine cine;
    private Pelicula pelicula;
    private Sala segundaSala;
    private Proyeccion proyeccion;
    private Cliente ana;
    private Cliente luis;

    @BeforeEach
    void prepararCine() {
        cine = new Cine("Cine", "Granada", "España", "C001");
        Sala primeraSala = new Sala("S1");
        segundaSala = new Sala("S2");
        cine.aniadirSala(primeraSala);
        cine.aniadirSala(segundaSala);
        pelicula = new Pelicula("Galaxia Final", 120, 0, "Ciencia ficción");
        cine.aniadirPelicula(pelicula);
        proyeccion = new Proyeccion(pelicula, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertTrue(primeraSala.programarProyeccion(proyeccion));
        ana = new Cliente("Ana", "López", "DEMO-1", 20);
        luis = new Cliente("Luis", "Soler", "DEMO-2", 30);
        cine.aniadirCliente(ana);
        cine.aniadirCliente(luis);
    }

    @Test
    void reservarUnaButacaLibreAsignaAlCliente() {
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 9, 19, HORA_RESERVA).get(0));

        assertSame(ana, proyeccion.getButacas()[9][19].getCliente());
        assertEquals(1, proyeccion.numeroAsistentes());
    }

    @Test
    void unaButacaOcupadaBloqueaElLoteCompleto() {
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 0, 0, HORA_RESERVA).get(0));

        var resultado = cine.registrarClienteEnProyeccion(luis, proyeccion.getCodigo(),
                List.of(new PosicionButaca(0, 1), new PosicionButaca(0, 0)), HORA_RESERVA);

        assertFalse(resultado.get(0));
        assertFalse(resultado.get(4)); // La butaca no está libre.
        assertSame(ana, proyeccion.getButacas()[0][0].getCliente());
        assertTrue(proyeccion.butacaLibre(0, 1));
        assertEquals(1, proyeccion.numeroAsistentes());
    }

    @Test
    void unClientePuedeReservarUnLoteYAmpliarloEnLaMismaProyeccion() {
        var grupo = List.of(new PosicionButaca(0, 0), new PosicionButaca(0, 1));
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), grupo, HORA_RESERVA).getFirst());
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 0, 2, HORA_RESERVA).getFirst());

        assertEquals(3, proyeccion.numeroAsistentes());
        assertSame(ana, proyeccion.getButacas()[0][1].getCliente());
        assertSame(ana, proyeccion.getButacas()[0][2].getCliente());
    }

    @Test
    void unaSeleccionConButacasRepetidasNoCambiaLaOcupacion() {
        PosicionButaca butaca = new PosicionButaca(0, 1);
        var resultado = cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(),
                List.of(butaca, butaca), HORA_RESERVA);

        assertFalse(resultado.getFirst());
        assertFalse(resultado.get(5));
        assertEquals(0, proyeccion.numeroAsistentes());
    }

    @Test
    void unClienteNoPuedeReservarDosSesionesSolapadasEnSalasDistintas() {
        Proyeccion solapada = new Proyeccion(pelicula, LocalTime.of(11, 0), LocalTime.of(13, 0));
        assertTrue(segundaSala.programarProyeccion(solapada));
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 0, 0, HORA_RESERVA).get(0));

        var resultado = cine.registrarClienteEnProyeccion(ana, solapada.getCodigo(), 0, 0, HORA_RESERVA);

        assertFalse(resultado.get(0));
        assertFalse(resultado.get(6)); // Hay un conflicto de horario.
        assertEquals(0, solapada.numeroAsistentes());
    }

    @Test
    void unClientePuedeReservarSesionesContiguas() {
        Proyeccion contigua = new Proyeccion(pelicula, proyeccion.getFin(), LocalTime.of(14, 0));
        assertTrue(segundaSala.programarProyeccion(contigua));
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 0, 0, HORA_RESERVA).get(0));

        assertTrue(cine.registrarClienteEnProyeccion(ana, contigua.getCodigo(), 0, 0, HORA_RESERVA).get(0));
        assertEquals(1, contigua.numeroAsistentes());
    }

    @ParameterizedTest
    @CsvSource({"-1, 0", "10, 0", "0, -1", "0, 20"})
    void rechazaCoordenadasFueraDeLaSala(int fila, int columna) {
        var resultado = cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(),
                List.of(new PosicionButaca(3, 3), new PosicionButaca(fila, columna)), HORA_RESERVA);

        assertFalse(resultado.get(0));
        assertFalse(resultado.get(3)); // La posición no existe.
        assertEquals(0, proyeccion.numeroAsistentes());
    }

    @Test
    void rechazaUnaReservaEnElInstanteDeFin() {
        var resultado = cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 0, 0, proyeccion.getFin());

        assertFalse(resultado.get(0));
        assertFalse(resultado.get(2)); // La proyección ha finalizado.
        assertTrue(proyeccion.butacaLibre(0, 0));
    }

    @Test
    void cancelarUnaReservaPermiteReasignarLaButaca() {
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 0, 0, HORA_RESERVA).get(0));

        assertTrue(cine.cancelarAsistencia(ana, proyeccion.getCodigo(), HORA_RESERVA).get(0));
        assertTrue(proyeccion.butacaLibre(0, 0));
        assertEquals(0, proyeccion.numeroAsistentes());

        assertTrue(cine.registrarClienteEnProyeccion(luis, proyeccion.getCodigo(), 0, 0, HORA_RESERVA).get(0));
        assertSame(luis, proyeccion.getButacas()[0][0].getCliente());
    }

    @Test
    void unaSesionFinalizadaConservaSusReservas() {
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 0, 0, HORA_RESERVA).get(0));

        var resultado = cine.cancelarAsistencia(ana, proyeccion.getCodigo(), proyeccion.getFin());

        assertFalse(resultado.get(0));
        assertFalse(resultado.get(2)); // La proyección ha finalizado.
        assertSame(ana, proyeccion.getButacas()[0][0].getCliente());
    }

    @Test
    void liberarParteDeUnaReservaMantieneElBloqueoHastaLiberarLaUltimaButaca() {
        PosicionButaca primera = new PosicionButaca(0, 0);
        PosicionButaca segunda = new PosicionButaca(0, 1);
        List<PosicionButaca> reserva = List.of(primera, segunda);
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), reserva, HORA_RESERVA).getFirst());
        Proyeccion solapada = new Proyeccion(pelicula, LocalTime.of(11, 0), LocalTime.of(13, 0));
        assertTrue(segundaSala.programarProyeccion(solapada));

        assertTrue(cine.liberarButacas(ana, proyeccion.getCodigo(), List.of(primera), HORA_RESERVA));
        assertTrue(proyeccion.butacaLibre(0, 0));
        assertSame(ana, proyeccion.getButacas()[0][1].getCliente());
        assertFalse(cine.registrarClienteEnProyeccion(ana, solapada.getCodigo(), reserva, HORA_RESERVA).getFirst());

        assertTrue(cine.liberarButacas(ana, proyeccion.getCodigo(), List.of(segunda), HORA_RESERVA));
        assertTrue(cine.registrarClienteEnProyeccion(ana, solapada.getCodigo(), reserva, HORA_RESERVA).getFirst());
    }

    @Test
    void liberarUnLoteConButacasAjenasOConLaSesionCerradaNoCambiaLaOcupacion() {
        PosicionButaca propia = new PosicionButaca(0, 0);
        PosicionButaca ajena = new PosicionButaca(0, 1);
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), 0, 0, HORA_RESERVA).getFirst());
        assertTrue(cine.registrarClienteEnProyeccion(luis, proyeccion.getCodigo(), 0, 1, HORA_RESERVA).getFirst());

        assertFalse(cine.liberarButacas(ana, proyeccion.getCodigo(), List.of(propia, ajena), HORA_RESERVA));
        assertFalse(cine.liberarButacas(ana, proyeccion.getCodigo(), List.of(propia), proyeccion.getFin()));
        assertEquals(2, proyeccion.numeroAsistentes());
    }

    @Test
    void cancelarAsistenciaLiberaTodasLasButacasDelCliente() {
        List<PosicionButaca> posiciones = List.of(new PosicionButaca(0, 0), new PosicionButaca(0, 1));
        assertTrue(cine.registrarClienteEnProyeccion(ana, proyeccion.getCodigo(), posiciones, HORA_RESERVA).getFirst());

        assertTrue(cine.cancelarAsistencia(ana, proyeccion.getCodigo(), HORA_RESERVA).getFirst());
        assertEquals(0, proyeccion.numeroAsistentes());
    }
}
