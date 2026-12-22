# Cine

Aplicación Java para programar proyecciones y gestionar reservas, con una demo web estática de cartelera y butacas. Reúne las entregas de Programación, Entornos de Desarrollo y Bases de Datos de 1.º de DAW.

![Portada para el portfolio con la cartelera de Cine en escritorio](capturas/cartelera-escritorio.png)

## Demo web

La [demo](docs/index.html) presenta *La ciudad de las horas*, *El silencio del mármol* y *Kilómetro cero* con carteles originales, seis sesiones y un plano interactivo de 200 butacas. Elige una sesión y marca varias butacas libres. El resumen muestra la cantidad y permite quitar cada selección por separado. Tras reservar, puedes marcar qué butacas liberar o liberar toda la reserva.

Las reservas se simulan en el navegador, sin conexión con un backend ni con SQL. Cada pestaña representa a un visitante ficticio y las reservas se reinician al recargar la página. El grupo se confirma o se libera completo. Un cliente puede ampliar su reserva de una sesión y sigue sujeto al bloqueo de horarios solapados mientras conserve alguna butaca.

Para abrirla en local, sirve la carpeta estática por HTTP y visita [localhost:8000](http://127.0.0.1:8000/).

```bash
python3 -m http.server 8000 --bind 127.0.0.1 --directory docs
```

Java sigue siendo la implementación principal. Para regenerar el plano, la cartelera y la ocupación inicial, ejecuta desde la raíz.

```bash
./mvnw verify
java -cp target/cine.jar es.stemgranada.ed.programacion.demo.ExportarDemo > docs/cartelera.json
```

### GitHub Pages

Para publicar la demo, en **Settings → Pages**, elige **Deploy from a branch** y selecciona la rama `main` y la carpeta `/docs`. La carpeta contiene `index.html`, `.nojekyll` y los recursos estáticos con rutas relativas, preparados para servirse bajo `/cine/`. [Configuración de GitHub Pages](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site)

**Capturas.** [Portada del portfolio](capturas/cartelera-escritorio.png) · [Reserva en escritorio](capturas/reserva-escritorio.png) · [Demo en móvil](capturas/demo-movil.png)

## Ejecutar la aplicación

Se necesita un JDK 21. El proyecto incluye Maven Wrapper. En Windows, usa `mvnw.cmd`.

```bash
./mvnw verify
java -jar target/cine.jar
```

La consola arranca con películas, salas, proyecciones y clientes ficticios. Desde **Gestionar clientes** puedes ver el mapa de una sesión, reservar un grupo de butacas y cancelar toda la asistencia del cliente. Usa `PR001` para explorar la primera sesión y una hora de comprobación de `09:00` para probar sus reservas. El estado se conserva durante la ejecución.

## Pruebas

Usa JDK 21 para la suite Java y Node.js 22 o superior para la suite JavaScript. La demo web funciona directamente en el navegador.

```bash
./mvnw verify
node --test --test-isolation=none src/test/js/*.test.mjs
```

## Arquitectura

- **Java.** [El dominio](src/main/java/es/stemgranada/ed/programacion/) conserva las seis clases documentadas en Entornos. [La consola de Programación](src/main/java/es/stemgranada/ed/programacion/consola/) usa ese núcleo y lo inicializa con `Faker`.
- **Calidad y diseño.** Las [pruebas JUnit](src/test/java/es/stemgranada/ed/programacion/) cubren reglas de horario, asignación, cancelación y liberación de butacas. El [UML de clases](uml/diagramaUML.png) tiene un [original editable en Draw.io](uml/diagramaUML.drawio).
- **Bases de Datos.** [`sql/`](sql/) contiene el trabajo académico de venta de entradas y estadísticas en MySQL. Java almacena sus reservas en memoria y SQL se ejecuta de forma independiente.

Para generar el Javadoc de la versión actual, ejecuta `./mvnw javadoc:javadoc` y abre `target/reports/apidocs/index.html`.

## Material SQL

El [esquema MySQL](sql/cine.sql) recrea la base `cine`. Para revisar la entrega, usa una instancia de pruebas en la que puedas sustituir esa base. Los datos de [marzo](sql/datos/datosMarzo.sql) y [abril](sql/datos/datosAbril.sql) son escenarios ficticios alternativos con las mismas claves. Carga uno por cada instalación del esquema.

```bash
mysql -u cine_usuario -p < sql/cine.sql
mysql -u cine_usuario -p < sql/datos/datosMarzo.sql
```

Sustituye `cine_usuario` por tu usuario de MySQL antes de ejecutar los comandos. El [script académico de compra](sql/comprar_entrada.sql) trabaja sobre la proyección 1. El [script de estadísticas](sql/estadisticas.sh) usa el reloj de MySQL y el acceso local mediante `sudo mysql`. Se ejecuta desde `sql/` y guarda los resultados en `sql/estadisticas/`. Los [resultados académicos de marzo](sql/estadisticas/pruebas_marzo/) corresponden al 28 de marzo de 2026.

Consulta el [diagrama E/R](sql/diagramas/diagramaER.png), su [fuente editable](sql/diagramas/diagramaER.drawio) y el [modelo relacional](sql/diagramas/modeloRelacional.md).

## Evolución académica

**Programación** pasó de una lista de asistentes a una matriz de butacas por sesión y añadió el flujo completo de consola. **Entornos de Desarrollo** documentó el mismo dominio con UML y Javadoc y añadió pruebas unitarias. **Bases de Datos** desarrolló en paralelo un modelo relacional con aforos, entradas y consultas de ocupación y ventas. [DESIGN.md](DESIGN.md) recoge las decisiones y los hitos de las entregas originales.
