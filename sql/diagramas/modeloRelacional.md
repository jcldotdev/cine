# Modelo Relacional

Cine [Pk: id_cine, nombre, ciudad, pais]

Sala [Pk: (id_cine, numero_sala), aforo, tipo_proyeccion, asientos_minusvalidos,
id_cine{clave externa de Cine id_cine}]

Pelicula [Pk: id_pelicula, titulo, duracion_minutos, clasificacion_edad]

Proyeccion [Pk: id_proyeccion, asientos_libres, fecha_hora_proyeccion,
id_pelicula{clave externa de Pelicula id_pelicula},
(id_cine, numero_sala){clave externa de Sala(id_cine, numero_sala)}]

Entrada [Pk: id_entrada, precio, hora_compra, es_minusvalido, numero_asiento,
id_proyeccion{clave externa de Proyeccion id_proyeccion}]

Actor [Pk: id_actor, nombre, nacionalidad, fecha_nacimiento]

Actor_aparece_pelicula [Pk: (id_actor, id_pelicula)]