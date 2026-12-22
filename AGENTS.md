# Trabajo en Cine

- Usa Java 21 y Maven Wrapper. Ejecuta `./mvnw verify` y comprueba la consola con `java -jar target/cine.jar` si cambias un flujo interactivo.
- Mantén una única implementación de `Cine`, `Sala`, `Proyeccion`, `Pelicula`, `Cliente` y `Butaca` en `src/main/java/es/stemgranada/ed/programacion/`. La consola y sus datos de ejemplo viven en el subpaquete `consola`.
- Añade las pruebas de las reglas del dominio en `src/test/java/`. Para las reservas, usa horarios y clientes fijos y obtén los códigos de las proyecciones creadas por la propia prueba.
- Actualiza el archivo editable y la exportación de `uml/` cuando cambien las relaciones que muestra el diagrama. Genera el Javadoc desde el código con `./mvnw javadoc:javadoc`. Los artefactos de Maven se generan en `target/`.
- Mantén los scripts, los datos de ejemplo y el diagrama E/R en `sql/` como material académico independiente de Java. Conserva los resultados de marzo como evidencia de la entrega.
- Consulta `DESIGN.md` para entender cómo se reparten las responsabilidades y `README.md` para ejecutar el proyecto.
