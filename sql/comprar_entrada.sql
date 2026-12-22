use cine;

-- Compra de entrada para una proyeccion concreta
-- El numero de asiento se calcula automaticamente segun el aforo y los asientos libres

insert into Entrada (
    precio,
    hora_compra,
    es_minusvalido,
    numero_asiento,
    id_proyeccion
)

select
    8.50,
    now(),
    false,
    Sala.aforo - Proyeccion.asientos_libres + 1,
    Proyeccion.id_proyeccion

from Proyeccion
join Sala
    on Proyeccion.id_cine = Sala.id_cine
    and Proyeccion.numero_sala = Sala.numero_sala

where Proyeccion.id_proyeccion = 1
and Proyeccion.asientos_libres > 0;

update Proyeccion
set asientos_libres = asientos_libres - 1
where id_proyeccion = 1
and asientos_libres > 0;