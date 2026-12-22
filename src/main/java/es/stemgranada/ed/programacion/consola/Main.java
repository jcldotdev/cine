package es.stemgranada.ed.programacion.consola;

import es.stemgranada.ed.programacion.Cine;
import es.stemgranada.ed.programacion.Cliente;
import es.stemgranada.ed.programacion.Pelicula;
import es.stemgranada.ed.programacion.Proyeccion;
import es.stemgranada.ed.programacion.Proyeccion.PosicionButaca;
import es.stemgranada.ed.programacion.Sala;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    /**
     * Muestra un mensaje por consola.
     *
     * @param mensaje texto a mostrar
     */
    public static void imprimirMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    /**
     * Lee un entero de forma segura.
     *
     * @param scanner objeto Scanner
     * @return entero válido
     */
    public static int leerEnteroSeguro(Scanner scanner) {
        int numeroLeido = 0;
        boolean numeroValido = false;

        while (!numeroValido) {
            if (scanner.hasNextInt()) {
                numeroLeido = scanner.nextInt();
                scanner.nextLine();
                numeroValido = true;
            } else {
                scanner.nextLine();
                imprimirMensaje("Error: introduce un número entero.");
                System.out.print("Intenta de nuevo: ");
            }
        }

        return numeroLeido;
    }

    /**
     * Lee un texto no vacío.
     *
     * @param scanner objeto Scanner
     * @return texto válido
     */
    public static String leerTextoNoVacio(Scanner scanner) {
        String textoLeido = "";

        while (textoLeido.isBlank()) {
            textoLeido = scanner.nextLine();

            if (textoLeido.isBlank()) {
                imprimirMensaje("Error: no puede estar vacío.");
                System.out.print("Intenta de nuevo: ");
            }
        }

        return textoLeido.trim();
    }

    /**
     * Muestra un menú y devuelve la opción elegida.
     *
     * @param scanner objeto Scanner
     * @param menu texto del menú
     * @return opción elegida
     */
    public static int mostrarMenuYLeerOpcion(Scanner scanner, String menu) {
        imprimirMensaje(menu);
        System.out.print("Seleccione una opción: ");
        return leerEnteroSeguro(scanner);
    }

    /**
     * Lee una hora válida en formato HH:mm.
     *
     * @param mensaje texto a mostrar al usuario
     * @param scanner objeto Scanner
     * @return hora válida
     */
    public static LocalTime leerHora(String mensaje, Scanner scanner) {
        LocalTime horaLeida = null;
        boolean horaValida = false;

        while (!horaValida) {
            imprimirMensaje(mensaje);
            String textoHora = leerTextoNoVacio(scanner);

            try {
                horaLeida = LocalTime.parse(textoHora);
                horaValida = true;
            } catch (DateTimeParseException e) {
                imprimirMensaje("Error: formato incorrecto. Usa HH:mm (ej: 18:30)");
            }
        }

        return horaLeida;
    }

    /**
     * Intenta convertir un texto a hora en formato HH:mm.
     *
     * @param textoHora texto que representa una hora
     * @return hora convertida o null si el formato es incorrecto
     */
    public static LocalTime convertirTextoAHora(String textoHora) {
        LocalTime horaConvertida = null;

        try {
            horaConvertida = LocalTime.parse(textoHora);
        } catch (DateTimeParseException e) {
            horaConvertida = null;
        }

        return horaConvertida;
    }

    /**
     * Lee una fila válida de butaca (1-10) y la convierte al índice interno.
     *
     * @param scanner objeto Scanner
     * @return fila en índice de matriz
     */
    public static int leerFilaButaca(Scanner scanner) {
        int filaLeida = -1;
        boolean filaValida = false;

        while (!filaValida) {
            imprimirMensaje("Introduce la fila de la butaca (1-10):");
            filaLeida = leerEnteroSeguro(scanner);

            if (filaLeida >= 1 && filaLeida <= 10) {
                filaValida = true;
            } else {
                imprimirMensaje("Error: la fila debe estar entre 1 y 10.");
            }
        }

        return filaLeida - 1;
    }

    /**
     * Lee una columna válida de butaca (A-T) y la convierte al índice interno.
     *
     * @param scanner objeto Scanner
     * @return columna en índice de matriz
     */
    public static int leerColumnaButaca(Scanner scanner) {
        int columnaLeida = -1;
        boolean columnaValida = false;

        while (!columnaValida) {
            imprimirMensaje("Introduce la columna de la butaca (A-T):");
            String textoColumna = leerTextoNoVacio(scanner).toUpperCase();

            if (textoColumna.length() == 1) {
                char letraColumna = textoColumna.charAt(0);

                if (letraColumna >= 'A' && letraColumna <= 'T') {
                    columnaLeida = letraColumna - 'A';
                    columnaValida = true;
                } else {
                    imprimirMensaje("Error: la columna debe ser una letra entre A y T.");
                }
            } else {
                imprimirMensaje("Error: introduce una sola letra entre A y T.");
            }
        }

        return columnaLeida;
    }

    /**
     * Muestra las proyecciones disponibles y devuelve la elegida por su código.
     *
     * @param cine cine donde buscar
     * @param scanner objeto Scanner
     * @return proyección encontrada o null
     */
    public static Proyeccion pedirProyeccionPorCodigo(Cine cine, Scanner scanner) {
        Proyeccion proyeccionEncontrada = null;
        boolean hayProyeccionesRegistradas = false;

        imprimirMensaje("Proyecciones disponibles:");
        for (Sala sala : cine.getSalas()) {
            for (Proyeccion proyeccion : sala.getProyecciones()) {
                imprimirMensaje(proyeccion + " | Sala: " + sala.getIdentificador());
                hayProyeccionesRegistradas = true;
            }
        }

        if (hayProyeccionesRegistradas) {
            imprimirMensaje("Introduce el código de la proyección:");
            String codigoProyeccion = leerTextoNoVacio(scanner);
            proyeccionEncontrada = cine.buscarProyeccion(codigoProyeccion);
        } else {
            imprimirMensaje("No hay proyecciones registradas.");
        }

        return proyeccionEncontrada;
    }

    /**
     * Muestra las películas disponibles y devuelve la elegida por su código.
     *
     * @param cine cine donde buscar
     * @param scanner objeto Scanner
     * @return película encontrada o null
     */
    public static Pelicula pedirPeliculaPorCodigo(Cine cine, Scanner scanner) {
        Pelicula peliculaEncontrada = null;

        if (cine.getPeliculas().isEmpty()) {
            imprimirMensaje("No hay películas registradas.");
        } else {
            imprimirMensaje("Películas disponibles:");
            for (Pelicula pelicula : cine.getPeliculas()) {
                imprimirMensaje(pelicula.toString());
            }

            imprimirMensaje("Introduce el código de la película:");
            String codigoPelicula = leerTextoNoVacio(scanner);
            peliculaEncontrada = cine.buscarPeliculaPorCodigo(codigoPelicula);
        }

        return peliculaEncontrada;
    }

    /**
     * Muestra los clientes registrados y devuelve el elegido por su DNI.
     *
     * @param cine cine donde buscar
     * @param scanner objeto Scanner
     * @return cliente encontrado o null
     */
    public static Cliente pedirClientePorDni(Cine cine, Scanner scanner) {
        Cliente clienteEncontrado = null;

        if (cine.getClientes().isEmpty()) {
            imprimirMensaje("No hay clientes registrados.");
        } else {
            imprimirMensaje("Clientes registrados:");
            for (Cliente cliente : cine.getClientes()) {
                imprimirMensaje(cliente.toString());
            }

            imprimirMensaje("Introduce el DNI del cliente (no el número de entrada):");
            String dniCliente = leerTextoNoVacio(scanner);
            clienteEncontrado = cine.buscarCliente(dniCliente);
        }

        return clienteEncontrado;
    }

    /**
     * Genera varias películas aleatorias y las añade al cine si no estaban repetidas.
     *
     * @param cine cine donde se añaden
     * @param cantidadPeliculas cantidad de películas a generar
     */
    public static void generarPeliculasIniciales(Cine cine, int cantidadPeliculas) {
        int peliculasGeneradas = 0;

        while (peliculasGeneradas < cantidadPeliculas) {
            Pelicula peliculaGenerada = Faker.generarPelicula();

            if (cine.aniadirPelicula(peliculaGenerada)) {
                peliculasGeneradas++;
            }
        }
    }

    /**
     * Genera varios clientes aleatorios y los añade al cine si no estaban repetidos.
     *
     * @param cine cine donde se añaden
     * @param cantidadClientes cantidad de clientes a generar
     */
    public static void generarClientesIniciales(Cine cine, int cantidadClientes) {
        int clientesGenerados = 0;

        while (clientesGenerados < cantidadClientes) {
            Cliente clienteGenerado = Faker.generarCliente();

            if (cine.aniadirCliente(clienteGenerado)) {
                clientesGenerados++;
            }
        }
    }

    /**
     * Genera proyecciones iniciales repartidas a lo largo del día.
     *
     * @param cine cine donde se generan
     */
    public static void generarProyeccionesIniciales(Cine cine) {
        if (cine.getSalas().size() >= 3 && cine.getPeliculas().size() >= 6) {

            Sala sala1 = cine.buscarSala("S1");
            Sala sala2 = cine.buscarSala("S2");
            Sala sala3 = cine.buscarSala("S3");

            Pelicula pelicula1 = cine.getPeliculas().get(0);
            Pelicula pelicula2 = cine.getPeliculas().get(1);
            Pelicula pelicula3 = cine.getPeliculas().get(2);
            Pelicula pelicula4 = cine.getPeliculas().get(3);
            Pelicula pelicula5 = cine.getPeliculas().get(4);
            Pelicula pelicula6 = cine.getPeliculas().get(5);

            sala1.programarProyeccion(new Proyeccion(pelicula1, LocalTime.of(10, 0), LocalTime.of(12, 0)));
            sala1.programarProyeccion(new Proyeccion(pelicula2, LocalTime.of(16, 0), LocalTime.of(18, 0)));

            sala2.programarProyeccion(new Proyeccion(pelicula3, LocalTime.of(11, 0), LocalTime.of(13, 0)));
            sala2.programarProyeccion(new Proyeccion(pelicula4, LocalTime.of(17, 0), LocalTime.of(19, 0)));

            sala3.programarProyeccion(new Proyeccion(pelicula5, LocalTime.of(12, 0), LocalTime.of(14, 0)));
            sala3.programarProyeccion(new Proyeccion(pelicula6, LocalTime.of(19, 0), LocalTime.of(21, 0)));
        }
    }

    /**
     * Registra algunos clientes de prueba en proyecciones ya creadas.
     *
     * @param cine cine donde se registran
     */
    public static void generarAsistenciasIniciales(Cine cine) {
        if (cine.getClientes().size() >= 6) {
            Proyeccion proyeccion1 = cine.buscarProyeccion("PR001");
            Proyeccion proyeccion2 = cine.buscarProyeccion("PR002");
            Proyeccion proyeccion3 = cine.buscarProyeccion("PR003");

            Cliente cliente1 = cine.getClientes().get(0);
            Cliente cliente2 = cine.getClientes().get(1);
            Cliente cliente3 = cine.getClientes().get(2);
            Cliente cliente4 = cine.getClientes().get(3);
            Cliente cliente5 = cine.getClientes().get(4);
            Cliente cliente6 = cine.getClientes().get(5);

            LocalTime horaComprobacion = LocalTime.of(9, 0);

            if (proyeccion1 != null) {
                cine.registrarClienteEnProyeccion(cliente1, proyeccion1.getCodigo(), 0, 0, horaComprobacion);
                cine.registrarClienteEnProyeccion(cliente2, proyeccion1.getCodigo(), 0, 1, horaComprobacion);
            }

            if (proyeccion2 != null) {
                cine.registrarClienteEnProyeccion(cliente3, proyeccion2.getCodigo(), 1, 2, horaComprobacion);
                cine.registrarClienteEnProyeccion(cliente4, proyeccion2.getCodigo(), 1, 3, horaComprobacion);
            }

            if (proyeccion3 != null) {
                cine.registrarClienteEnProyeccion(cliente5, proyeccion3.getCodigo(), 2, 4, horaComprobacion);
                cine.registrarClienteEnProyeccion(cliente6, proyeccion3.getCodigo(), 2, 5, horaComprobacion);
            }
        }
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        Cine cine = new Cine("Kinepolis", "Granada", "España", "C001");

        // ===============================================
        //           DATOS INICIALES DE PRUEBA
        // ===============================================
        cine.aniadirSala(new Sala("S1"));
        cine.aniadirSala(new Sala("S2"));
        cine.aniadirSala(new Sala("S3"));

        generarPeliculasIniciales(cine, 8);
        generarClientesIniciales(cine, 12);
        generarProyeccionesIniciales(cine);
        generarAsistenciasIniciales(cine);

        int opcionMenuPrincipal = 0;
        int opcionMenuCine = 0;
        int opcionMenuSalas = 0;
        int opcionMenuPeliculas = 0;
        int opcionMenuClientes = 0;

        String menuPrincipal = "\nMenú principal\n" +
                "1. Gestionar cine\n" +
                "2. Gestionar salas\n" +
                "3. Gestionar películas\n" +
                "4. Gestionar clientes\n" +
                "5. Salir\n";

        String menuGestionCine = "\nGestión Cine\n" +
                "1. Ver detalles de un cine\n" +
                "2. Volver al menú principal\n";

        String menuGestionSalas = "\nGestión de Salas\n" +
                "1. Listar salas\n" +
                "2. Consultar disponibilidad de una sala\n" +
                "3. Programar película en una sala\n" +
                "4. Cancelar proyección\n" +
                "5. Volver al menú principal\n";

        String menuGestionPeliculas = "\nGestión de Películas\n" +
                "1. Listar películas\n" +
                "2. Ver detalles de una película\n" +
                "3. Ver proyecciones de una película\n" +
                "4. Volver al menú principal\n";

        String menuGestionClientes = "\nGestión de Clientes\n" +
                "1. Registrar cliente en una proyección\n" +
                "2. Cancelar asistencia\n" +
                "3. Ver lista de clientes en una proyección\n" +
                "4. Ver número total de asistentes\n" +
                "5. Mostrar butacas de una proyección\n" +
                "6. Registrar un cliente nuevo\n" +
                "7. Volver al menú principal\n";

        do {
            opcionMenuPrincipal = mostrarMenuYLeerOpcion(scanner, menuPrincipal);

            // ===============================================
            //               GESTIÓN DE CINE
            // ===============================================
            if (opcionMenuPrincipal == 1) {
                opcionMenuCine = 0;

                do {
                    opcionMenuCine = mostrarMenuYLeerOpcion(scanner, menuGestionCine);

                    // Mostrar detalles del cine
                    if (opcionMenuCine == 1) {
                        imprimirMensaje(cine.mostrarDetallesCine());

                    // Volver al menú principal
                    } else if (opcionMenuCine == 2) {
                        imprimirMensaje("Volviendo al menú principal...");

                    // Opción incorrecta
                    } else {
                        imprimirMensaje("Error: opción no válida.");
                    }

                } while (opcionMenuCine != 2);

            // ===============================================
            //               GESTIÓN DE SALAS
            // ===============================================
            } else if (opcionMenuPrincipal == 2) {
                opcionMenuSalas = 0;

                do {
                    opcionMenuSalas = mostrarMenuYLeerOpcion(scanner, menuGestionSalas);

                    // Listar salas
                    if (opcionMenuSalas == 1) {
                        if (cine.getSalas().isEmpty()) {
                            imprimirMensaje("No hay salas registradas en el cine.");
                        } else {
                            LocalTime horaActual = LocalTime.now();

                            imprimirMensaje("Salas del cine:");
                            for (Sala sala : cine.getSalas()) {
                                imprimirMensaje(sala.mostrarResumenSala(horaActual));
                            }
                        }

                    // Consultar disponibilidad de una sala usando la hora actual
                    } else if (opcionMenuSalas == 2) {
                        if (cine.getSalas().isEmpty()) {
                            imprimirMensaje("No hay salas registradas en el cine.");
                        } else {
                            imprimirMensaje("Salas disponibles:");
                            for (Sala sala : cine.getSalas()) {
                                imprimirMensaje("Sala " + sala.getIdentificador());
                            }

                            imprimirMensaje("Introduce el identificador de la sala:");
                            String identificadorSala = leerTextoNoVacio(scanner);

                            LocalTime horaActual = LocalTime.now();
                            DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");

                            ArrayList<Boolean> resultadosConsultaSala =
                                    cine.consultarDisponibilidadSalaHoraActual(identificadorSala);

                            if (resultadosConsultaSala.get(0)) {
                                imprimirMensaje("Hora actual de comprobación: " + horaActual.format(formatoHora));

                                if (resultadosConsultaSala.get(2)) {
                                    imprimirMensaje("La sala está disponible.");
                                } else {
                                    imprimirMensaje("La sala está ocupada.");
                                }
                            } else if (!resultadosConsultaSala.get(1)) {
                                imprimirMensaje("La sala no existe.");
                            }
                        }

                    // Programar película en una sala
                    } else if (opcionMenuSalas == 3) {
                        imprimirMensaje("Salas disponibles:");
                        for (Sala sala : cine.getSalas()) {
                            imprimirMensaje(sala.toString());
                        }

                        imprimirMensaje("Introduce el identificador de la sala:");
                        String identificadorSala = leerTextoNoVacio(scanner);
                        Sala salaSeleccionada = cine.buscarSala(identificadorSala);

                        Pelicula peliculaSeleccionada = pedirPeliculaPorCodigo(cine, scanner);

                        imprimirMensaje("Introduce la hora de inicio con el formato HH:mm (ej: 20:20):");
                        String textoHoraInicio = leerTextoNoVacio(scanner);

                        imprimirMensaje("Introduce la hora de fin con el formato HH:mm (ej: 22:30):");
                        String textoHoraFin = leerTextoNoVacio(scanner);

                        LocalTime horaInicioProyeccion = convertirTextoAHora(textoHoraInicio);
                        LocalTime horaFinProyeccion = convertirTextoAHora(textoHoraFin);

                        if (salaSeleccionada == null) {
                            imprimirMensaje("La sala no existe.");
                        } else if (peliculaSeleccionada == null) {
                            imprimirMensaje("La película no existe.");
                        } else if (horaInicioProyeccion == null) {
                            imprimirMensaje("Error: la hora de inicio no tiene un formato válido. Usa HH:mm.");
                        } else if (horaFinProyeccion == null) {
                            imprimirMensaje("Error: la hora de fin no tiene un formato válido. Usa HH:mm.");
                        } else if (!horaFinProyeccion.isAfter(horaInicioProyeccion)) {
                            imprimirMensaje("Error: la hora de fin debe ser posterior a la hora de inicio.");
                        } else {
                            Proyeccion nuevaProyeccion = new Proyeccion(
                                    peliculaSeleccionada,
                                    horaInicioProyeccion,
                                    horaFinProyeccion
                            );

                            boolean proyeccionProgramada = salaSeleccionada.programarProyeccion(nuevaProyeccion);

                            if (proyeccionProgramada) {
                                imprimirMensaje("La proyección se ha programado correctamente.");
                            } else {
                                imprimirMensaje("No se pudo programar la proyección porque hay solapamiento.");
                            }
                        }

                    // Cancelar proyección
                    } else if (opcionMenuSalas == 4) {
                        Proyeccion proyeccionEncontrada = pedirProyeccionPorCodigo(cine, scanner);

                        if (proyeccionEncontrada == null) {
                            imprimirMensaje("La proyección no existe.");
                        } else {
                            LocalTime horaActual = LocalTime.now();
                            DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");

                            ArrayList<Boolean> resultadosCancelacionProyeccion =
                                    cine.cancelarProyeccion(proyeccionEncontrada.getCodigo(), horaActual);

                            imprimirMensaje("Hora actual de comprobación: " + horaActual.format(formatoHora));

                            if (resultadosCancelacionProyeccion.get(0)) {
                                imprimirMensaje("La proyección con código " + proyeccionEncontrada.getCodigo()
                                        + " se ha cancelado correctamente.");
                            } else {
                                imprimirMensaje("La proyección no se ha podido cancelar por el siguiente motivo:");

                                if (!resultadosCancelacionProyeccion.get(3)) {
                                    imprimirMensaje("- La proyección no existe.");
                                } else if (!resultadosCancelacionProyeccion.get(1)) {
                                    imprimirMensaje("- La proyección no pertenece a ninguna sala del cine.");
                                } else if (!resultadosCancelacionProyeccion.get(2)) {
                                    imprimirMensaje("- La proyección ya ha finalizado y no se puede cancelar.");
                                }
                            }
                        }

                    // Volver al menú principal
                    } else if (opcionMenuSalas == 5) {
                        imprimirMensaje("Volviendo al menú principal...");

                    // Opción incorrecta
                    } else {
                        imprimirMensaje("Error: opción no válida.");
                    }

                } while (opcionMenuSalas != 5);

            // ===============================================
            //               GESTIÓN DE PELÍCULAS
            // ===============================================
            } else if (opcionMenuPrincipal == 3) {
                opcionMenuPeliculas = 0;

                do {
                    opcionMenuPeliculas = mostrarMenuYLeerOpcion(scanner, menuGestionPeliculas);

                    // Listar películas
                    if (opcionMenuPeliculas == 1) {
                        if (cine.getPeliculas().isEmpty()) {
                            imprimirMensaje("No hay películas registradas en el cine.");
                        } else {
                            imprimirMensaje("Películas disponibles:");
                            for (Pelicula pelicula : cine.getPeliculas()) {
                                imprimirMensaje(pelicula.toString());
                            }
                        }

                    // Ver detalles de una película
                    } else if (opcionMenuPeliculas == 2) {
                        Pelicula peliculaEncontrada = pedirPeliculaPorCodigo(cine, scanner);

                        if (peliculaEncontrada == null) {
                            imprimirMensaje("La película no existe.");
                        } else {
                            imprimirMensaje("Detalles de la película:");
                            imprimirMensaje(peliculaEncontrada.toString());
                        }

                    // Ver proyecciones de una película
                    } else if (opcionMenuPeliculas == 3) {
                        Pelicula peliculaEncontrada = pedirPeliculaPorCodigo(cine, scanner);

                        if (peliculaEncontrada == null) {
                            imprimirMensaje("La película no existe.");
                        } else {
                            imprimirMensaje(cine.mostrarProyeccionesDePelicula(peliculaEncontrada));
                        }

                    // Volver al menú principal
                    } else if (opcionMenuPeliculas == 4) {
                        imprimirMensaje("Volviendo al menú principal...");

                    // Opción incorrecta
                    } else {
                        imprimirMensaje("Error: opción no válida.");
                    }

                } while (opcionMenuPeliculas != 4);

            // ===============================================
            //               GESTIÓN DE CLIENTES
            // ===============================================
            } else if (opcionMenuPrincipal == 4) {
                opcionMenuClientes = 0;

                do {
                    opcionMenuClientes = mostrarMenuYLeerOpcion(scanner, menuGestionClientes);

                    // Registrar cliente en una proyección
                    if (opcionMenuClientes == 1) {
                        if (cine.getClientes().isEmpty()) {
                            imprimirMensaje("No hay clientes registrados en el cine.");
                        } else {
                            Proyeccion proyeccionEncontrada = pedirProyeccionPorCodigo(cine, scanner);
                            Cliente clienteEncontrado = pedirClientePorDni(cine, scanner);

                            if (proyeccionEncontrada == null) {
                                imprimirMensaje("La proyección no existe.");
                            } else if (clienteEncontrado == null) {
                                imprimirMensaje("El cliente no existe.");
                            } else {
                                // Mostrar butacas antes de pedir la posición
                                imprimirMensaje("Estado actual de las butacas:");
                                imprimirMensaje(proyeccionEncontrada.mostrarButacas());

                                imprimirMensaje("¿Cuántas butacas quieres reservar?");
                                int cantidad = leerEnteroSeguro(scanner);
                                if (cantidad < 1 || cantidad > proyeccionEncontrada.getButacas().length
                                        * proyeccionEncontrada.getButacas()[0].length) {
                                    imprimirMensaje("La cantidad de butacas está fuera del aforo.");
                                    continue;
                                }

                                ArrayList<PosicionButaca> posiciones = new ArrayList<>();
                                for (int indice = 1; indice <= cantidad; indice++) {
                                    imprimirMensaje("Butaca " + indice + " de " + cantidad);
                                    posiciones.add(new PosicionButaca(leerFilaButaca(scanner), leerColumnaButaca(scanner)));
                                }

                                LocalTime horaComprobacion = leerHora(
                                        "Introduce la hora que quieres comprobar con el formato HH:mm (ej: 20:20):",
                                        scanner
                                );

                                ArrayList<Boolean> resultadosRegistroCliente =
                                        cine.registrarClienteEnProyeccion(
                                                clienteEncontrado,
                                                proyeccionEncontrada.getCodigo(),
                                                posiciones,
                                                horaComprobacion
                                        );

                                if (resultadosRegistroCliente.get(0)) {
                                    imprimirMensaje("Butacas reservadas correctamente: " + posiciones.size() + ".");
                                } else {
                                    imprimirMensaje("No se pudo registrar el cliente por el siguiente motivo:");

                                    if (!resultadosRegistroCliente.get(1)) {
                                        imprimirMensaje("- La proyección no existe.");
                                    } else if (!resultadosRegistroCliente.get(2)) {
                                        imprimirMensaje("- La proyección ya ha finalizado.");
                                    } else if (!resultadosRegistroCliente.get(3)) {
                                        imprimirMensaje("- Hay una posición de butaca que no existe.");
                                    } else if (!resultadosRegistroCliente.get(4)) {
                                        imprimirMensaje("- Al menos una butaca está ocupada.");
                                    } else if (!resultadosRegistroCliente.get(5)) {
                                        imprimirMensaje("- Has indicado la misma butaca más de una vez.");
                                    } else if (!resultadosRegistroCliente.get(6)) {
                                        imprimirMensaje("- El cliente ya está en otra proyección a la misma hora.");
                                    }
                                }
                            }
                        }

                    // Cancelar asistencia
                    } else if (opcionMenuClientes == 2) {
                        if (cine.getClientes().isEmpty()) {
                            imprimirMensaje("No hay clientes registrados en el cine.");
                        } else {
                            Proyeccion proyeccionEncontrada = pedirProyeccionPorCodigo(cine, scanner);
                            Cliente clienteEncontrado = pedirClientePorDni(cine, scanner);

                            if (proyeccionEncontrada == null) {
                                imprimirMensaje("La proyección no existe.");
                            } else if (clienteEncontrado == null) {
                                imprimirMensaje("El cliente no existe.");
                            } else {
                                LocalTime horaComprobacion = leerHora(
                                        "Introduce la hora que quieres comprobar con el formato HH:mm (ej: 20:20):",
                                        scanner
                                );

                                ArrayList<Boolean> resultadosCancelacionAsistencia =
                                        cine.cancelarAsistencia(
                                                clienteEncontrado,
                                                proyeccionEncontrada.getCodigo(),
                                                horaComprobacion
                                        );

                                if (resultadosCancelacionAsistencia.get(0)) {
                                    imprimirMensaje("La asistencia del cliente se ha cancelado correctamente.");
                                } else {
                                    imprimirMensaje("No se pudo cancelar la asistencia por el siguiente motivo:");

                                    if (!resultadosCancelacionAsistencia.get(1)) {
                                        imprimirMensaje("- La proyección no existe.");
                                    } else if (!resultadosCancelacionAsistencia.get(2)) {
                                        imprimirMensaje("- La proyección ya ha finalizado.");
                                    } else if (!resultadosCancelacionAsistencia.get(3)) {
                                        imprimirMensaje("- El cliente no estaba registrado en esa proyección.");
                                    }
                                }
                            }
                        }

                    // Ver lista de clientes en una proyección
                    } else if (opcionMenuClientes == 3) {
                        Proyeccion proyeccionEncontrada = pedirProyeccionPorCodigo(cine, scanner);

                        if (proyeccionEncontrada == null) {
                            imprimirMensaje("La proyección no existe.");
                        } else {
                            imprimirMensaje("Clientes registrados en la proyección "
                                    + proyeccionEncontrada.getCodigo() + ":");
                            imprimirMensaje(proyeccionEncontrada.mostrarAsistentesOrdenados());
                        }

                    // Ver número total de asistentes
                    } else if (opcionMenuClientes == 4) {
                        Proyeccion proyeccionEncontrada = pedirProyeccionPorCodigo(cine, scanner);

                        if (proyeccionEncontrada == null) {
                            imprimirMensaje("La proyección no existe.");
                        } else {
                            imprimirMensaje("Número total de asistentes: "
                                    + proyeccionEncontrada.numeroAsistentes());
                        }

                    // Mostrar butacas de una proyección
                    } else if (opcionMenuClientes == 5) {
                        Proyeccion proyeccionEncontrada = pedirProyeccionPorCodigo(cine, scanner);

                        if (proyeccionEncontrada == null) {
                            imprimirMensaje("La proyección no existe.");
                        } else {
                            imprimirMensaje("Estado actual de las butacas:");
                            imprimirMensaje(proyeccionEncontrada.mostrarButacas());
                        }

                    // Registrar un cliente nuevo
                    } else if (opcionMenuClientes == 6) {
                        imprimirMensaje("Introduce el nombre del cliente:");
                        String nombreCliente = leerTextoNoVacio(scanner);

                        imprimirMensaje("Introduce los apellidos del cliente:");
                        String apellidosCliente = leerTextoNoVacio(scanner);

                        imprimirMensaje("Introduce el DNI del cliente:");
                        String dniCliente = leerTextoNoVacio(scanner);

                        imprimirMensaje("Introduce la edad del cliente:");
                        int edadCliente = leerEnteroSeguro(scanner);

                        Cliente nuevoCliente = new Cliente(nombreCliente, apellidosCliente, dniCliente, edadCliente);
                        boolean clienteRegistrado = cine.aniadirCliente(nuevoCliente);

                        if (clienteRegistrado) {
                            imprimirMensaje("Cliente registrado correctamente.");
                        } else {
                            imprimirMensaje("No se pudo registrar el cliente porque ya existe otro con ese DNI.");
                        }

                    // Volver al menú principal
                    } else if (opcionMenuClientes == 7) {
                        imprimirMensaje("Volviendo al menú principal...");

                    // Opción incorrecta
                    } else {
                        imprimirMensaje("Error: opción no válida.");
                    }

                } while (opcionMenuClientes != 7);

            // ===============================================
            //                     SALIR
            // ===============================================
            } else if (opcionMenuPrincipal == 5) {
                imprimirMensaje("Saliendo del programa...");

            // ===============================================
            //               OPCIÓN INCORRECTA
            // ===============================================
            } else {
                imprimirMensaje("Error: opción no válida.");
            }

        } while (opcionMenuPrincipal != 5);

        scanner.close();
    }
}