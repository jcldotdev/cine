#!/bin/bash

# crear carpetas
mkdir -p estadisticas/proyecciones_llenas
mkdir -p estadisticas/asientos_sin_cubrir
mkdir -p estadisticas/media_asistentes_mes
mkdir -p estadisticas/peliculas_mas_5_completas
mkdir -p estadisticas/peliculas_baja_asistencia
mkdir -p estadisticas/actor_mas_entradas_mes

# guardar la fecha actual para añadirla al nombre de los archivos .txt
fecha=$(date +%Y_%m_%d)

# 1) proyecciones que se han llenado durante la última semana
sudo mysql cine -e "
select *
from Proyeccion
where asientos_libres = 0
and fecha_hora_proyeccion >= now() - interval 7 day
and fecha_hora_proyeccion <= now();
" > estadisticas/proyecciones_llenas/proyecciones_llenas_$fecha.txt

# 2) número total de asientos que se han quedado sin cubrir durante la semana
sudo mysql cine -e "
select sum(asientos_libres) as asientos_sin_cubrir
from Proyeccion
where fecha_hora_proyeccion >= now() - interval 7 day
and fecha_hora_proyeccion <= now();
" > estadisticas/asientos_sin_cubrir/asientos_sin_cubrir_$fecha.txt

# 3) media de asistentes por proyección durante el mes presente
sudo mysql cine -e "
select avg(Sala.aforo - Proyeccion.asientos_libres) as media_asistentes
from Proyeccion
join Sala
on Proyeccion.id_cine = Sala.id_cine
and Proyeccion.numero_sala = Sala.numero_sala
where month(Proyeccion.fecha_hora_proyeccion) = month(now())
and year(Proyeccion.fecha_hora_proyeccion) = year(now())
and Proyeccion.fecha_hora_proyeccion <= now();
" > estadisticas/media_asistentes_mes/media_asistentes_mes_$fecha.txt

# 4) películas que han tenido más de 5 proyecciones completas durante la semana
sudo mysql cine -e "
select Pelicula.titulo, count(*) as num_proyecciones_completas
from Proyeccion
join Pelicula
on Proyeccion.id_pelicula = Pelicula.id_pelicula
where Proyeccion.asientos_libres = 0
and fecha_hora_proyeccion >= now() - interval 7 day
and fecha_hora_proyeccion <= now()
group by Pelicula.id_pelicula
having count(*) > 5;
" > estadisticas/peliculas_mas_5_completas/peliculas_mas_5_completas_$fecha.txt

# 5) películas que han tenido una asistencia menor a la mitad del aforo en al menos 6 proyecciones durante los últimos 30 días
sudo mysql cine -e "
select Pelicula.titulo, count(*) as proyecciones_baja_asistencia
from Proyeccion
join Sala
on Proyeccion.id_cine = Sala.id_cine
and Proyeccion.numero_sala = Sala.numero_sala
join Pelicula
on Proyeccion.id_pelicula = Pelicula.id_pelicula
where (Sala.aforo - Proyeccion.asientos_libres) < (Sala.aforo / 2)
and fecha_hora_proyeccion >= now() - interval 30 day
and fecha_hora_proyeccion <= now()
group by Pelicula.id_pelicula
having count(*) >= 6;
" > estadisticas/peliculas_baja_asistencia/peliculas_baja_asistencia_$fecha.txt

# 6) actor que ha participado en más entradas vendidas durante el mes en curso
sudo mysql cine -e "
select Actor.nombre, count(*) as total_entradas
from Entrada
join Proyeccion
on Entrada.id_proyeccion = Proyeccion.id_proyeccion
join Actor_aparece_pelicula
on Proyeccion.id_pelicula = Actor_aparece_pelicula.id_pelicula
join Actor
on Actor_aparece_pelicula.id_actor = Actor.id_actor
where month(Entrada.hora_compra) = month(now())
and year(Entrada.hora_compra) = year(now())
group by Actor.id_actor
order by total_entradas desc
limit 1;
" > estadisticas/actor_mas_entradas_mes/actor_mas_entradas_mes_$fecha.txt

# Para programar la ejecución automática usamos crontab
# Para ejecutarlo los martes a las 13:00:
# crontab -e
# 0 13 * * 2 cd /ruta/al/repositorio/cine/sql && /bin/bash estadisticas.sh