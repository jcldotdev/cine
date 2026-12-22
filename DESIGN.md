# Diseño de Cine

## Arquitectura Java

Cine es una aplicación Maven de un módulo. El JAR ejecutable lanza `consola.Main`, que recoge entradas, presenta resultados y carga datos ficticios con `consola.Faker`. Las seis clases del dominio usan la biblioteca estándar de Java. JUnit se utiliza en el ámbito de pruebas.

| Clase | Responsabilidad |
| --- | --- |
| `Cine` | Mantiene los catálogos de salas, películas y clientes. Coordina reservas, cancelaciones y conflictos entre proyecciones. |
| `Sala` | Guarda las proyecciones programadas y valida los solapamientos en la misma sala. |
| `Proyeccion` | Asocia una película y su intervalo horario con una matriz de 10 × 20 butacas. Consulta y actualiza la asistencia. |
| `Butaca` | Guarda su identificador, su estado de ocupación y el cliente asignado. |
| `Pelicula` | Guarda título, duración, clasificación por edades, género y código. |
| `Cliente` | Guarda los datos del cliente y calcula el tipo de entrada según la edad. |

Cada proyección tiene una película. Una película puede aparecer en varias proyecciones. Cada butaca pertenece al mapa de una proyección y puede quedar libre o asociarse a un cliente. Un cliente puede tener varias butacas en una misma proyección y reservar otras sesiones de horario compatible. La reserva valida el grupo completo antes de ocupar ningún asiento. También se puede liberar un grupo de butacas de un mismo titular. El conflicto horario desaparece al liberar la última butaca de la sesión.

La agenda de Java representa un día con `LocalTime`. Dos sesiones contiguas son compatibles porque el inicio es inclusivo y el fin, exclusivo. El registro y la cancelación se permiten mientras la sesión está pendiente o en curso, y se rechazan desde la hora de fin. Las operaciones de `Cine` devuelven los indicadores que interpreta la consola. Los Javadoc describen sus índices.

## Demo web estática

`demo.ExportarDemo` construye un escenario reproducible con las clases de dominio. Programa las sesiones mediante `Sala`, ocupa cada asiento de muestra mediante `Cine` y obtiene la matriz y los identificadores de `Proyeccion`. Exporta a JSON los títulos, horarios, salas y asientos ocupados. La generación usa una semilla fija y deja fuera los identificadores de los clientes.

`docs/` contiene HTML, CSS, módulos JavaScript y los recursos que sirve GitHub Pages. `app.mjs` muestra la cartelera y el mapa y delega las operaciones en `reservas.mjs`. La interfaz permite recorrer las butacas con las flechas y desplazar el plano horizontalmente en móvil. Cada butaca tiene un nombre accesible con su identificador y estado.

`reservas.mjs` simula un único visitante en memoria. Copia las reglas que afectan al recorrido visible de Java: selecciones de butacas válidas, libres y sin duplicados, ampliación de reservas de la misma sesión, horarios compatibles y cierre de la reserva y la cancelación al finalizar la sesión. La liberación comprueba que todo el grupo pertenezca al titular. Los horarios contiguos se aceptan. La clasificación por edades se muestra como información, igual que en el dominio Java. La hora simulada de las 18:10 permite probar el mismo escenario cualquier día, incluida una sesión finalizada. El resultado web es local a la pestaña, sin backend ni conexión con SQL.

Los carteles se generaron como imágenes originales con la herramienta integrada de imagegen. Se pidieron imágenes apaisadas, a color, sin tipografía ni marcas, con estas escenas:

- **La ciudad de las horas** · Metrópolis nocturna de ciencia ficción, torres art déco, pasarelas lluviosas y un reloj anular de latón integrado en la arquitectura. Paleta de cian eléctrico, amatista y champán, con el sujeto principal a la derecha para dejar espacio al titular. [Cartel](docs/assets/ciudad.webp)
- **El silencio del mármol** · Un busto de mármol en primer plano y una silueta tras el cristal esmerilado de un archivo de museo. Thriller de luz rasante con verdes petróleo, sombras azul tinta y marfil mineral. [Cartel](docs/assets/marmol.webp)
- **Kilómetro cero** · Un coche mostaza aparcado en diagonal junto a un restaurante azul cobalto y dos amigos desplegando un mapa enorme. Comedia de carretera con luz de mediodía, turquesa y crema. [Cartel](docs/assets/kilometro.webp)

## Modelo relacional independiente

El esquema MySQL representa cines, salas de varios aforos, películas, sesiones fechadas, entradas y reparto. La clave compuesta de `Sala` permite repetir su numeración en cines distintos. La tabla puente `Actor_aparece_pelicula` representa el reparto.

En Java, reservar significa asignar una o varias butacas a un cliente en memoria. En SQL, la entrada representa una venta con precio, número de asiento y fecha de compra. El script académico de venta inserta la entrada y actualiza el contador en dos sentencias. Los informes leen el historial SQL y sus ventanas temporales dependen de la fecha de ejecución.

## Evolución de las entregas

| Entrega | Hitos en el historial académico |
| --- | --- |
| Programación | `5b760b2` incorporó el registro de asistentes por proyección. `d39b5e1` introdujo la matriz. `aa24e86` y `d82181f` añadieron `Butaca` y adaptaron las reservas al mapa. La consola y el generador de datos quedaron en la entrega final. |
| Entornos de Desarrollo | `43f5b9d` publicó el primer Javadoc, correspondiente al modelo de asistentes. `0efd8bf` incorporó las clases finales de Programación. `191ebe0` y `9103973` actualizaron el UML. Las clases documentadas y las pruebas constituyen la base Java del proyecto unificado. |
| Bases de Datos | `9d19b58` y `ed5ca14` incorporaron el diagrama E/R y el esquema SQL. `7ea45ea` añadió los informes en Bash. `1519242` conservó los juegos de datos y los resultados de marzo. |

La unificación incorpora la consola al mismo módulo que el dominio, dedica `ButacaTest` a la ocupación y liberación y añade pruebas del flujo de reserva. El Javadoc se genera a partir del código actual y el UML conserva tanto el editable como su exportación.
