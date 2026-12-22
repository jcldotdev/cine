package es.stemgranada.ed.programacion;

/**
 * Representa un cliente del cine.
 *
 * <p>Un cliente guarda sus datos personales, su tipo de entrada
 * y un número de entrada generado automáticamente.</p>
 *
 * @version 1.2
 * @since 1.0
 * @see Proyeccion
 * @see Butaca
 */
public class Cliente {

    private String nombre;
    private String apellidos;
    private String dni;
    private int edad;
    private String tipoEntrada;
    private final String numeroEntrada;
    private static int contadorClientes = 0;

    /**
     * Crea un cliente con sus datos principales.
     *
     * <p>Al crear el cliente se calcula automáticamente el tipo de entrada
     * y se genera su número de entrada.</p>
     *
     * @param nombre Nombre del cliente.
     * @param apellidos Apellidos del cliente.
     * @param dni DNI del cliente.
     * @param edad Edad del cliente.
     */
    public Cliente(String nombre, String apellidos, String dni, int edad) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dni = dni;
        this.edad = edad;
        this.tipoEntrada = calcularTipoEntrada();
        this.numeroEntrada = generarNumeroEntrada();
    }

    /**
     * Devuelve el nombre del cliente.
     *
     * @return Nombre del cliente.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Modifica el nombre del cliente.
     *
     * @param nombre Nuevo nombre.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve los apellidos del cliente.
     *
     * @return Apellidos del cliente.
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * Modifica los apellidos del cliente.
     *
     * @param apellidos Nuevos apellidos.
     */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    /**
     * Devuelve el DNI del cliente.
     *
     * @return DNI del cliente.
     */
    public String getDni() {
        return dni;
    }

    /**
     * Modifica el DNI del cliente.
     *
     * @param dni Nuevo DNI.
     */
    public void setDni(String dni) {
        this.dni = dni;
    }

    /**
     * Devuelve la edad del cliente.
     *
     * @return Edad del cliente.
     */
    public int getEdad() {
        return edad;
    }

    /**
     * Modifica la edad del cliente y actualiza el tipo de entrada.
     *
     * @param edad Nueva edad.
     * @see #calcularTipoEntrada()
     */
    public void setEdad(int edad) {
        this.edad = edad;
        this.tipoEntrada = calcularTipoEntrada();
    }

    /**
     * Devuelve el tipo de entrada del cliente.
     *
     * @return Tipo de entrada.
     */
    public String getTipoEntrada() {
        return tipoEntrada;
    }

    /**
     * Devuelve el número de entrada del cliente.
     *
     * @return Número de entrada.
     */
    public String getNumeroEntrada() {
        return numeroEntrada;
    }

    /**
     * Calcula el tipo de entrada según la edad del cliente.
     *
     * @return {@code "Reducida"} si la edad es menor de 12 o mayor o igual a 65;
     *         {@code "Normal"} en el resto de casos.
     */
    private String calcularTipoEntrada() {
        String tipo = "Normal";

        if (edad < 12 || edad >= 65) {
            tipo = "Reducida";
        }

        return tipo;
    }

    /**
     * Genera automáticamente el número de entrada del cliente.
     *
     * @return Número generado con formato {@code CL001}, {@code CL002}, etc.
     */
    private String generarNumeroEntrada() {
        contadorClientes++;
        return String.format("CL%03d", contadorClientes);
    }

    /**
     * Devuelve una representación en texto del cliente.
     *
     * @return Información del cliente.
     */
    @Override
    public String toString() {
        return numeroEntrada + " - " + nombre + " " + apellidos +
                " | DNI: " + dni +
                " | Edad: " + edad +
                " | Tarifa: " + tipoEntrada;
    }
}